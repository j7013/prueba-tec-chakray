package com.chakray.userapi.resource;

import com.chakray.userapi.service.UserService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

import lombok.Data;

/**
 * Recurso REST para la operación de Login
 */
@Path("/login")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LoginResource {

    @Inject
    UserService userService;

    // DTO Temporal para atrapar exclusivamente las credenciales
    @Data
    public static class LoginCredentials {
        private String username; // Este actuará como el tax_id
        private String password;
    }

    @Data
    public static class LoginResponse {
        private String message;

        public LoginResponse(String m) {
            this.message = m;
        }
    }

    @POST
    @Operation(summary = "Autentica de un usuario usando el tax_id como username y su password.")
    @APIResponse(responseCode = "200", description = "Login exitoso", content = @Content(mediaType = "application/json"))
    @APIResponse(responseCode = "401", description = "Credenciales incorrectas")
    public Response login(LoginCredentials credentials) {

        if (credentials == null || credentials.getUsername() == null || credentials.getPassword() == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity(new LoginResponse("Body Incompleto")).build();
        }

        // Llamamos a nuestro servicio dedicado donde vive la verdad.
        boolean isValid = userService.login(credentials.getUsername(), credentials.getPassword());

        if (isValid) {
            return Response.ok(new LoginResponse("Login exitoso")).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).entity(new LoginResponse("Credenciales incorrectas"))
                    .build();
        }
    }
}
