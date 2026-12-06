package com.tfi.gestion_congresos_backend.entities;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.tfi.gestion_congresos_backend.enums.EvaluationReleaseMode;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name = "congresses")
public class Congress extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long congressId;
	
	@Column(name = "name", nullable = false)
	private String name;
	
	@Column(name = "place", nullable = false)
	private String place;
	
	@Column(name = "registration_start_date", nullable = false)
	private LocalDateTime registrationStartDate;
	
	@Column(name = "registration_end_date", nullable = false)
	private LocalDateTime registrationEndDate;
	
	@Column(name = "presentation_start_date", nullable = false)
	private LocalDateTime presentationStartDate;
	
	@Column(name = "presentation_end_date", nullable = false)
	private LocalDateTime presentationEndDate;
	
	@Column(name = "start_date", nullable = false)
	private LocalDateTime startDate;
	
	@Column(name = "end_date", nullable = false)
	private LocalDateTime endDate;
	
	@Column(name = "max_number_of_authors")
	private Integer maxNumberOfAuthors;

	@Column(name = "max_papers_per_main_author")
	private Integer maxPapersPerMainAuthor;
	
	@Column(name = "keyword_repetition", nullable = false)
	private boolean keywordRepetition;
	
	@Column(name = "min_keywords", nullable = false)
	private Integer minKeywords;

	@Column(name = "correction_deadline_days", nullable = false)
	private Integer correctionDeadlineDays;

	@Column(name = "tariff_document_path")
	private String tariffDocumentPath;

	@Column(name = "max_keywords")
	private Integer maxKeywords;
	
	@ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "congress_thematic_areas", // Nombre de la tabla secundaria.
        joinColumns = @JoinColumn(name = "congresses_id") // FK hacia la tabla congresses.
    )
    @Column(name = "thematic_area") // Nombre de la columna que guarda cada String.
	@Builder.Default
    private Set<String> thematicAreas = new HashSet<>();
	
	@Column(name = "enabled", nullable = false)
	private boolean enabled;
	
	@Column(name = "is_free", nullable = false)
    private boolean isFree;

	@Column(name = "is_single_blind", nullable = false)
    private boolean isSingleBlind;

	@EqualsAndHashCode.Include
	@Column(name = "code", nullable = false, unique = true)
	private String code;

	@Enumerated(EnumType.STRING)
    @Column(name = "evaluation_release_mode", nullable = false)
    private EvaluationReleaseMode evaluationReleaseMode; // Enum: BATCH, IMMEDIATE

	@Column(name = "planned_evaluation_release_date")
    private LocalDateTime plannedEvaluationReleaseDate;

    @Column(name = "evaluation_reminder_revision", nullable = false)
    private long evaluationReminderRevision;

	@Column(name = "last_evaluation_release_date")
    private LocalDateTime lastEvaluationReleaseDate;
	
    @Column(name = "contact_mail", nullable = false)
    private String contactMail;
}
