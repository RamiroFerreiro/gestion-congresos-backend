package com.tfi.gestion_congresos_backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.tfi.gestion_congresos_backend.dtos.congress.CongressRequestDTO;
import com.tfi.gestion_congresos_backend.dtos.congress.CongressPaperSubmissionRulesDTO;
import com.tfi.gestion_congresos_backend.dtos.congress.CongressResponseDTO;
import com.tfi.gestion_congresos_backend.dtos.congress.CongressSummaryDTO;
import com.tfi.gestion_congresos_backend.entities.Congress;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CongressMapper {

    // De entidad a DTO de respuesta:
    @Mapping(target = "isFree", source = "free")
    @Mapping(target = "isSingleBlind", source = "singleBlind")
    @Mapping(target = "tariffDocumentAvailable", expression = "java(congress.getTariffDocumentPath() != null)")
    CongressResponseDTO toCongressResponseDTO(Congress congress);
    CongressSummaryDTO toCongressResponseSummaryDTO(Congress congress);
    CongressPaperSubmissionRulesDTO toCongressPaperSubmissionRulesDTO(Congress congress);

    // De DTO de creación a entidad:
    @Mapping(target = "isFree", source = "free")
    @Mapping(target = "isSingleBlind", source = "singleBlind")
    Congress toEntity(CongressRequestDTO dto);

    // Actualización de una entidad existente desde un DTO:
    @Mapping(target = "evaluationReminderRevision", ignore = true)
    void updateCongressFromDto(CongressRequestDTO dto, @MappingTarget Congress congress);
}
