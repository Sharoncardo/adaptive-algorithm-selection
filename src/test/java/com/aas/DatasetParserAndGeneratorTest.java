package com.aas;

import com.aas.service.dataset.DatasetGenerator;
import com.aas.service.dataset.DatasetParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DatasetParserAndGeneratorTest {

    private DatasetParser parser;
    private DatasetGenerator generator;

    @BeforeEach
    void setUp() {
        parser = new DatasetParser();
        generator = new DatasetGenerator();
    }

    @Test
    void testParseValidInputs() {
        double[] r1 = parser.parse("10, 20, 30, 40");
        assertArrayEquals(new double[]{10.0, 20.0, 30.0, 40.0}, r1);

        double[] r2 = parser.parse("5   -12.5   0   99");
        assertArrayEquals(new double[]{5.0, -12.5, 0.0, 99.0}, r2);

        double[] r3 = parser.parse("1;2; 3;4");
        assertArrayEquals(new double[]{1.0, 2.0, 3.0, 4.0}, r3);
    }

    @Test
    void testParseInvalidInputThrows() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("   "));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("12, abc, 34"));
    }

    @Test
    void testGenerateAllPatterns() {
        String[] patterns = {"RANDOM", "SORTED", "REVERSE_SORTED", "DUPLICATE_HEAVY"};
        for (String p : patterns) {
            double[] arr = generator.generate(p, 50, 1.0, 500.0);
            assertNotNull(arr);
            assertEquals(50, arr.length);
        }
    }
}
