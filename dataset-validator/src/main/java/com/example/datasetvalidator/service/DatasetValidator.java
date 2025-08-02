package com.example.datasetvalidator.service;

import com.example.datasetvalidator.model.ValidationResult;
import com.example.datasetvalidator.validation.*;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Main validation service that orchestrates CSV parsing and validation rules.
 * Demonstrates extensible design using Strategy pattern.
 */
@Service
public class DatasetValidator {
    
    /**
     * Validates CSV data against required headers and numeric ranges.
     * 
     * @param csvData Raw CSV content as string
     * @param requiredHeaders Set of required column headers
     * @param numericRanges Map of column names to min/max ranges
     * @return ValidationResult with success status and any errors/warnings
     */
    public ValidationResult validate(String csvData, Set<String> requiredHeaders, 
                                   Map<String, Map<String, Double>> numericRanges) {
        try {
            // Parse CSV data
            CsvParseResult parseResult = parseCsv(csvData);
            
            // Setup validation context with parameters
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("numericRanges", numericRanges);
            ValidationContext context = new ValidationContext(parameters);
            
            // Create and execute validation rules
            List<ValidationRule> rules = createDefaultValidationRules(requiredHeaders);
            
            for (ValidationRule rule : rules) {
                rule.validate(parseResult.getData(), parseResult.getHeaders(), context);
            }
            
            boolean isValid = !context.hasErrors();
            return new ValidationResult(isValid, context.getErrors(), context.getWarnings());
            
        } catch (Exception e) {
            return new ValidationResult(false, 
                Arrays.asList("CSV parsing error: " + e.getMessage()), 
                Collections.emptyList());
        }
    }
    
    /**
     * Creates the default set of validation rules.
     * Can be extended to add custom rules.
     */
    private List<ValidationRule> createDefaultValidationRules(Set<String> requiredHeaders) {
        return Arrays.asList(
            new RequiredHeadersRule(requiredHeaders),
            new DuplicateRowsRule(),
            new NumericRangeRule()
        );
    }
    
    /**
     * Parses CSV string into structured data.
     * Simple implementation - in production, consider using a CSV library.
     */
    private CsvParseResult parseCsv(String csvData) throws Exception {
        if (csvData == null || csvData.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty CSV data");
        }
        
        String[] lines = csvData.split("\\r?\\n");
        
        if (lines.length == 0) {
            throw new IllegalArgumentException("No lines found in CSV");
        }
        
        // Parse headers
        List<String> headers = Arrays.asList(lines[0].split(","));
        for (int i = 0; i < headers.size(); i++) {
            headers.set(i, headers.get(i).trim());
        }
        
        // Parse data rows
        List<Map<String, String>> data = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].trim().isEmpty()) continue; // Skip empty lines
            
            String[] values = lines[i].split(",", -1); // -1 to preserve empty values
            Map<String, String> row = new HashMap<>();
            
            for (int j = 0; j < headers.size(); j++) {
                String header = headers.get(j);
                String value = j < values.length ? values[j].trim() : "";
                row.put(header, value);
            }
            data.add(row);
        }
        
        return new CsvParseResult(headers, data);
    }
    
    /**
     * Internal class to hold CSV parsing results.
     */
    private static class CsvParseResult {
        private final List<String> headers;
        private final List<Map<String, String>> data;
        
        public CsvParseResult(List<String> headers, List<Map<String, String>> data) {
            this.headers = new ArrayList<>(headers);
            this.data = new ArrayList<>(data);
        }
        
        public List<String> getHeaders() { return headers; }
        public List<Map<String, String>> getData() { return data; }
    }
}
