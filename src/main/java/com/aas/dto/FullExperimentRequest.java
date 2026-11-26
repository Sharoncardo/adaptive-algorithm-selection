package com.aas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FullExperimentRequest {
    private String rawData;
    private List<Double> numbers;
    private String datasetPattern;
    @Builder.Default
    private boolean saveToDatabase = true;
}
