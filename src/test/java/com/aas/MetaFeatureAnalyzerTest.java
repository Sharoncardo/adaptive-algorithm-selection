package com.aas;

import com.aas.dto.MetaFeaturesDto;
import com.aas.service.analyzer.MetaFeatureAnalyzer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MetaFeatureAnalyzerTest {

    private MetaFeatureAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new MetaFeatureAnalyzer();
    }

    @Test
    void testSortedDataset() {
        double[] data = {1.0, 2.0, 3.0, 4.0, 5.0};
        MetaFeaturesDto mf = analyzer.analyze(data);

        assertEquals(5, mf.getSize());
        assertEquals(100.0, mf.getSortednessPercentage(), 0.01);
        assertEquals(0.0, mf.getDuplicateFrequency(), 0.01);
        assertEquals(1.0, mf.getMinimumValue());
        assertEquals(5.0, mf.getMaximumValue());
    }

    @Test
    void testReverseSortedDataset() {
        double[] data = {5.0, 4.0, 3.0, 2.0, 1.0};
        MetaFeaturesDto mf = analyzer.analyze(data);

        assertEquals(5, mf.getSize());
        assertEquals(0.0, mf.getSortednessPercentage(), 0.01);
        assertEquals(0.0, mf.getDuplicateFrequency(), 0.01);
        assertEquals(1.0, mf.getMinimumValue());
        assertEquals(5.0, mf.getMaximumValue());
    }

    @Test
    void testDuplicateHeavyDataset() {
        // 10 elements with only 2 distinct values (5 and 10)
        double[] data = {5.0, 5.0, 10.0, 5.0, 10.0, 5.0, 10.0, 5.0, 5.0, 10.0};
        MetaFeaturesDto mf = analyzer.analyze(data);

        assertEquals(10, mf.getSize());
        // Duplicate frequency = (10 - 2) / 10 = 80.0%
        assertEquals(80.0, mf.getDuplicateFrequency(), 0.01);
    }
}
