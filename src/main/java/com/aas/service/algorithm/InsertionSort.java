package com.aas.service.algorithm;

import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class InsertionSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Insertion Sort";
    }

    @Override
    public SortExecutionResult sort(double[] input) {
        if (input == null || input.length <= 1) {
            return SortExecutionResult.builder()
                    .algorithmName(getName())
                    .sortedArray(input == null ? new double[0] : input.clone())
                    .executionTimeNs(0)
                    .comparisons(0)
                    .swaps(0)
                    .totalOperations(0)
                    .build();
        }

        double[] arr = input.clone();
        int n = arr.length;
        long comparisons = 0;
        long swaps = 0;

        long startTime = System.nanoTime();

        for (int i = 1; i < n; i++) {
            double key = arr[i];
            int j = i - 1;

            while (j >= 0) {
                comparisons++;
                if (arr[j] > key) {
                    arr[j + 1] = arr[j];
                    swaps++;
                    j--;
                } else {
                    break;
                }
            }
            arr[j + 1] = key;
            if (j + 1 != i) {
                swaps++;
            }
        }

        long executionTimeNs = System.nanoTime() - startTime;

        return SortExecutionResult.builder()
                .algorithmName(getName())
                .sortedArray(arr)
                .executionTimeNs(executionTimeNs)
                .comparisons(comparisons)
                .swaps(swaps)
                .totalOperations(comparisons + swaps)
                .build();
    }
}
