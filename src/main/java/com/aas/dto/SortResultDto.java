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
public class SortResultDto {
    private String algorithmName;
    private long executionTimeNs;       // Median nanoseconds
    private double executionTimeMs;     // Median milliseconds
    private double minTimeMs;           // Minimum recorded time in run series
    private double maxTimeMs;           // Maximum recorded time in run series
    private int repetitions;            // Number of repeated executions (e.g., 5)
    private long comparisons;
    private long swaps;
    private long totalOperations;
    private List<Double> sortedData;
    private boolean isCorrect;
    private boolean isSorted;
    private boolean elementsPreserved;
    private boolean isSelected;         // True if chosen by AAS recommendation
    private boolean isFastest;          // True if fastest measured in this run
    private String statusMessage;
}
