package com.example.datasetvalidator.controller;

import com.example.datasetvalidator.model.DatasetValidationResponse;
import com.example.datasetvalidator.model.ValidationResult;
import com.example.datasetvalidator.service.DatasetValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * REST controller for dataset validation endpoints.
 * Provides API for validating CSV files with configurable rules.
 */
@RestController
@RequestMapping("/api/datasets")
@CrossOrigin(origins = "*")
public class DatasetController {
    
    @Autowired
    private DatasetValidator validator;
    
    /**
     * Validates uploaded CSV file against specified requirements.
     * 
     * @param file CSV file to validate
     * @param requiredHeadersStr Comma-separated list of required headers
     * @param numericRangesStr Semicolon-separated ranges (e.g., "value:0,20;score:0,100")
     * @return Validation result with success status and error details
     */
    @PostMapping("/validate")
    public ResponseEntity<DatasetValidationResponse> validateDataset(
            @RequestParam("file") MultipartFile file,
            @RequestParam("requiredHeaders") String requiredHeadersStr,
            @RequestParam(value = "numericRanges", required = false, defaultValue = "") String numericRangesStr) {
        
        try {
            // Read file content
            String csvContent = new String(file.getBytes(), StandardCharsets.UTF_8);
            
            // Parse parameters
            Set<String> requiredHeaders = parseRequiredHeaders(requiredHeadersStr);
            Map<String, Map<String, Double>> numericRanges = parseNumericRanges(numericRangesStr);
            
            // Validate
            ValidationResult result = validator.validate(csvContent, requiredHeaders, numericRanges);
            
            // Create response
            DatasetValidationResponse response = new DatasetValidationResponse(
                result.isValid(),
                result.getErrors(),
                result.getWarnings(),
                file.getOriginalFilename()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            return ResponseEntity.badRequest()
                .body(new DatasetValidationResponse(false, 
                    Arrays.asList("Error reading file: " + e.getMessage()), 
                    Collections.emptyList(), 
                    file.getOriginalFilename()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new DatasetValidationResponse(false, 
                    Arrays.asList("Validation error: " + e.getMessage()), 
                    Collections.emptyList(), 
                    file.getOriginalFilename()));
        }
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "Dataset Validator");
        return ResponseEntity.ok(status);
    }
    
    private Set<String> parseRequiredHeaders(String requiredHeadersStr) {
        if (requiredHeadersStr == null || requiredHeadersStr.trim().isEmpty()) {
            return Collections.emptySet();
        }
        
        return new HashSet<>(Arrays.asList(requiredHeadersStr.split(",")))
            .stream()
            .map(String::trim)
            .collect(HashSet::new, HashSet::add, HashSet::addAll);
    }
    
    private Map<String, Map<String, Double>> parseNumericRanges(String rangesStr) {
        Map<String, Map<String, Double>> ranges = new HashMap<>();
        
        if (rangesStr == null || rangesStr.trim().isEmpty()) {
            return ranges;
        }
        
        // Format: "column1:min,max;column2:min,max"
        String[] rangePairs = rangesStr.split(";");
        for (String pair : rangePairs) {
            String[] parts = pair.split(":");
            if (parts.length == 2) {
                String column = parts[0].trim();
                String[] minMax = parts[1].split(",");
                if (minMax.length == 2) {
                    try {
                        double min = Double.parseDouble(minMax[0].trim());
                        double max = Double.parseDouble(minMax[1].trim());
                        ranges.put(column, Map.of("min", min, "max", max));
                    } catch (NumberFormatException ignored) {
                        // Skip invalid range definitions
                    }
                }
            }
        }
        
        return ranges;
    }
}
