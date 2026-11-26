package com.aas.service.selector;

import com.aas.dto.AlgorithmSelectionDto;
import com.aas.dto.MetaFeaturesDto;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AlgorithmSelectionEngine {

    public static final int SMALL_DATASET_THRESHOLD = 45;
    public static final double HIGH_SORTEDNESS_THRESHOLD = 85.0;
    public static final double REVERSE_SORTED_THRESHOLD = 15.0;
    public static final double HIGH_DUPLICATE_THRESHOLD = 40.0;
    public static final int LARGE_DATASET_THRESHOLD = 2000;

    /**
     * Evaluates explicit, rule-based decision logic on extracted dataset meta-features.
     * Returns the selected algorithm, justification, applied rule identifier, and evaluated criteria breakdown.
     */
    public AlgorithmSelectionDto selectAlgorithm(MetaFeaturesDto features) {
        int n = features.getSize();
        double sortedness = features.getSortednessPercentage();
        double dupFreq = features.getDuplicateFrequency();

        String algorithm;
        String reason;
        String ruleId;
        String complexity;
        String confidence;
        List<String> criteria = new ArrayList<>();

        Map<String, Object> propsUsed = new LinkedHashMap<>();
        propsUsed.put("datasetSize", n);
        propsUsed.put("sortednessPercentage", sortedness);
        propsUsed.put("duplicateFrequency", dupFreq);
        propsUsed.put("minValue", features.getMinimumValue());
        propsUsed.put("maxValue", features.getMaximumValue());

        // Rule 1: Small Dataset Rule
        if (n <= SMALL_DATASET_THRESHOLD) {
            algorithm = "Insertion Sort";
            ruleId = "RULE_1_SMALL_DATASET";
            reason = String.format("Dataset size (N = %d) is within the small-dataset threshold (N <= %d). " +
                    "For small inputs, Insertion Sort's minimal constant factors, zero recursive stack frames, and contiguous L1 cache access " +
                    "outperform divide-and-conquer algorithms like Merge Sort and Quick Sort.",
                    n, SMALL_DATASET_THRESHOLD);
            complexity = "Time: O(N) best, O(N^2) worst | Space: O(1) in-place | Stable: Yes";
            confidence = "High Confidence - Minimal Constant Overhead";

            criteria.add(String.format("Dataset size %d <= threshold %d: TRUE", n, SMALL_DATASET_THRESHOLD));
            criteria.add("Bypasses recursion and auxiliary array allocation costs.");
        }
        // Rule 2: Nearly Sorted Rule
        else if (sortedness >= HIGH_SORTEDNESS_THRESHOLD) {
            algorithm = "Insertion Sort";
            ruleId = "RULE_2_NEARLY_SORTED";
            reason = String.format("Dataset exhibits high sortedness (%.2f%% >= %.0f%%). " +
                    "Insertion Sort is naturally adaptive: its inner loop terminates immediately on ordered adjacent elements. " +
                    "It runs in near-linear time O(N + d) where d is the inversion count, surpassing O(N log N) divide-and-conquer methods.",
                    sortedness, HIGH_SORTEDNESS_THRESHOLD);
            complexity = "Time: Adaptive O(N + d) where d = inversions | Space: O(1) in-place | Stable: Yes";
            confidence = "Optimal Match - Adaptive Presorted Advantage";

            criteria.add(String.format("Sortedness %.2f%% >= threshold %.0f%%: TRUE", sortedness, HIGH_SORTEDNESS_THRESHOLD));
            criteria.add(String.format("Inversion count is minimal; inner shift loop breaks in O(1) time per element."));
        }
        // Rule 3: Pathological Reverse-Sorted Order Rule
        else if (sortedness <= REVERSE_SORTED_THRESHOLD) {
            algorithm = "Merge Sort";
            ruleId = "RULE_3_REVERSE_SORTED";
            reason = String.format("Dataset is predominantly reverse-ordered (sortedness = %.2f%% <= %.0f%%). " +
                    "Merge Sort provides a strict, deterministic O(N log N) worst-case time guarantee via balanced divide-and-conquer, " +
                    "completely avoiding quadratic partition degradation risks present in standard Quick Sort implementations.",
                    sortedness, REVERSE_SORTED_THRESHOLD);
            complexity = "Time: O(N log N) guaranteed best/avg/worst | Space: O(N) auxiliary | Stable: Yes";
            confidence = "High Confidence - Worst-Case O(N log N) Guard";

            criteria.add(String.format("Sortedness %.2f%% <= reverse threshold %.0f%%: TRUE", sortedness, REVERSE_SORTED_THRESHOLD));
            criteria.add("Maximum inversion density: guarantees balanced logarithmic tree depth.");
        }
        // Rule 4: High Duplicate Frequency Rule
        else if (dupFreq >= HIGH_DUPLICATE_THRESHOLD) {
            algorithm = "Merge Sort";
            ruleId = "RULE_4_HIGH_DUPLICATES";
            reason = String.format("Dataset contains substantial duplicate density (duplicate frequency = %.2f%% >= %.0f%%). " +
                    "Merge Sort guarantees stable subproblem partitioning and predictable O(N log N) runtime without encountering " +
                    "the unbalanced split degradation that affects two-way Quick Sort partitioning on repeated keys.",
                    dupFreq, HIGH_DUPLICATE_THRESHOLD);
            complexity = "Time: O(N log N) guaranteed | Space: O(N) auxiliary | Stable: Yes";
            confidence = "Optimal Match - Clustered Duplicate Stability";

            criteria.add(String.format("Duplicate frequency %.2f%% >= threshold %.0f%%: TRUE", dupFreq, HIGH_DUPLICATE_THRESHOLD));
            criteria.add("Guarantees stable key conservation and balanced divide-and-conquer subproblems.");
        }
        // Rule 5: Large Dataset Memory-Constrained Rule
        else if (n >= LARGE_DATASET_THRESHOLD) {
            algorithm = "Heap Sort";
            ruleId = "RULE_5_LARGE_DATASET_INPLACE";
            reason = String.format("Dataset size (N = %d >= %d) is large. " +
                    "Heap Sort guarantees O(N log N) worst-case performance strictly in-place with O(1) auxiliary memory, " +
                    "eliminating both Merge Sort's O(N) external buffer allocations and Quick Sort's deep recursion call-stack.",
                    n, LARGE_DATASET_THRESHOLD);
            complexity = "Time: O(N log N) guaranteed | Space: O(1) strictly in-place | Stable: No";
            confidence = "High Confidence - In-Place Memory Efficiency";

            criteria.add(String.format("Dataset size %d >= large threshold %d: TRUE", n, LARGE_DATASET_THRESHOLD));
            criteria.add("Zero additional memory allocation (O(1) space) and guaranteed O(N log N) upper bound.");
        }
        // Rule 6: General Random Distribution Rule (Default)
        else {
            algorithm = "Quick Sort";
            ruleId = "RULE_6_GENERAL_RANDOM";
            reason = String.format("Dataset exhibits a general unsorted distribution (N = %d, sortedness = %.2f%%, duplicates = %.2f%%). " +
                    "Quick Sort delivers exceptional average-case O(N log N) runtime with tight inner loops and superior CPU cache locality, " +
                    "making it the industry-standard general-purpose sorting algorithm.",
                    n, sortedness, dupFreq);
            complexity = "Time: O(N log N) avg, O(N^2) worst | Space: O(log N) stack | Stable: No";
            confidence = "High Confidence - Optimal Cache-Friendly Average Case";

            criteria.add("Default general-distribution criteria met.");
            criteria.add(String.format("Balanced median-of-three pivot selection delivers fastest empirical throughput for N=%d.", n));
        }

        propsUsed.put("ruleApplied", ruleId);

        return AlgorithmSelectionDto.builder()
                .selectedAlgorithm(algorithm)
                .selectionReason(reason)
                .ruleApplied(ruleId)
                .propertiesUsed(propsUsed)
                .theoreticalComplexity(complexity)
                .confidenceRating(confidence)
                .decisionBreakdown(criteria)
                .build();
    }
}
