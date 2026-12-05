package com.tfi.gestion_congresos_backend.dtos.user;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {

    private Long userId;
    private String code;
    private String firstName;
    private String lastName;
    private String email;
    @Schema(description = "Documento de identidad; null si el primer ingreso está pendiente", example = "00123456", maxLength = 30, pattern = "^[A-Za-z0-9]+$", nullable = true)
    private String documentNumber;
    private String country;
    private boolean enabled;
}
