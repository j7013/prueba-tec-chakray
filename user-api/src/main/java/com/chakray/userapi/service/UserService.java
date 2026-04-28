package com.chakray.userapi.service;

import com.chakray.userapi.domain.Address;
import com.chakray.userapi.domain.User;
import com.chakray.userapi.util.AesCipherUtil;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para el manejo de los Usuarios.
 * 
 * Gestiona el almacenamiento en memoria y las operaciones CRUD,
 * asegurando la integridad
 */
@ApplicationScoped
public class UserService {

    // En memoria, llave generada será el ID, UUID valor del Usuario.
    private final Map<UUID, User> inMemoryUsers = new ConcurrentHashMap<>();

    /**
     * Carga los usuarios iniciales en el mapa en memoria.
     */
    void initSeedData() {
        String baseTime = getCurrentMadagascarTime();

        List<Address> addresses = Arrays.asList(
                Address.builder().id(1).name("workaddress").street("street No. 1").country_code("UK").build(),
                Address.builder().id(2).name("homeaddress").street("street No. 2").country_code("AU").build());

        User u1 = User.builder()
                .id(UUID.randomUUID())
                .email("user1@mail.com")
                .name("user1")
                .phone("+1 55 555 555 55")
                .password(AesCipherUtil.encrypt("7c4a8d09ca3762af61e59520943dc26494f8941b"))
                .tax_id("AARR990101XXX")
                .created_at("01-01-2026 00:00")
                .addresses(addresses)
                .build();

        User u2 = User.builder()
                .id(UUID.randomUUID())
                .email("user2@mail.com")
                .name("user2")
                .phone("5551234567")
                .password(AesCipherUtil.encrypt("password123"))
                .tax_id("AARR990101XX2")
                .created_at(baseTime)
                .addresses(new ArrayList<>())
                .build();

        User u3 = User.builder()
                .id(UUID.randomUUID())
                .email("user3@mail.com")
                .name("user3")
                .phone("5550000000")
                .password(AesCipherUtil.encrypt("admin123"))
                .tax_id("AARR990101XX3")
                .created_at(baseTime)
                .addresses(new ArrayList<>())
                .build();

        inMemoryUsers.put(u1.getId(), u1);
        inMemoryUsers.put(u2.getId(), u2);
        inMemoryUsers.put(u3.getId(), u3);
    }

    /**
     * Se dispara automáticamente al arrancar.
     * Delega la carga de datos a initSeedData() para mantener el código testeable.
     *
     * @Observes StartupEvent = equivale a @PostConstruct en
     *           Spring Boot.
     */
    void onStart(@Observes StartupEvent ev) {
        initSeedData();
    }

    /**
     * Obtiene el listado de usuarios con soporte para ordenamiento y filtrado
     */
    public List<User> getUsers(String sortedBy, String filter) {
        List<User> result = new ArrayList<>(inMemoryUsers.values());

        // PROCESO DE FILTRADO
        if (filter != null && !filter.trim().isEmpty()) {
            // El formato esperado es: attr+operator+value
            // regexx DEL FILTRO
            // Patrón: ^(.*?)[ \+](eq|sw|ew|co)[ \+](.*)$
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(.*?)[\\s\\+](eq|sw|ew|co)[\\s\\+](.*)$")
                    .matcher(filter);

            if (m.matches()) {
                String attr = m.group(1);
                String op = m.group(2);
                String cValue = m.group(3);

                result = result.stream()
                        .filter(u -> matchFilter(u, attr, op, cValue))
                        .collect(Collectors.toList());
            }
        }

        // Ordenamiento dinámico
        if (sortedBy != null && !sortedBy.trim().isEmpty()) {
            Comparator<User> comparator = switch (sortedBy.toLowerCase()) {
                case "email" -> Comparator.comparing(User::getEmail, Comparator.nullsLast(String::compareTo));
                case "id" -> Comparator.comparing(u -> u.getId().toString(), Comparator.nullsLast(String::compareTo));
                case "name" -> Comparator.comparing(User::getName, Comparator.nullsLast(String::compareTo));
                case "phone" -> Comparator.comparing(User::getPhone, Comparator.nullsLast(String::compareTo));
                case "tax_id" -> Comparator.comparing(User::getTax_id, Comparator.nullsLast(String::compareTo));
                case "created_at" -> Comparator.comparing(User::getCreated_at, Comparator.nullsLast(String::compareTo));
                default -> null;
            };
            if (comparator != null) {
                result.sort(comparator);
            }
        }

        return result;
    }

    /**
     * Metodo de filtrado.
     */
    private boolean matchFilter(User user, String attr, String op, String value) {
        String attrValue = switch (attr.toLowerCase()) {
            case "email" -> user.getEmail();
            case "id" -> user.getId() != null ? user.getId().toString() : "";
            case "name" -> user.getName();
            case "phone" -> user.getPhone();
            case "tax_id" -> user.getTax_id();
            case "created_at" -> user.getCreated_at();
            default -> null;
        };

        if (attrValue == null)
            return false;

        attrValue = attrValue.toLowerCase();
        String compareVal = value.toLowerCase();

        return switch (op.toLowerCase()) {
            case "co" -> attrValue.contains(compareVal); // contains
            case "eq" -> attrValue.equals(compareVal); // equals
            case "sw" -> attrValue.startsWith(compareVal); // starts with
            case "ew" -> attrValue.endsWith(compareVal); // ends with
            default -> false;
        };
    }

    /**
     * Crea un nuevo usuario.
     */
    public User createUser(User user) {
        // Validacion del RFC como unico
        boolean taxIdExists = inMemoryUsers.values().stream()
                .anyMatch(u -> u.getTax_id().equalsIgnoreCase(user.getTax_id()));

        if (taxIdExists) {
            throw new IllegalArgumentException("Tax ID (RFC) must be unique.");
        }

        if (user.getId() == null) {
            user.setId(UUID.randomUUID());
        }

        if (user.getPassword() != null) {
            user.setPassword(AesCipherUtil.encrypt(user.getPassword()));
        }

        // Timestamp de Madagascar
        user.setCreated_at(getCurrentMadagascarTime());

        inMemoryUsers.put(user.getId(), user);
        return user;
    }

    /**
     * Actualiza atributos de usuario.
     */
    public User updateUser(UUID id, User patchData) {
        User existing = inMemoryUsers.get(id);
        if (existing == null) {
            return null;
        }

        // Parcheo condicional. Solo actualizamos lo que no viene nulo.
        if (patchData.getName() != null)
            existing.setName(patchData.getName());
        if (patchData.getEmail() != null)
            existing.setEmail(patchData.getEmail());
        if (patchData.getPhone() != null)
            existing.setPhone(patchData.getPhone());
        if (patchData.getTax_id() != null) {
            // Validar de nuevo la unicidad si se está cambiando de taxId
            if (!patchData.getTax_id().equalsIgnoreCase(existing.getTax_id())) {
                boolean exists = inMemoryUsers.values().stream()
                        .anyMatch(u -> u.getTax_id().equalsIgnoreCase(patchData.getTax_id()));
                if (exists)
                    throw new IllegalArgumentException("Tax ID (RFC) already taken.");
            }
            existing.setTax_id(patchData.getTax_id());
        }
        if (patchData.getPassword() != null) {
            existing.setPassword(AesCipherUtil.encrypt(patchData.getPassword()));
        }
        if (patchData.getAddresses() != null)
            existing.setAddresses(patchData.getAddresses());

        inMemoryUsers.put(existing.getId(), existing);
        return existing;
    }

    /**
     * Remueve a un usuario.
     */
    public boolean deleteUser(UUID id) {
        return inMemoryUsers.remove(id) != null;
    }

    public boolean login(String taxId, String plainPassword) {
        // Validación de credenciales comparando password cifrado.
        return inMemoryUsers.values().stream()
                .filter(u -> u.getTax_id().equalsIgnoreCase(taxId))
                .findFirst()
                .map(u -> {
                    String decrypted = AesCipherUtil.decrypt(u.getPassword());
                    return decrypted != null && decrypted.equals(plainPassword);
                })
                .orElse(false);
    }

    /**
     * Obtiene el tiempo local de Madagascar.
     */
    private String getCurrentMadagascarTime() {
        // 'Indian/Antananarivo' es la zona horaria (Time Zone Database) oficial
        ZonedDateTime madaTime = ZonedDateTime.now(ZoneId.of("Indian/Antananarivo"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return madaTime.format(formatter);
    }
}
