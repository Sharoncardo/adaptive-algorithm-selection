package com.aas.service.algorithm;

import org.springframework.stereotype.Component;

@Component
public class QuickSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Quick Sort";
    }

    private static class Counter {
        long comparisons = 0;
        long swaps = 0;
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
        Counter counter = new Counter();

        long startTime = System.nanoTime();
        quickSort(arr, 0, arr.length - 1, counter);
        long executionTimeNs = System.nanoTime() - startTime;

        return SortExecutionResult.builder()
                .algorithmName(getName())
                .sortedArray(arr)
                .executionTimeNs(executionTimeNs)
                .comparisons(counter.comparisons)
                .swaps(counter.swaps)
                .totalOperations(counter.comparisons + counter.swaps)
                .build();
    }

    private void quickSort(double[] arr, int low, int high, Counter counter) {
        if (low < high) {
            int pi = partition(arr, low, high, counter);
            quickSort(arr, low, pi - 1, counter);
            quickSort(arr, pi + 1, high, counter);
        }
    }

    private int partition(double[] arr, int low, int high, Counter counter) {
        // Median-of-three pivot selection to prevent worst-case degradation on sorted/reverse-sorted
        int mid = low + (high - low) / 2;
        medianOfThree(arr, low, mid, high, counter);

        // Place median at high - 1 as pivot
        swap(arr, mid, high, counter);
        double pivot = arr[high];

        int i = low - 1;
        for (int j = low; j < high; j++) {
            counter.comparisons++;
            if (arr[j] <= pivot) {
                i++;
                if (i != j) {
                    swap(arr, i, j, counter);
                }
            }
        }
        swap(arr, i + 1, high, counter);
        return i + 1;
    }

    private void medianOfThree(double[] arr, int low, int mid, int high, Counter counter) {
        counter.comparisons++;
        if (arr[low] > arr[mid]) {
            swap(arr, low, mid, counter);
        }
        counter.comparisons++;
        if (arr[low] > arr[high]) {
            swap(arr, low, high, counter);
        }
        counter.comparisons++;
        if (arr[mid] > arr[high]) {
            swap(arr, mid, high, counter);
        }
    }

    private void swap(double[] arr, int i, int j, Counter counter) {
        double temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
        counter.swaps++;
    }
}
