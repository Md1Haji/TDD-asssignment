package com.example.datasetvalidator.validation;

import java.util.List;
import java.util.Map;

/**
 * Validates that numeric values fall within specified ranges.
 */
public class NumericRangeRule implements ValidationRule {
    
    @Override
    public void validate(List<Map<String, String>> data, List<String> headers, 
                        ValidationContext context) {
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Double>> ranges = 
            (Map<String, Map<String, Double>>) context.getParameter("numericRanges");
        
        if (ranges == null || ranges.isEmpty()) return;
        
        for (int i = 0; i < data.size(); i++) {
            Map<String, String> row = data.get(i);
            
            for (String column : ranges.keySet()) {
                validateNumericValue(row, column, ranges.get(column), i + 2, context);
            }
        }
    }
    
    private void validateNumericValue(Map<String, String> row, String column, 
                                    Map<String, Double> range, int rowNumber, 
                                    ValidationContext context) {
        String value = row.get(column);
        if (value == null || value.trim().isEmpty()) return;
        
        try {
            double numValue = Double.parseDouble(value.trim());
            Double min = range.get("min");
            Double max = range.get("max");
            
            if (min != null && numValue < min) {
                context.addError(String.format(
                    "Value %.2f in column '%s' at row %d is below minimum %.2f", 
                    numValue, column, rowNumber, min));
            }
            
            if (max != null && numValue > max) {
                context.addError(String.format(
                    "Value %.2f in column '%s' at row %d is above maximum %.2f", 
                    numValue, column, rowNumber, max));
            }
        } catch (NumberFormatException e) {
            context.addError(String.format(
                "Invalid numeric value '%s' in column '%s' at row %d", 
                value, column, rowNumber));
        }
    }
}
