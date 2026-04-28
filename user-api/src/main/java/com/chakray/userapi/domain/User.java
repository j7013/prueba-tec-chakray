package com.chakray.userapi.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Entidad de dominio que representa a un Usuario.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private UUID id;

    @NotBlank(message = "El email no puede estar en blanco")
    @Email(message = "Formato de correo inválido")
    private String email;

    @NotBlank(message = "El nombre es mandatorio")
    private String name;

    @AndresFormat
    private String phone;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @NotBlank(message = "El tax_id (RFC) es mandatorio")
    @RfcFormat // Constraint personalizado
    private String tax_id;

    // le indicamos a Jackson en qué formato exacto lo queremos
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm")
    private String created_at;

    private List<Address> addresses;
}
