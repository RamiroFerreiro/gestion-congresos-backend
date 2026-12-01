package com.tfi.gestion_congresos_backend.mapper;

import com.tfi.gestion_congresos_backend.dtos.CongressPaperTypeResponseDTO;
import com.tfi.gestion_congresos_backend.entities.CongressPaperType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CongressPaperTypeMapper{

    CongressPaperTypeResponseDTO toResponseDTO(CongressPaperType entity);
}