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
public class UpdateUserRequestDTO {

    @NotBlank(message = "El nombre es obligatorio.")
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio.")
    private String lastName;

    @NotBlank(message = "El documento es obligatorio.")
    @Size(max = 30, message = "El documento no puede superar 30 caracteres.")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "El documento solo admite letras ASCII y dígitos.")
    @Schema(description = "Documento de identidad alfanumérico ASCII", example = "AB123456", maxLength = 30, pattern = "^[A-Za-z0-9]+$")
    @JsonDeserialize(using = DocumentNumberDeserializer.class)
    private String documentNumber;

    @NotBlank(message = "El país es obligatorio.")
    private String country;

}
