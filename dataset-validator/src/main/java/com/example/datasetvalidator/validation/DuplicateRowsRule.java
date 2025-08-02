package com.example.datasetvalidator.validation;

import java.util.*;

/**
 * Validates that no duplicate rows exist in the dataset.
 */
public class DuplicateRowsRule implements ValidationRule {
    
    @Override
    public void validate(List<Map<String, String>> data, List<String> headers, 
                        ValidationContext context) {
        Set<String> seenRows = new HashSet<>();
        
        for (int i = 0; i < data.size(); i++) {
            Map<String, String> row = data.get(i);
            String rowSignature = createRowSignature(row, headers);
            
            if (!seenRows.add(rowSignature)) {
                context.addError("Duplicate row found at line " + (i + 2) + ": " + rowSignature);
            }
        }
    }
    
    private String createRowSignature(Map<String, String> row, List<String> headers) {
        return headers.stream()
            .map(header -> header + "=" + row.getOrDefault(header, ""))
            .reduce("", (a, b) -> a + "|" + b);
    }
}
