package com.example.datasetvalidator;

import com.example.datasetvalidator.model.ValidationResult;
import com.example.datasetvalidator.service.DatasetValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Performance tests to ensure validator handles large datasets efficiently.
 */
@SpringBootTest
public class DatasetValidatorPerformanceTest {
    
    private DatasetValidator validator;
    
    @BeforeEach
    void setUp() {
        validator = new DatasetValidator();
    }
    
    @Test
    @DisplayName("Should handle large dataset efficiently")
    void testLargeDatasetPerformance() {
        // GIVEN: Large CSV dataset (10,000 rows)
        StringBuilder csvBuilder = new StringBuilder("id,label,value\n");
        for (int i = 1; i <= 10000; i++) {
            csvBuilder.append(String.format("%d,item_%d,%d\n", i, i, i % 100));
        }
        String largeCsv = csvBuilder.toString();
        
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        Map<String, Map<String, Double>> ranges = Map.of(
            "value", Map.of("min", 0.0, "max", 100.0)
        );
        
        // WHEN: Validating large dataset
        long startTime = System.currentTimeMillis();
        ValidationResult result = validator.validate(largeCsv, requiredHeaders, ranges);
        long endTime = System.currentTimeMillis();
        
        // THEN: Should complete in reasonable time (< 5 seconds) and be valid
        assertTrue(result.isValid(), "Large dataset should be valid");
        assertTrue((endTime - startTime) < 5000, "Should complete within 5 seconds");
        System.out.printf("Large dataset validation took %d ms%n", endTime - startTime);
    }
    
    @Test
    @DisplayName("Should detect duplicates in large dataset efficiently")
    void testDuplicateDetectionPerformance() {
        // GIVEN: Large CSV with some duplicates
        StringBuilder csvBuilder = new StringBuilder("id,label,value\n");
        for (int i = 1; i <= 5000; i++) {
            csvBuilder.append(String.format("%d,item_%d,%d\n", i, i, i % 100));
        }
        // Add some duplicates
        csvBuilder.append("1,item_1,1\n");
        csvBuilder.append("2,item_2,2\n");
        
        String csvWithDuplicates = csvBuilder.toString();
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        
        // WHEN: Validating for duplicates
        long startTime = System.currentTimeMillis();
        ValidationResult result = validator.validate(csvWithDuplicates, requiredHeaders, Collections.emptyMap());
        long endTime = System.currentTimeMillis();
        
        // THEN: Should detect duplicates efficiently
        assertFalse(result.isValid(), "Should detect duplicates");
        assertEquals(2, result.getErrors().size(), "Should find 2 duplicate rows");
        assertTrue((endTime - startTime) < 3000, "Should complete within 3 seconds");
        System.out.printf("Duplicate detection took %d ms%n", endTime - startTime);
    }
}
