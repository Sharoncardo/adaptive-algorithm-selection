package com.aas;

import com.aas.dto.AlgorithmSelectionDto;
import com.aas.dto.MetaFeaturesDto;
import com.aas.service.selector.AlgorithmSelectionEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AlgorithmSelectionEngineTest {

    private AlgorithmSelectionEngine engine;

    @BeforeEach
    void setUp() {
        engine = new AlgorithmSelectionEngine();
    }

    @Test
    void testSmallDatasetRule() {
        MetaFeaturesDto mf = MetaFeaturesDto.builder()
                .size(20)
                .sortednessPercentage(50.0)
                .duplicateFrequency(10.0)
                .build();

        AlgorithmSelectionDto sel = engine.selectAlgorithm(mf);
        assertEquals("Insertion Sort", sel.getSelectedAlgorithm());
        assertEquals("RULE_1_SMALL_DATASET", sel.getRuleApplied());
    }

    @Test
    void testNearlySortedRule() {
        MetaFeaturesDto mf = MetaFeaturesDto.builder()
                .size(100)
                .sortednessPercentage(92.0)
                .duplicateFrequency(5.0)
                .build();

        AlgorithmSelectionDto sel = engine.selectAlgorithm(mf);
        assertEquals("Insertion Sort", sel.getSelectedAlgorithm());
        assertEquals("RULE_2_NEARLY_SORTED", sel.getRuleApplied());
    }

    @Test
    void testReverseSortedRule() {
        MetaFeaturesDto mf = MetaFeaturesDto.builder()
                .size(100)
                .sortednessPercentage(8.0)
                .duplicateFrequency(5.0)
                .build();

        AlgorithmSelectionDto sel = engine.selectAlgorithm(mf);
        assertEquals("Merge Sort", sel.getSelectedAlgorithm());
        assertEquals("RULE_3_REVERSE_SORTED", sel.getRuleApplied());
    }

    @Test
    void testDuplicateHeavyRule() {
        MetaFeaturesDto mf = MetaFeaturesDto.builder()
                .size(150)
                .sortednessPercentage(50.0)
                .duplicateFrequency(65.0)
                .build();

        AlgorithmSelectionDto sel = engine.selectAlgorithm(mf);
        assertEquals("Merge Sort", sel.getSelectedAlgorithm());
        assertEquals("RULE_4_HIGH_DUPLICATES", sel.getRuleApplied());
    }

    @Test
    void testLargeDatasetRule() {
        MetaFeaturesDto mf = MetaFeaturesDto.builder()
                .size(3500)
                .sortednessPercentage(50.0)
                .duplicateFrequency(10.0)
                .build();

        AlgorithmSelectionDto sel = engine.selectAlgorithm(mf);
        assertEquals("Heap Sort", sel.getSelectedAlgorithm());
        assertEquals("RULE_5_LARGE_DATASET_INPLACE", sel.getRuleApplied());
    }

    @Test
    void testGeneralRandomRule() {
        MetaFeaturesDto mf = MetaFeaturesDto.builder()
                .size(500)
                .sortednessPercentage(52.0)
                .duplicateFrequency(15.0)
                .build();

        AlgorithmSelectionDto sel = engine.selectAlgorithm(mf);
        assertEquals("Quick Sort", sel.getSelectedAlgorithm());
        assertEquals("RULE_6_GENERAL_RANDOM", sel.getRuleApplied());
    }
}
