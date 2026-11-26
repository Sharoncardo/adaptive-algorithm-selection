package com.aas.model.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "experiments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Experiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "original_dataset", columnDefinition = "TEXT", nullable = false)
    private String originalDataset;

    @Column(name = "dataset_pattern", length = 100)
    private String datasetPattern;

    @Column(name = "dataset_size", nullable = false)
    private Integer datasetSize;

    @Column(name = "sortedness_percentage")
    private Double sortednessPercentage;

    @Column(name = "duplicate_frequency")
    private Double duplicateFrequency;

    @Column(name = "minimum_value")
    private Double minimumValue;

    @Column(name = "maximum_value")
    private Double maximumValue;

    @Column(name = "selected_algorithm", length = 100)
    private String selectedAlgorithm;

    @Column(name = "selection_reason", columnDefinition = "TEXT")
    private String selectionReason;

    @Column(name = "sorted_output", columnDefinition = "TEXT")
    private String sortedOutput;

    @Column(name = "execution_time")
    private Long executionTime;

    @Column(name = "operation_count")
    private Long operationCount;

    @Column(name = "correctness_status")
    private Boolean correctnessStatus;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "experiment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    @Builder.Default
    private List<AlgorithmComparison> comparisons = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = OffsetDateTime.now();
        }
    }

    public void addComparison(AlgorithmComparison comparison) {
        comparisons.add(comparison);
        comparison.setExperiment(this);
    }
}
