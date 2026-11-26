package com.aas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentHistoryItemDto {
    private Long id;
    private String datasetPattern;
    private Integer datasetSize;
    private Double sortednessPercentage;
    private Double duplicateFrequency;
    private String selectedAlgorithm;
    private Long executionTimeNs;
    private Double executionTimeMs;
    private Long operationCount;
    private Boolean correctnessStatus;
    private OffsetDateTime createdAt;
}
