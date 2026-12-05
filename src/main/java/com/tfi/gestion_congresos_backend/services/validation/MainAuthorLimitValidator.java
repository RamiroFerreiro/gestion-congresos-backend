package com.tfi.gestion_congresos_backend.services.validation;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.tfi.gestion_congresos_backend.entities.Congress;
import com.tfi.gestion_congresos_backend.exception.ResourceAlreadyExistsException;
import com.tfi.gestion_congresos_backend.exception.ResourceNotFoundException;
import com.tfi.gestion_congresos_backend.repository.CongressRepository;
import com.tfi.gestion_congresos_backend.repository.PaperAuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MainAuthorLimitValidator {
    private final CongressRepository congressRepository;
    private final PaperAuthorRepository paperAuthorRepository;
    private final EntityManager entityManager;

    @Transactional(propagation = Propagation.MANDATORY)
    public void validate(String congressCode, Long userId) {
        Congress congress = congressRepository.findByCodeForUpdate(congressCode)
                .orElseThrow(() -> new ResourceNotFoundException("Congreso no encontrado: " + congressCode));
        // La entidad puede haber sido cargada antes de esperar el bloqueo.
        entityManager.refresh(congress, LockModeType.PESSIMISTIC_WRITE);
        Integer limit = congress.getMaxPapersPerMainAuthor();
        if (limit != null && paperAuthorRepository.countCurrentMainAuthorPapers(congress.getCongressId(), userId) >= limit) {
            throw new ResourceAlreadyExistsException("Se alcanzó el límite de trabajos con autoría principal para este congreso.");
        }
    }
}
