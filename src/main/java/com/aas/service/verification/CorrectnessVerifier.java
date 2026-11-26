package com.aas.service.verification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class CorrectnessVerifier {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class VerificationResult {
        private final boolean correct;
        private final boolean sorted;
        private final boolean elementsPreserved;
        private final String message;
    }

    /**
     * Verifies both that:
     * 1. The output array is monotonically non-decreasing.
     * 2. The multiset of elements in the output is identical to the multiset of input elements.
     */
    public VerificationResult verify(double[] original, double[] sorted) {
        if (original == null && sorted == null) {
            return VerificationResult.builder()
                    .correct(true)
                    .sorted(true)
                    .elementsPreserved(true)
                    .message("Both arrays are null - trivially verified")
                    .build();
        }

        if (original == null || sorted == null) {
            return VerificationResult.builder()
                    .correct(false)
                    .sorted(false)
                    .elementsPreserved(false)
                    .message("One array is null while the other is not")
                    .build();
        }

        if (original.length != sorted.length) {
            return VerificationResult.builder()
                    .correct(false)
                    .sorted(false)
                    .elementsPreserved(false)
                    .message(String.format("Length mismatch: original has %d, sorted has %d",
                            original.length, sorted.length))
                    .build();
        }

        // 1. Verify sortedness: non-decreasing order
        boolean isSorted = true;
        for (int i = 0; i < sorted.length - 1; i++) {
            if (sorted[i] > sorted[i + 1]) {
                isSorted = false;
                return VerificationResult.builder()
                        .correct(false)
                        .sorted(false)
                        .elementsPreserved(false)
                        .message(String.format("Inversion detected at index %d: %s > %s",
                                i, sorted[i], sorted[i + 1]))
                        .build();
            }
        }

        // 2. Verify multiset preservation: counts of each value
        Map<Double, Integer> countMap = new HashMap<>(original.length);
        for (double val : original) {
            countMap.put(val, countMap.getOrDefault(val, 0) + 1);
        }

        boolean elementsPreserved = true;
        for (double val : sorted) {
            Integer count = countMap.get(val);
            if (count == null || count <= 0) {
                elementsPreserved = false;
                return VerificationResult.builder()
                        .correct(false)
                        .sorted(true)
                        .elementsPreserved(false)
                        .message(String.format("Element %s in sorted output was not present in original input", val))
                        .build();
            }
            if (count == 1) {
                countMap.remove(val);
            } else {
                countMap.put(val, count - 1);
            }
        }

        if (!countMap.isEmpty()) {
            elementsPreserved = false;
            return VerificationResult.builder()
                    .correct(false)
                    .sorted(true)
                    .elementsPreserved(false)
                    .message("Some original elements were missing from sorted output")
                    .build();
        }

        return VerificationResult.builder()
                .correct(true)
                .sorted(true)
                .elementsPreserved(true)
                .message("Verified: Array is in non-decreasing order and all elements are conserved")
                .build();
    }
}
