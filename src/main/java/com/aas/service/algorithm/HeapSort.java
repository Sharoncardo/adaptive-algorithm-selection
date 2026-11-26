package com.aas.service.algorithm;

import org.springframework.stereotype.Component;

@Component
public class HeapSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Heap Sort";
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
        int n = arr.length;
        Counter counter = new Counter();

        long startTime = System.nanoTime();

        // Build max-heap
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(arr, n, i, counter);
        }

        // Extract elements one by one from heap
        for (int i = n - 1; i > 0; i--) {
            swap(arr, 0, i, counter);
            heapify(arr, i, 0, counter);
        }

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

    private void heapify(double[] arr, int n, int i, Counter counter) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < n) {
            counter.comparisons++;
            if (arr[left] > arr[largest]) {
                largest = left;
            }
        }

        if (right < n) {
            counter.comparisons++;
            if (arr[right] > arr[largest]) {
                largest = right;
            }
        }

        if (largest != i) {
            swap(arr, i, largest, counter);
            heapify(arr, n, largest, counter);
        }
    }

    private void swap(double[] arr, int i, int j, Counter counter) {
        double temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
        counter.swaps++;
    }
}
