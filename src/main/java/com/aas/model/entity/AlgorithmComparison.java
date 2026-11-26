package com.aas.model.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "algorithm_comparisons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlgorithmComparison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "experiment_id", nullable = false)
    @JsonBackReference
    private Experiment experiment;

    @Column(name = "algorithm_name", length = 100, nullable = false)
    private String algorithmName;

    @Column(name = "execution_time")
    private Long executionTime;

    @Column(name = "operation_count")
    private Long operationCount;

    @Column(name = "correctness_status")
    private Boolean correctnessStatus;
}
