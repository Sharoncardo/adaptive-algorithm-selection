package com.aas.service.algorithm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class SortExecutionResult {
    private final String algorithmName;
    private final double[] sortedArray;
    private final long executionTimeNs;
    private final long comparisons;
    private final long swaps;
    private final long totalOperations;

    public double getExecutionTimeMs() {
        return executionTimeNs / 1_000_000.0;
    }
}
