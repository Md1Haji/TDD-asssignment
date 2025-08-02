package com.example.datasetvalidator.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Container for validation results including errors and warnings.
 */
public class ValidationResult {
    private final boolean valid;
    private final List<String> errors;
    private final List<String> warnings;
    
    public ValidationResult(boolean valid, List<String> errors, List<String> warnings) {
        this.valid = valid;
        this.errors = new ArrayList<>(errors);
        this.warnings = new ArrayList<>(warnings);
    }
    
    public boolean isValid() { 
        return valid; 
    }
    
    public List<String> getErrors() { 
        return new ArrayList<>(errors); 
    }
    
    public List<String> getWarnings() { 
        return new ArrayList<>(warnings); 
    }
    
    @Override
    public String toString() {
        return String.format("ValidationResult{valid=%s, errors=%d, warnings=%d}", 
            valid, errors.size(), warnings.size());
    }
}
