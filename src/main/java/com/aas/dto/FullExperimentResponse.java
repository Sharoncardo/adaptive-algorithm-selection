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
public class FullExperimentResponse {
    private Long experimentId;
    private String datasetPattern;
    private int datasetSize;
    private List<Double> originalDataset;
    private MetaFeaturesDto metaFeatures;
    private AlgorithmSelectionDto selection;
    private SortResultDto selectedSortResult;
    private List<SortResultDto> comparisons;
    private boolean savedToDatabase;
    private OffsetDateTime createdAt;
}
