package com.chakray.userapi.service;

import com.chakray.userapi.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CLASE: UserServiceTest
 * CAPA PROBADA: Logica de Negocio (metodos de UserService)
 * TIPO: Unit Test — no levanta servidor
 * 
 * @BeforeEach recrea un UserService limpio en cada ocasion
 */
public class UserServiceTest {

    private UserService userService;

    @BeforeEach
    public void setup() {
        userService = new UserService();
        userService.initSeedData(); // llama al método de datos directamente
    }

    // TEST - Carga de usuarios
    // -----------------------------------------------------------------------
    // PROPÓSITO: Validar el estado inicial del servicio.
    // Si este test falla, todos los demás fallarán también — es la base.
    // ASSERT: La lista debe tener exactamente 3 elementos.
    @Test
    public void testGetUsersInit() {
        List<User> list = userService.getUsers(null, null);
        assertEquals(3, list.size()); // Sin filtros debe retornar los 3 usuarios del seed
    }

    // TEST #2 - Operador "sw" (starts with)
    @Test
    public void testGetUsersFilteredByPhoneStartWith() {
        List<User> list = userService.getUsers(null, "phone+sw+555");
        assertEquals(2, list.size());
    }

    // TEST - Operador "eq" (equals)
    @Test
    public void testGetUsersFilteredByEmailEquals() {
        List<User> list = userService.getUsers(null, "email+eq+user1@mail.com");
        assertEquals(1, list.size());
        assertEquals("user1", list.get(0).getName());
    }

    // TEST - Operador "ew" (ends with)
    @Test
    public void testGetUsersFilteredByNameEndsWith() {
        List<User> list = userService.getUsers(null, "name+ew+r2");
        assertEquals(1, list.size());
        assertEquals("user2", list.get(0).getName());
    }

    // TEST - Operador "co" (contains)
    @Test
    public void testGetUsersFilteredByPhoneContains() {
        List<User> list = userService.getUsers(null, "phone+co+000");
        assertEquals(1, list.size());
        assertEquals("user3", list.get(0).getName());
    }

    // TEST #3 - Ordenamiento por nombre
    @Test
    public void testGetUsersSortedByName() {
        List<User> sorted = userService.getUsers("name", null);
        assertEquals("user1", sorted.get(0).getName()); // Índice 0 = primera posición
        assertEquals("user3", sorted.get(2).getName()); // Índice 2 = tercera posición
    }
}
