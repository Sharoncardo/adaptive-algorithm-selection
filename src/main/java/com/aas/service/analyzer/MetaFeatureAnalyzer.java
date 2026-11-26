package com.aas.service.analyzer;

import com.aas.dto.MetaFeaturesDto;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class MetaFeatureAnalyzer {

    /**
     * Computes mathematical and structural meta-features for the given numeric dataset.
     */
    public MetaFeaturesDto analyze(double[] data) {
        if (data == null || data.length == 0) {
            return MetaFeaturesDto.builder()
                    .size(0)
                    .sortednessPercentage(0.0)
                    .duplicateFrequency(0.0)
                    .minimumValue(0.0)
                    .maximumValue(0.0)
                    .sortednessExplanation("Empty dataset")
                    .duplicateExplanation("No elements present")
                    .build();
        }

        int n = data.length;

        // 1. Minimum and Maximum Values
        double min = data[0];
        double max = data[0];
        double sum = 0.0;
        for (double v : data) {
            if (v < min) min = v;
            if (v > max) max = v;
            sum += v;
        }
        double mean = sum / n;

        // 2. Sortedness Calculation:
        // Percentage of adjacent pairs (arr[i], arr[i+1]) in non-decreasing order
        double sortednessPct;
        if (n <= 1) {
            sortednessPct = 100.0;
        } else {
            int sortedPairs = 0;
            for (int i = 0; i < n - 1; i++) {
                if (data[i] <= data[i + 1]) {
                    sortedPairs++;
                }
            }
            sortednessPct = Math.round(((double) sortedPairs / (n - 1)) * 10000.0) / 100.0;
        }

        // 3. Duplicate Frequency Calculation:
        // Chosen & Documented Definition:
        // Fraction of redundant elements = (Total Elements - Distinct Elements) / Total Elements * 100%
        // Also tracks elements belonging to duplicate groups for enhanced precision
        Map<Double, Integer> freqMap = new HashMap<>(n);
        for (double v : data) {
            freqMap.put(v, freqMap.getOrDefault(v, 0) + 1);
        }
        int distinctCount = freqMap.size();
        double duplicateFrequencyPct = Math.round(((double) (n - distinctCount) / n) * 10000.0) / 100.0;

        int duplicateGroupMembers = 0;
        for (int count : freqMap.values()) {
            if (count > 1) {
                duplicateGroupMembers += count;
            }
        }
        double duplicateClusterRatio = Math.round(((double) duplicateGroupMembers / n) * 10000.0) / 100.0;

        // Descriptions
        String sortednessExp = String.format("%.2f%% of adjacent pairs are in non-decreasing order", sortednessPct);
        String duplicateExp = String.format("%.2f%% redundancy ((%d - %d)/%d elements). %.2f%% of elements belong to duplicate groups.",
                duplicateFrequencyPct, n, distinctCount, n, duplicateClusterRatio);

        Map<String, Object> extra = new HashMap<>();
        extra.put("distinctCount", distinctCount);
        extra.put("duplicateClusterRatio", duplicateClusterRatio);
        extra.put("mean", Math.round(mean * 100.0) / 100.0);
        extra.put("range", Math.round((max - min) * 100.0) / 100.0);

        return MetaFeaturesDto.builder()
                .size(n)
                .sortednessPercentage(sortednessPct)
                .duplicateFrequency(duplicateFrequencyPct)
                .minimumValue(min)
                .maximumValue(max)
                .sortednessExplanation(sortednessExp)
                .duplicateExplanation(duplicateExp)
                .additionalMetrics(extra)
                .build();
    }
}
