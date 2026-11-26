package com.aas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlgorithmSelectionDto {
    private String selectedAlgorithm;
    private String selectionReason;
    private String ruleApplied;
    private Map<String, Object> propertiesUsed;
    private String theoreticalComplexity;
    private String confidenceRating;
    private List<String> decisionBreakdown;
}
