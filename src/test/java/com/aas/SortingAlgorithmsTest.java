package com.aas;

import com.aas.service.algorithm.*;
import com.aas.service.verification.CorrectnessVerifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SortingAlgorithmsTest {

    private InsertionSort insertionSort;
    private MergeSort mergeSort;
    private QuickSort quickSort;
    private HeapSort heapSort;
    private CorrectnessVerifier verifier;

    @BeforeEach
    void setUp() {
        insertionSort = new InsertionSort();
        mergeSort = new MergeSort();
        quickSort = new QuickSort();
        heapSort = new HeapSort();
        verifier = new CorrectnessVerifier();
    }

    @Test
    void testAllAlgorithmsOnVariousInputs() {
        List<SortingAlgorithm> algos = List.of(insertionSort, mergeSort, quickSort, heapSort);

        double[][] testCases = {
                {45.0, -3.2, 12.0, 8.5, 0.0, 99.1, -15.0, 22.0}, // mixed positive & negative
                {1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0},             // already sorted
                {7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0},             // reverse sorted
                {5.0, 2.0, 5.0, 5.0, 2.0, 5.0, 2.0, 5.0, 2.0},    // duplicate heavy
                {42.0},                                           // single element
                {}                                                // empty
        };

        for (SortingAlgorithm algo : algos) {
            for (double[] original : testCases) {
                SortExecutionResult result = algo.sort(original);
                assertNotNull(result);
                assertEquals(algo.getName(), result.getAlgorithmName());

                CorrectnessVerifier.VerificationResult v = verifier.verify(original, result.getSortedArray());
                assertTrue(v.isCorrect(), String.format("%s failed on %s: %s", algo.getName(), java.util.Arrays.toString(original), v.getMessage()));
                assertTrue(v.isSorted());
                assertTrue(v.isElementsPreserved());

                if (original.length > 1) {
                    assertTrue(result.getTotalOperations() > 0, "Operations should be > 0 for multi-element array");
                }
            }
        }
    }
}
