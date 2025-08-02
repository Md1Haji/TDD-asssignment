package com.example.datasetvalidator.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RequiredHeadersRule validation logic.
 */
public class RequiredHeadersRuleTest {
    
    private RequiredHeadersRule rule;
    private ValidationContext context;
    
    @BeforeEach
    void setUp() {
        Set<String> requiredHeaders = Set.of("id", "name", "email");
        rule = new RequiredHeadersRule(requiredHeaders);
        context = new ValidationContext(Collections.emptyMap());
    }
    
    @Test
    @DisplayName("Should pass when all required headers are present")
    void testAllRequiredHeadersPresent() {
        // GIVEN: Headers that include all required ones
        List<String> headers = Arrays.asList("id", "name", "email", "age");
        List<Map<String, String>> data = Collections.emptyList();
        
        // WHEN: Validating headers
        rule.validate(data, headers, context);
        
        // THEN: Should have no errors
        assertTrue(context.getErrors().isEmpty());
    }
    
    @Test
    @DisplayName("Should fail when required headers are missing")
    void testMissingRequiredHeaders() {
        // GIVEN: Headers missing some required ones
        List<String> headers = Arrays.asList("id", "age");
        List<Map<String, String>> data = Collections.emptyList();
        
        // WHEN: Validating headers
        rule.validate(data, headers, context);
        
        // THEN: Should have error about missing headers
        assertFalse(context.getErrors().isEmpty());
        assertTrue(context.getErrors().get(0).contains("Missing required headers"));
        assertTrue(context.getErrors().get(0).contains("name"));
        assertTrue(context.getErrors().get(0).contains("email"));
    }
    
    @Test
    @DisplayName("Should handle empty headers list")
    void testEmptyHeaders() {
        // GIVEN: Empty headers list
        List<String> headers = Collections.emptyList();
        List<Map<String, String>> data = Collections.emptyList();
        
        // WHEN: Validating headers
        rule.validate(data, headers, context);
        
        // THEN: Should have error about all missing headers
        assertFalse(context.getErrors().isEmpty());
        assertTrue(context.getErrors().get(0).contains("Missing required headers"));
    }
}
