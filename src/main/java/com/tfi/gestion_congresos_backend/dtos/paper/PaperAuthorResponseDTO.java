package com.tfi.gestion_congresos_backend.dtos.paper;

import com.tfi.gestion_congresos_backend.enums.PaperAuthorStatus;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaperAuthorResponseDTO {

    private String userCode;
    private String fullName;
    private String email;
    @Schema(description = "Documento de identidad; null si está pendiente", example = "AB123456", maxLength = 30, pattern = "^[A-Za-z0-9]+$", nullable = true)
    private String documentNumber;
    private String institution;
    private String country;
    
    private Long authorOrder;
    private boolean isMainAuthor;
    private boolean isPresentator;
    private PaperAuthorStatus status;
    
    private String paperCode; // Sabemos a que paper pertenece
}
