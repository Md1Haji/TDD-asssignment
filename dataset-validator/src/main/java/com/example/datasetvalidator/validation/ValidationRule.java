package com.example.datasetvalidator.validation;

import java.util.List;
import java.util.Map;

/**
 * Strategy interface for extensible validation rules.
 * Allows adding new validation logic without modifying existing code.
 */
public interface ValidationRule {
    /**
     * Validate the given data and add any errors/warnings to the context.
     * 
     * @param data Parsed CSV data as list of row maps
     * @param headers List of column headers
     * @param context Validation context for collecting errors/warnings
     */
    void validate(List<Map<String, String>> data, List<String> headers, 
                 ValidationContext context);
}
