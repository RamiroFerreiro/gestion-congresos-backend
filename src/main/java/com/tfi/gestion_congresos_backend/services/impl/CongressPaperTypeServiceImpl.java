package com.tfi.gestion_congresos_backend.services.impl;

import com.tfi.gestion_congresos_backend.dtos.CongressPaperTypeResponseDTO;
import com.tfi.gestion_congresos_backend.entities.CongressPaperType;
import com.tfi.gestion_congresos_backend.exception.ResourceNotFoundException;
import com.tfi.gestion_congresos_backend.mapper.CongressPaperTypeMapper;
import com.tfi.gestion_congresos_backend.repository.CongressPaperTypeRepository;
import com.tfi.gestion_congresos_backend.services.CongressPaperTypeService;
import com.tfi.gestion_congresos_backend.services.PaperService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CongressPaperTypeServiceImpl implements CongressPaperTypeService {

    private final CongressPaperTypeRepository congressPaperTypeRepository;
    private final CongressPaperTypeMapper congressPaperTypeMapper;

    @Override
    @Transactional(readOnly = true)
    public CongressPaperTypeResponseDTO getCongressPaperTypeByPaperCode(String paperCode) {

        CongressPaperType paperType = congressPaperTypeRepository.findByPaperCode(paperCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el trabajo con código '" + paperCode + "' o no tiene un tipo de trabajo/arancel asignado."
                ));

        return congressPaperTypeMapper.toResponseDTO(paperType);
    }
}