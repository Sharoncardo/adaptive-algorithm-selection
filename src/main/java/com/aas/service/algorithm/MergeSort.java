package com.aas.service.algorithm;

import org.springframework.stereotype.Component;

@Component
public class MergeSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Merge Sort";
    }

    private static class Counter {
        long comparisons = 0;
        long moves = 0;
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
        double[] temp = new double[arr.length];
        Counter counter = new Counter();

        long startTime = System.nanoTime();
        mergeSort(arr, temp, 0, arr.length - 1, counter);
        long executionTimeNs = System.nanoTime() - startTime;

        return SortExecutionResult.builder()
                .algorithmName(getName())
                .sortedArray(arr)
                .executionTimeNs(executionTimeNs)
                .comparisons(counter.comparisons)
                .swaps(counter.moves)
                .totalOperations(counter.comparisons + counter.moves)
                .build();
    }

    private void mergeSort(double[] arr, double[] temp, int left, int right, Counter counter) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(arr, temp, left, mid, counter);
            mergeSort(arr, temp, mid + 1, right, counter);
            merge(arr, temp, left, mid, right, counter);
        }
    }

    private void merge(double[] arr, double[] temp, int left, int mid, int right, Counter counter) {
        for (int i = left; i <= right; i++) {
            temp[i] = arr[i];
            counter.moves++;
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            counter.comparisons++;
            if (temp[i] <= temp[j]) {
                arr[k++] = temp[i++];
            } else {
                arr[k++] = temp[j++];
            }
            counter.moves++;
        }

        while (i <= mid) {
            arr[k++] = temp[i++];
            counter.moves++;
        }

        while (j <= right) {
            arr[k++] = temp[j++];
            counter.moves++;
        }
    }
}
