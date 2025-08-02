package com.example.datasetvalidator.model;

import java.util.List;

/**
 * API response DTO for dataset validation results.
 */
public class DatasetValidationResponse {
    private final boolean valid;
    private final List<String> errors;
    private final List<String> warnings;
    private final String filename;
    
    public DatasetValidationResponse(boolean valid, List<String> errors, 
                                   List<String> warnings, String filename) {
        this.valid = valid;
        this.errors = errors;
        this.warnings = warnings;
        this.filename = filename;
    }
    
    public boolean isValid() { return valid; }
    public List<String> getErrors() { return errors; }
    public List<String> getWarnings() { return warnings; }
    public String getFilename() { return filename; }
}
