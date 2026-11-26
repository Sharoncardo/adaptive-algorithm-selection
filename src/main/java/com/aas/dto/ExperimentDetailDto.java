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
public class ExperimentDetailDto {
    private Long id;
    private String originalDataset;
    private String datasetPattern;
    private Integer datasetSize;
    private Double sortednessPercentage;
    private Double duplicateFrequency;
    private Double minimumValue;
    private Double maximumValue;
    private String selectedAlgorithm;
    private String selectionReason;
    private String sortedOutput;
    private Long executionTimeNs;
    private Double executionTimeMs;
    private Long operationCount;
    private Boolean correctnessStatus;
    private OffsetDateTime createdAt;
    private List<SortResultDto> comparisons;
}
