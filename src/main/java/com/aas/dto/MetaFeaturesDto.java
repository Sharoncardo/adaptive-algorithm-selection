package com.aas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetaFeaturesDto {
    private int size;
    private double sortednessPercentage;
    private double duplicateFrequency;
    private double minimumValue;
    private double maximumValue;
    private String sortednessExplanation;
    private String duplicateExplanation;
    private Map<String, Object> additionalMetrics;
}
