package com.example.datasetvalidator.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DuplicateRowsRule validation logic.
 */
public class DuplicateRowsRuleTest {
    
    private DuplicateRowsRule rule;
    private ValidationContext context;
    
    @BeforeEach
    void setUp() {
        rule = new DuplicateRowsRule();
        context = new ValidationContext(Collections.emptyMap());
    }
    
    @Test
    @DisplayName("Should pass when no duplicate rows exist")
    void testNoDuplicateRows() {
        // GIVEN: Data with unique rows
        List<String> headers = Arrays.asList("id", "name");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "name", "John"),
            Map.of("id", "2", "name", "Jane"),
            Map.of("id", "3", "name", "Bob")
        );
        
        // WHEN: Validating for duplicates
        rule.validate(data, headers, context);
        
        // THEN: Should have no errors
        assertTrue(context.getErrors().isEmpty());
    }
    
    @Test
    @DisplayName("Should fail when duplicate rows exist")
    void testDuplicateRowsFound() {
        // GIVEN: Data with duplicate rows
        List<String> headers = Arrays.asList("id", "name");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "name", "John"),
            Map.of("id", "2", "name", "Jane"),
            Map.of("id", "1", "name", "John")  // Duplicate
        );
        
        // WHEN: Validating for duplicates
        rule.validate(data, headers, context);
        
        // THEN: Should have error about duplicate row
        assertFalse(context.getErrors().isEmpty());
        assertTrue(context.getErrors().get(0).contains("Duplicate row"));
        assertTrue(context.getErrors().get(0).contains("line 4")); // Third data row = line 4
    }
    
    @Test
    @DisplayName("Should handle empty data gracefully")
    void testEmptyData() {
        // GIVEN: Empty data
        List<String> headers = Arrays.asList("id", "name");
        List<Map<String, String>> data = Collections.emptyList();
        
        // WHEN: Validating for duplicates
        rule.validate(data, headers, context);
        
        // THEN: Should have no errors
        assertTrue(context.getErrors().isEmpty());
    }
}
