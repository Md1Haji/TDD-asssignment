package com.example.datasetvalidator.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Context object for validation process, collecting errors/warnings
 * and passing parameters between validation rules.
 */
public class ValidationContext {
    private final List<String> errors = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();
    private final Map<String, Object> parameters;
    
    public ValidationContext(Map<String, Object> parameters) {
        this.parameters = new HashMap<>(parameters);
    }
    
    public void addError(String error) { 
        errors.add(error); 
    }
    
    public void addWarning(String warning) { 
        warnings.add(warning); 
    }
    
    public List<String> getErrors() { 
        return new ArrayList<>(errors); 
    }
    
    public List<String> getWarnings() { 
        return new ArrayList<>(warnings); 
    }
    
    public Object getParameter(String key) { 
        return parameters.get(key); 
    }
    
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
