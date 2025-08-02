package com.example.datasetvalidator.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for NumericRangeRule validation logic.
 */
public class NumericRangeRuleTest {
    
    private NumericRangeRule rule;
    private ValidationContext context;
    
    @BeforeEach
    void setUp() {
        rule = new NumericRangeRule();
        
        // Setup numeric ranges
        Map<String, Object> parameters = Map.of(
            "numericRanges", Map.of(
                "score", Map.of("min", 0.0, "max", 100.0),
                "rating", Map.of("min", 1.0, "max", 5.0)
            )
        );
        context = new ValidationContext(parameters);
    }
    
    @Test
    @DisplayName("Should pass when all numeric values are within range")
    void testValidNumericValues() {
        // GIVEN: Data with values within allowed ranges
        List<String> headers = Arrays.asList("id", "score", "rating");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "score", "85", "rating", "4.5"),
            Map.of("id", "2", "score", "92", "rating", "3.8")
        );
        
        // WHEN: Validating numeric ranges
        rule.validate(data, headers, context);
        
        // THEN: Should have no errors
        assertTrue(context.getErrors().isEmpty());
    }
    
    @Test
    @DisplayName("Should fail when values are above maximum")
    void testValuesAboveMaximum() {
        // GIVEN: Data with values above maximum
        List<String> headers = Arrays.asList("id", "score");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "score", "150") // Above max of 100
        );
        
        // WHEN: Validating numeric ranges
        rule.validate(data, headers, context);
        
        // THEN: Should have error about value above maximum
        assertFalse(context.getErrors().isEmpty());
        assertTrue(context.getErrors().get(0).contains("above maximum"));
        assertTrue(context.getErrors().get(0).contains("150.00"));
    }
    
    @Test
    @DisplayName("Should fail when values are below minimum")
    void testValuesBelowMinimum() {
        // GIVEN: Data with values below minimum
        List<String> headers = Arrays.asList("id", "score");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "score", "-10") // Below min of 0
        );
        
        // WHEN: Validating numeric ranges
        rule.validate(data, headers, context);
        
        // THEN: Should have error about value below minimum
        assertFalse(context.getErrors().isEmpty());
        assertTrue(context.getErrors().get(0).contains("below minimum"));
        assertTrue(context.getErrors().get(0).contains("-10.00"));
    }
    
    @Test
    @DisplayName("Should fail for invalid numeric format")
    void testInvalidNumericFormat() {
        // GIVEN: Data with non-numeric values
        List<String> headers = Arrays.asList("id", "score");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "score", "not-a-number")
        );
        
        // WHEN: Validating numeric ranges
        rule.validate(data, headers, context);
        
        // THEN: Should have error about invalid numeric value
        assertFalse(context.getErrors().isEmpty());
        assertTrue(context.getErrors().get(0).contains("Invalid numeric value"));
        assertTrue(context.getErrors().get(0).contains("'not-a-number'"));
    }
    
    @Test
    @DisplayName("Should skip validation when no ranges configured")
    void testNoRangesConfigured() {
        // GIVEN: Context with no numeric ranges
        ValidationContext emptyContext = new ValidationContext(Collections.emptyMap());
        List<String> headers = Arrays.asList("id", "score");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "score", "150")
        );
        
        // WHEN: Validating with no ranges
        rule.validate(data, headers, emptyContext);
        
        // THEN: Should have no errors (no validation applied)
        assertTrue(emptyContext.getErrors().isEmpty());
    }
    
    @Test
    @DisplayName("Should handle empty or null values gracefully")
    void testEmptyValues() {
        // GIVEN: Data with empty/null values
        List<String> headers = Arrays.asList("id", "score");
        List<Map<String, String>> data = Arrays.asList(
            Map.of("id", "1", "score", ""),
            Map.of("id", "2") // Missing score key
        );
        
        // WHEN: Validating numeric ranges
        rule.validate(data, headers, context);
        
        // THEN: Should have no errors (empty values skipped)
        assertTrue(context.getErrors().isEmpty());
    }
}
