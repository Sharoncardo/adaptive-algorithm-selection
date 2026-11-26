package com.aas.service.sorting;

import com.aas.dto.SortResultDto;
import com.aas.service.algorithm.*;
import com.aas.service.dataset.DatasetParser;
import com.aas.service.verification.CorrectnessVerifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SortingService {

    public static final int BENCHMARK_REPETITIONS = 5;

    private final InsertionSort insertionSort;
    private final MergeSort mergeSort;
    private final QuickSort quickSort;
    private final HeapSort heapSort;
    private final CorrectnessVerifier correctnessVerifier;
    private final DatasetParser datasetParser;

    /**
     * Retrieves all 4 available sorting algorithms in consistent order.
     */
    public List<SortingAlgorithm> getAllAlgorithms() {
        return List.of(insertionSort, mergeSort, quickSort, heapSort);
    }

    /**
     * Finds algorithm by name (case-insensitive).
     */
    public SortingAlgorithm getAlgorithmByName(String name) {
        if (name == null) {
            return quickSort;
        }
        String clean = name.trim().toLowerCase().replace("_", " ").replace("-", " ");
        for (SortingAlgorithm algo : getAllAlgorithms()) {
            if (algo.getName().toLowerCase().equals(clean) ||
                algo.getName().toLowerCase().contains(clean)) {
                return algo;
            }
        }
        return quickSort;
    }

    /**
     * Executes a single sorting algorithm on the dataset using repeated executions to compute median time.
     */
    public SortResultDto executeSingle(double[] originalData, String algorithmName) {
        SortingAlgorithm algo = getAlgorithmByName(algorithmName);
        return runAlgorithmWithRepeats(algo, originalData, false);
    }

    /**
     * Runs all four algorithms on independent clone copies of the dataset.
     * Uses repeated executions and computes median execution time for robust measurements.
     * Highlights the recommended algorithm and marks the fastest measured algorithm.
     */
    public List<SortResultDto> compareAll(double[] originalData, String selectedAlgorithmName) {
        List<SortResultDto> results = new ArrayList<>();

        for (SortingAlgorithm algo : getAllAlgorithms()) {
            boolean isSelected = algo.getName().equalsIgnoreCase(selectedAlgorithmName);
            SortResultDto result = runAlgorithmWithRepeats(algo, originalData, isSelected);
            results.add(result);
        }

        // Identify the fastest measured algorithm based on median execution time
        SortResultDto fastest = null;
        for (SortResultDto r : results) {
            if (fastest == null || r.getExecutionTimeNs() < fastest.getExecutionTimeNs()) {
                fastest = r;
            }
        }

        if (fastest != null) {
            fastest.setFastest(true);
        }

        return results;
    }

    /**
     * Executes the given algorithm multiple times on independent fresh clones,
     * sorting execution times and taking the median value to avoid JVM noise and JIT spikes.
     */
    private SortResultDto runAlgorithmWithRepeats(SortingAlgorithm algo, double[] originalData, boolean isSelected) {
        int repeats = (originalData.length > 5000) ? 3 : BENCHMARK_REPETITIONS;
        long[] timesNs = new long[repeats];
        SortExecutionResult firstResult = null;

        for (int r = 0; r < repeats; r++) {
            double[] inputCopy = originalData.clone();
            SortExecutionResult exec = algo.sort(inputCopy);
            timesNs[r] = exec.getExecutionTimeNs();
            if (r == 0) {
                firstResult = exec;
            }
        }

        // Sort execution times to find median
        Arrays.sort(timesNs);
        long medianNs = timesNs[repeats / 2];
        double medianMs = Math.round((medianNs / 1_000_000.0) * 10000.0) / 10000.0;
        double minMs = Math.round((timesNs[0] / 1_000_000.0) * 10000.0) / 10000.0;
        double maxMs = Math.round((timesNs[repeats - 1] / 1_000_000.0) * 10000.0) / 10000.0;

        // Verify output correctness (both ordering and conservation of elements)
        CorrectnessVerifier.VerificationResult verification =
                correctnessVerifier.verify(originalData, firstResult.getSortedArray());

        return SortResultDto.builder()
                .algorithmName(algo.getName())
                .executionTimeNs(medianNs)
                .executionTimeMs(medianMs)
                .minTimeMs(minMs)
                .maxTimeMs(maxMs)
                .repetitions(repeats)
                .comparisons(firstResult.getComparisons())
                .swaps(firstResult.getSwaps())
                .totalOperations(firstResult.getTotalOperations())
                .sortedData(datasetParser.toList(firstResult.getSortedArray()))
                .isCorrect(verification.isCorrect())
                .isSorted(verification.isSorted())
                .elementsPreserved(verification.isElementsPreserved())
                .isSelected(isSelected)
                .isFastest(false)
                .statusMessage(verification.getMessage())
                .build();
    }
}
