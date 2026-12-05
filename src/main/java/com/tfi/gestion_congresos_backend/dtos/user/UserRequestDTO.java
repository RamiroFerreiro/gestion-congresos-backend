package com.tfi.gestion_congresos_backend.dtos.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestDTO {

    @NotBlank(message = "El nombre es obligatorio.")
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio.")
    private String lastName;

    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "El formato del email es inválido.")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres.")
    private String password;

    @NotBlank(message = "La confirmación de la contraseña es obligatoria.")
    private String confirmPassword;

    @NotBlank(message = "El documento es obligatorio.")
    @Size(max = 30, message = "El documento no puede superar 30 caracteres.")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "El documento solo admite letras ASCII y dígitos.")
    @Schema(description = "Documento de identidad alfanumérico ASCII", example = "00123456", maxLength = 30, pattern = "^[A-Za-z0-9]+$")
    @JsonDeserialize(using = DocumentNumberDeserializer.class)
    private String documentNumber;

    @NotBlank(message = "El país es obligatorio.")
    private String country;

}
