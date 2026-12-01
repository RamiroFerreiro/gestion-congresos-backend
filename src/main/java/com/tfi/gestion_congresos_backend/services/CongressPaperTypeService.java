package com.tfi.gestion_congresos_backend.services;

import com.tfi.gestion_congresos_backend.dtos.CongressPaperTypeResponseDTO;

public interface CongressPaperTypeService {

    CongressPaperTypeResponseDTO getCongressPaperTypeByPaperCode(String paperCode);
}