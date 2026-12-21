package com.tfi.gestion_congresos_backend.dtos.evaluation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.tfi.gestion_congresos_backend.enums.PaperStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationRequestDTO {

    @com.fasterxml.jackson.annotation.JsonProperty("newDeadline")
    public void rejectLegacyDeadline(com.fasterxml.jackson.databind.JsonNode value) {
        throw new IllegalArgumentException("newDeadline ya no se acepta; utilice correctionDays.");
    }
    
    @Size(max = 10000, message = "La devolución no puede superar los 10000 caracteres")
    private String feedback;

    @Pattern(regexp = "[0-9]+\\.[0-9]+", message = "La versión evaluada no es válida")
    private String expectedVersion;

    @Min(value = 1, message = "Los días de corrección deben ser positivos")
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.tfi.gestion_congresos_backend.dtos.congress.StrictIntegerDeserializer.class)
    private Integer correctionDays;
    
    @NotNull(message = "El estado de la evaluación es obligatorio")
    private PaperStatus newStatus;
}
