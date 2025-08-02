package com.example.datasetvalidator;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for REST API endpoints.
 * Tests the full request-response cycle.
 */
@SpringBootTest
@AutoConfigureWebMvc
public class DatasetControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    @DisplayName("POST /api/datasets/validate should return success for valid CSV")
    void testValidateDatasetEndpoint_ValidCsv() throws Exception {
        // GIVEN: Valid CSV file
        String csvContent = "id,label,value\n1,cat,10\n2,dog,15";
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.csv", 
            "text/csv", 
            csvContent.getBytes()
        );
        
        // WHEN & THEN: POST request should return success
        mockMvc.perform(multipart("/api/datasets/validate")
                .file(file)
                .param("requiredHeaders", "id,label,value")
                .param("numericRanges", "value:0,20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.filename").value("test.csv"))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.warnings").isEmpty());
    }
    
    @Test
    @DisplayName("POST /api/datasets/validate should return errors for invalid CSV")
    void testValidateDatasetEndpoint_InvalidCsv() throws Exception {
        // GIVEN: Invalid CSV file (missing required headers)
        String csvContent = "id,name,score\n1,John,85\n2,Jane,92";
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "invalid.csv", 
            "text/csv", 
            csvContent.getBytes()
        );
        
        // WHEN & THEN: POST request should return validation errors
        mockMvc.perform(multipart("/api/datasets/validate")
                .file(file)
                .param("requiredHeaders", "id,label,value")
                .param("numericRanges", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.filename").value("invalid.csv"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors[0]").value(containsString("Missing required headers")));
    }
    
    @Test
    @DisplayName("POST /api/datasets/validate should handle numeric range violations")
    void testValidateDatasetEndpoint_NumericRangeViolation() throws Exception {
        // GIVEN: CSV with out-of-range values
        String csvContent = "id,label,value\n1,cat,25\n2,dog,15";
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "out-of-range.csv", 
            "text/csv", 
            csvContent.getBytes()
        );
        
        // WHEN & THEN: POST request should return range violation errors
        mockMvc.perform(multipart("/api/datasets/validate")
                .file(file)
                .param("requiredHeaders", "id,label,value")
                .param("numericRanges", "value:0,20"))
                .andExpected(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors[0]").value(containsString("above maximum")));
    }
    
    @Test
    @DisplayName("GET /api/datasets/health should return service status")
    void testHealthEndpoint() throws Exception {
        // WHEN & THEN: GET health should return UP status
        mockMvc.perform(get("/api/datasets/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Dataset Validator"));
    }
    
    @Test
    @DisplayName("Should handle file upload errors gracefully")
    void testFileUploadError() throws Exception {
        // GIVEN: Empty file
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "empty.csv", 
            "text/csv", 
            "".getBytes()
        );
        
        // WHEN & THEN: Should handle empty file gracefully
        mockMvc.perform(multipart("/api/datasets/validate")
                .file(file)
                .param("requiredHeaders", "id,label,value")
                .param("numericRanges", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.errors[0]").value(containsString("parsing error")));
    }
}
