package com.tfi.gestion_congresos_backend.dtos;

import com.tfi.gestion_congresos_backend.enums.PaperType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CongressPaperTypeResponseDTO {

    private PaperType paperType;
    private BigDecimal amount;
    private String currency;
}
