package com.tfi.gestion_congresos_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaperBankDetailsResponseDTO {

    private CongressBankDetailResponseDTO congressBankDetails;
    private CongressPaperTypeResponseDTO paperTypeDetails;
    private boolean tariffDocumentAvailable;
}
