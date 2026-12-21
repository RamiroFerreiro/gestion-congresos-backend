package com.tfi.gestion_congresos_backend.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.tfi.gestion_congresos_backend.enums.PaperStatus;
import com.tfi.gestion_congresos_backend.enums.ParticipantPaperActivityType;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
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
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

@Entity
@Table(name = "papers")
public class Paper extends AuditableEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long paperId;
	
	@Column(name = "title", nullable = false)
	private String title;
	
	@EqualsAndHashCode.Include
	@Column(name = "code", nullable = false, unique = true)
	private String code;

	@Column(name = "version", nullable = false)
	private String version;
	
	@Column(name = "thematic_area", nullable = false)
	private String thematicArea;
	
	@Column(name = "summary", columnDefinition = "TEXT", nullable = false)
	private String summary;

    @Column(name = "correction_response", columnDefinition = "TEXT")
    private String correctionResponse;
	
	@ElementCollection(fetch = FetchType.LAZY)
	@CollectionTable(
		name = "paper_keywords",
		joinColumns = @JoinColumn(name = "papers_id")
	)
	@Column(name = "keyword")
	@Builder.Default
	private Set<String> keywords = new HashSet<>();
	
	@Column(name = "submitted_at", nullable = true)
	private LocalDateTime submittedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_activity_type")
    private ParticipantPaperActivityType lastActivityType;

    @Column(name = "last_activity_at")
    private LocalDateTime lastActivityAt;
	
	@Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaperStatus status;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "users_reviewer_id")
	private User userReviewer;

    @Column(name = "reviewer_assigned_at")
    private LocalDateTime reviewerAssignedAt;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "congresses_id", nullable = false)
	private Congress congress;
	
	@OneToMany(mappedBy = "paper", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("authorOrder ASC")
    @Builder.Default
    private List<PaperAuthor> authors = new ArrayList<>();

	// ---------nuevo---------
	@Column(name = "pay", nullable = false)
    private boolean pay;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "congress_paper_type_id", nullable = false)
    private CongressPaperType congressPaperType;
}
