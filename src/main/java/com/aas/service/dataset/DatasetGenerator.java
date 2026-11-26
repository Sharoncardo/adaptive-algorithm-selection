package com.aas.service.dataset;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Random;

@Component
public class DatasetGenerator {

    private final Random random = new Random();

    public enum Pattern {
        RANDOM,
        SORTED,
        REVERSE_SORTED,
        DUPLICATE_HEAVY
    }

    public double[] generate(String patternStr, int size, Double min, Double max) {
        if (size < 5 || size > DatasetParser.MAX_DATASET_SIZE) {
            throw new IllegalArgumentException(String.format("Size must be between 5 and %d.", DatasetParser.MAX_DATASET_SIZE));
        }

        Pattern pattern;
        try {
            pattern = Pattern.valueOf(patternStr.toUpperCase().replace("-", "_").replace(" ", "_"));
        } catch (Exception e) {
            pattern = Pattern.RANDOM;
        }

        double minVal = min != null ? min : 1.0;
        double maxVal = max != null ? max : 500.0;
        if (minVal > maxVal) {
            double temp = minVal;
            minVal = maxVal;
            maxVal = temp;
        }

        double[] data = new double[size];

        switch (pattern) {
            case SORTED:
                double step = (maxVal - minVal) / Math.max(1, size - 1);
                for (int i = 0; i < size; i++) {
                    data[i] = Math.round((minVal + i * step) * 10.0) / 10.0;
                }
                Arrays.sort(data);
                break;

            case REVERSE_SORTED:
                double revStep = (maxVal - minVal) / Math.max(1, size - 1);
                for (int i = 0; i < size; i++) {
                    data[i] = Math.round((maxVal - i * revStep) * 10.0) / 10.0;
                }
                Arrays.sort(data);
                for (int i = 0; i < size / 2; i++) {
                    double t = data[i];
                    data[i] = data[size - 1 - i];
                    data[size - 1 - i] = t;
                }
                break;

            case DUPLICATE_HEAVY:
                // Only 3 to 5 unique values repeated across the dataset, ensuring >= 80% duplicates
                int uniqueCount = Math.min(Math.max(3, size / 25), 5);
                double[] pool = new double[uniqueCount];
                for (int i = 0; i < uniqueCount; i++) {
                    pool[i] = Math.round((minVal + random.nextDouble() * (maxVal - minVal)) * 10.0) / 10.0;
                }
                for (int i = 0; i < size; i++) {
                    data[i] = pool[random.nextInt(uniqueCount)];
                }
                break;

            case RANDOM:
            default:
                for (int i = 0; i < size; i++) {
                    data[i] = Math.round((minVal + random.nextDouble() * (maxVal - minVal)) * 10.0) / 10.0;
                }
                break;
        }

        return data;
    }
}
