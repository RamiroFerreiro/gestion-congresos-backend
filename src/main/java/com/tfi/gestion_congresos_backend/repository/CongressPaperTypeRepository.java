package com.tfi.gestion_congresos_backend.repository;

import com.tfi.gestion_congresos_backend.entities.CongressPaperType;
import com.tfi.gestion_congresos_backend.enums.PaperType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CongressPaperTypeRepository extends JpaRepository<CongressPaperType, Long> {

    Optional<CongressPaperType> findByCongress_CodeAndPaperType(
            String congressCode,
            PaperType paperType
    );

    @Query("SELECT p.congressPaperType FROM Paper p WHERE p.code = :paperCode")
    Optional<CongressPaperType> findByPaperCode(@Param("paperCode") String paperCode);
    
}
