package com.example.datasetvalidator;

import com.example.datasetvalidator.model.ValidationResult;
import com.example.datasetvalidator.service.DatasetValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DatasetValidator demonstrating TDD approach.
 * Tests written FIRST (RED), then implementation (GREEN), then refactored.
 */
@SpringBootTest
public class DatasetValidatorTest {
    
    private DatasetValidator validator;
    
    @BeforeEach
    void setUp() {
        validator = new DatasetValidator();
    }
    
    // ===== FAILING TESTS WRITTEN FIRST (RED PHASE) =====
    
    @Test
    @DisplayName("TDD RED: Should fail when required headers are missing")
    void testMissingRequiredHeaders_FailingTestFirst() {
        // GIVEN: CSV with different headers than required
        String csvData = "id,name,score\n1,John,85\n2,Jane,92";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, Collections.emptyMap());
        
        // THEN: Should fail with missing headers error
        assertFalse(result.isValid(), "Should fail validation");
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("Missing required headers")),
            "Should contain missing headers error");
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("label") && error.contains("value")),
            "Should identify specific missing headers");
    }
    
    @Test
    @DisplayName("TDD RED: Should fail when duplicate rows are found")
    void testDuplicateRows_FailingTestFirst() {
        // GIVEN: CSV with duplicate rows
        String csvData = "id,label,value\n1,cat,10\n2,dog,15\n1,cat,10";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, Collections.emptyMap());
        
        // THEN: Should fail with duplicate row error
        assertFalse(result.isValid(), "Should fail validation");
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("Duplicate row")),
            "Should contain duplicate row error");
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("line 4")),
            "Should identify duplicate row line number");
    }
    
    // ===== PASSING TESTS (GREEN PHASE) =====
    
    @Test
    @DisplayName("TDD GREEN: Should pass validation for valid CSV")
    void testValidCsv_PassingTest() {
        // GIVEN: Valid CSV with all requirements met
        String csvData = "id,label,value\n1,cat,10\n2,dog,15\n3,bird,5";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        Map<String, Map<String, Double>> ranges = Map.of(
            "value", Map.of("min", 0.0, "max", 20.0)
        );
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, ranges);
        
        // THEN: Should pass validation
        assertTrue(result.isValid(), "Should pass validation");
        assertTrue(result.getErrors().isEmpty(), "Should have no errors");
        assertEquals(0, result.getWarnings().size(), "Should have no warnings");
    }
    
    @Test
    @DisplayName("Should fail when numeric values are out of range")
    void testNumericRangeViolation() {
        // GIVEN: CSV with values outside allowed range
        String csvData = "id,label,value\n1,cat,25\n2,dog,15";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        Map<String, Map<String, Double>> ranges = Map.of(
            "value", Map.of("min", 0.0, "max", 20.0)
        );
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, ranges);
        
        // THEN: Should fail with range violation error
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("above maximum")));
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("25.00") && error.contains("20.00")));
    }
    
    @Test
    @DisplayName("Should fail for invalid numeric values")
    void testInvalidNumericValue() {
        // GIVEN: CSV with non-numeric values in numeric column
        String csvData = "id,label,value\n1,cat,abc\n2,dog,15";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        Map<String, Map<String, Double>> ranges = Map.of(
            "value", Map.of("min", 0.0, "max", 20.0)
        );
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, ranges);
        
        // THEN: Should fail with invalid numeric value error
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("Invalid numeric value")));
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("'abc'")));
    }
    
    @Test
    @DisplayName("Should handle empty CSV gracefully")
    void testEmptyCsv() {
        // GIVEN: Empty CSV data
        String csvData = "";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, Collections.emptyMap());
        
        // THEN: Should fail with parsing error
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream()
            .anyMatch(error -> error.contains("parsing error")));
    }
    
    @Test
    @DisplayName("Should handle CSV with only headers")
    void testCsvWithOnlyHeaders() {
        // GIVEN: CSV with headers but no data rows
        String csvData = "id,label,value";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, Collections.emptyMap());
        
        // THEN: Should pass validation (headers present, no data to validate)
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    @DisplayName("Should validate multiple numeric columns")
    void testMultipleNumericColumns() {
        // GIVEN: CSV with multiple numeric columns
        String csvData = "id,score,rating\n1,85,4.5\n2,92,3.8";
        Set<String> requiredHeaders = Set.of("id", "score", "rating");
        Map<String, Map<String, Double>> ranges = Map.of(
            "score", Map.of("min", 0.0, "max", 100.0),
            "rating", Map.of("min", 1.0, "max", 5.0)
        );
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, ranges);
        
        // THEN: Should pass validation
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    @DisplayName("Should handle missing numeric range parameters")
    void testMissingNumericRanges() {
        // GIVEN: CSV with numeric column but no range specified
        String csvData = "id,label,value\n1,cat,10\n2,dog,15";
        Set<String> requiredHeaders = Set.of("id", "label", "value");
        Map<String, Map<String, Double>> ranges = Collections.emptyMap();
        
        // WHEN: Validating the CSV
        ValidationResult result = validator.validate(csvData, requiredHeaders, ranges);
        
        // THEN: Should pass validation (no range validation applied)
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
}
