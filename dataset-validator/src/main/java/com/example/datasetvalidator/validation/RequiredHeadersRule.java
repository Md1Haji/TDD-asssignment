package com.example.datasetvalidator.validation;

import java.util.*;

/**
 * Validates that all required headers are present in the CSV.
 */
public class RequiredHeadersRule implements ValidationRule {
    private final Set<String> requiredHeaders;
    
    public RequiredHeadersRule(Set<String> requiredHeaders) {
        this.requiredHeaders = new HashSet<>(requiredHeaders);
    }
    
    @Override
    public void validate(List<Map<String, String>> data, List<String> headers, 
                        ValidationContext context) {
        Set<String> actualHeaders = new HashSet<>(headers);
        Set<String> missing = new HashSet<>(requiredHeaders);
        missing.removeAll(actualHeaders);
        
        if (!missing.isEmpty()) {
            context.addError("Missing required headers: " + missing);
        }
    }
}
