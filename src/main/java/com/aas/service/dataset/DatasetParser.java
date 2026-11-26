package com.aas.service.dataset;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DatasetParser {

    public static final int MAX_DATASET_SIZE = 10000;

    /**
     * Parses a string of numbers separated by commas, spaces, tabs, newlines, or semicolons.
     * Supports negative numbers, decimal values, integers, and scientific notation (e.g., -14.5, 0, 100, 1e3).
     * Throws IllegalArgumentException on invalid tokens or empty input.
     */
    public double[] parse(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Dataset cannot be empty. Please enter numeric values or generate a dataset.");
        }

        // Split by commas, semicolons, or any whitespace sequences
        String[] tokens = rawInput.trim().split("[,;\\s]+");
        if (tokens.length == 0 || (tokens.length == 1 && tokens[0].trim().isEmpty())) {
            throw new IllegalArgumentException("No numeric values found in the input string.");
        }

        if (tokens.length > MAX_DATASET_SIZE) {
            throw new IllegalArgumentException(String.format("Dataset size (%d) exceeds the safe execution maximum of %d elements.",
                    tokens.length, MAX_DATASET_SIZE));
        }

        double[] result = new double[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i].trim();
            if (token.isEmpty()) {
                continue;
            }
            try {
                result[i] = Double.parseDouble(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(String.format("Malformed number '%s' at token position %d. Only numeric values (including negative numbers and decimals) are permitted.",
                        token, i + 1));
            }
        }

        return result;
    }

    /**
     * Formats an array of doubles as a clean comma-separated string.
     * Omits decimal point if value is an exact integer.
     */
    public String format(double[] array) {
        if (array == null || array.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            double val = array[i];
            if (val == Math.floor(val) && !Double.isInfinite(val)) {
                sb.append((long) val);
            } else {
                sb.append(val);
            }
            if (i < array.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public List<Double> toList(double[] array) {
        if (array == null) {
            return new ArrayList<>();
        }
        List<Double> list = new ArrayList<>(array.length);
        for (double d : array) {
            list.add(d);
        }
        return list;
    }

    public double[] toArray(List<Double> list) {
        if (list == null) {
            return new double[0];
        }
        double[] arr = new double[list.size()];
        for (int i = 0; i < list.size(); i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }
}
