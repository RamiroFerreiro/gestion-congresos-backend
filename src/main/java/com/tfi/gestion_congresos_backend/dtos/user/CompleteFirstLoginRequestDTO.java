package com.tfi.gestion_congresos_backend.dtos.user;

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
public class CompleteFirstLoginRequestDTO {

    @NotBlank(message = "Se requiere la contraseña actual (temporal)")
    private String currentPassword;

    @NotBlank(message = "Se requiere la nueva contraseña")
    @Size(min = 8, max = 32, message = "La contraseña debe tener entre 8 y 32 caracteres")
    private String newPassword;

    @NotBlank(message = "Se requiere confirmar la nueva contraseña")
    private String confirmPassword;
    
    @NotBlank(message = "El documento es obligatorio.")
    @Size(max = 30, message = "El documento no puede superar 30 caracteres.")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "El documento solo admite letras ASCII y dígitos.")
    @Schema(description = "Documento de identidad alfanumérico ASCII", example = "AB123456", maxLength = 30, pattern = "^[A-Za-z0-9]+$")
    @JsonDeserialize(using = DocumentNumberDeserializer.class)
    private String documentNumber;

    @NotBlank(message = "El país es obligatorio")
    private String country;
}
