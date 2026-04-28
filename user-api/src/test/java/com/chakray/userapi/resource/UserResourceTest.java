package com.chakray.userapi.resource;

import com.chakray.userapi.domain.User;
import com.chakray.userapi.service.UserService;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.mockito.ArgumentMatchers.any;

/**
 * CLASE: UserResourceTest
 * CAPA PROBADA: HTTP — endpoints del controlador (UserResource)
 * TIPO: Integration Test — levanta la app en el puerto 8081 con @QuarkusTest.
 * TESTS EN ESTA CLASE: #4, #5 (de 5 tests totales del proyecto)
 *
 * Herramientas usadas:
 * - @QuarkusTest: Levanta la app completa en puerto 8081.
 * - @InjectMock: Sustituye UserService por un objeto Mockito.
 * - RestAssured: Lanza peticiones HTTP reales y verifica la respuesta.
 *
 * Objetivo: probar que el controlador maneja correctamente el ruteo HTTP
 * y los códigos de respuesta
 */
@QuarkusTest
public class UserResourceTest {

    @InjectMock
    UserService userService;

    @Test
    public void testGetUsersEndpoint() {
        // programar el mock
        User mockUser = new User();
        mockUser.setName("dummy_user");
        Mockito.when(userService.getUsers(any(), any()))
                .thenReturn(Collections.singletonList(mockUser));

        given()
                .when().get("/users")
                .then()
                .statusCode(200) // HTTP 200 OK
                .body("size()", is(1)) // 1 elemento en el JSON
                .body("[0].name", is("dummy_user")); // El nombre correcto
    }

    // TEST #5 - POST /users responde con HTTP 201 y el usuario creado
    // -----------------------------------------------------------------------
    // PROPÓSITO: Verificar que el endpoint POST /users:
    // 1. Acepta el cuerpo JSON con los datos del nuevo usuario
    // 2. Los validadores (@RfcFormat, @AndresFormat) dejan pasar datos válidos
    // 3. Retorna HTTP 201 Created (no 200 OK — son diferentes)
    // 4. El cuerpo de la respuesta contiene el usuario recién creado
    //
    // ARRANGE: Construimos el usuario a enviar con datos válidos.
    // Programamos el mock para simular la creación exitosa.
    // ACT: RestAssured lanza POST http://localhost:8081/users con el JSON
    // ASSERT: HTTP 201, nombre = "Test" en la respuesta
    //
    // NOTA: RFC y teléfono deben ser válidos porque los @Validators
    // actúan ANTES de que el request llegue al controlador.
    @Test
    public void testCreateUserEndpoint() {
        // ARRANGE — construir el usuario a enviar
        User u = new User();
        u.setEmail("test@mail.com");
        u.setName("Test");
        u.setTax_id("AARR990101XXX"); // RFC válido
        u.setPhone("5551234567"); // Teléfono válido

        // Respuesta simulada del mock (lo que "retornaría" el servicio real)
        User created = new User();
        created.setId(UUID.randomUUID());
        created.setName("Test");
        Mockito.when(userService.createUser(any(User.class))).thenReturn(created);

        // ACT + ASSERT
        given()
                .contentType(ContentType.JSON) // Header: Content-Type: application/json
                .body(u) // El objeto User se serializa a JSON automáticamente
                .when().post("/users")
                .then()
                .statusCode(201) // HTTP 201 Created
                .body("name", is("Test")); // El nombre en la respuesta
    }
}
