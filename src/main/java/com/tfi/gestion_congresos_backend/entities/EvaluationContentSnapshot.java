package com.tfi.gestion_congresos_backend.entities;

import java.util.Set;

public record EvaluationContentSnapshot(
        String title,
        String thematicArea,
        String summary,
        Set<String> keywords
) {}
