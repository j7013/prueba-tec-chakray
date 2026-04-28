package com.chakray.userapi.resource;

import com.chakray.userapi.domain.User;
import com.chakray.userapi.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

import java.util.List;
import java.util.UUID;

/**
 * Recurso REST para la gestión de usuarios.
 */
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    UserService userService;

    @GET
    @Operation(summary = "Obtener usuarios", description = "Retorna lista de usuarios permitiendo ordenamiento y filtrado avanzado")
    @APIResponse(responseCode = "200", description = "Lista exitosa", content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class, type = SchemaType.ARRAY)))
    public Response getUsers(
            @QueryParam("sortedBy") String sortedBy,
            @QueryParam("filter") String filter) {
        List<User> list = userService.getUsers(sortedBy, filter);
        return Response.ok(list).build();
    }

    /**
     * Crea un nuevo usuario.
     */
    @POST
    @Operation(summary = "Crear un nuevo usuario")
    @APIResponse(responseCode = "201", description = "Usuario insertado exitosamente", content = @Content(schema = @Schema(implementation = User.class)))
    @APIResponse(responseCode = "400", description = "Validaciones no cumplidas")
    public Response createUser(@Valid User user) {
        // La etiqueta @Valid ejecuta todas las etiquetas de las aduanas en Model
        // (@NotBlank, @AndresFormat, @RfcFormat).
        // Si no pasa, lanzará un ConstraintViolationException automáticamente y
        // armará el 400 Bad Request.
        try {
            User created = userService.createUser(user);
            // La mejor práctica HTTP RESTful al crear recursos es contestar código "201
            // Created".
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST).entity(ex.getMessage()).build();
        }
    }

    @PATCH
    @Path("/{id}")
    @Operation(summary = "Actualizar parcialmente un usuario por ID")
    @APIResponse(responseCode = "200", description = "Usuario actualizado")
    @APIResponse(responseCode = "404", description = "Usuario no localizado")
    public Response updateUser(@PathParam("id") UUID id, User fields) {
        // PATCH es para actualización PARCIAL.
        try {
            User updated = userService.updateUser(id, fields);
            if (updated == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(updated).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST).entity(ex.getMessage()).build();
        }
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Eliminar un usuario por ID")
    @APIResponse(responseCode = "204", description = "Usuario borrado exitosamente")
    @APIResponse(responseCode = "404", description = "Usuario inexistente")
    public Response deleteUser(@PathParam("id") UUID id) {
        // El status 204 No Content" significa "Hecho con éxito
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
