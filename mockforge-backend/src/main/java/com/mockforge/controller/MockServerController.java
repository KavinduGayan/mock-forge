package com.mockforge.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.model.MockEndpoint;
import com.mockforge.service.MockEndpointService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/mock")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MockServerController {
    
    private final MockEndpointService mockEndpointService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Handle all HTTP methods for mock endpoints
     * This is the main entry point for mock requests
     */
    @RequestMapping(value = "/**", method = {RequestMethod.GET, RequestMethod.POST, 
                                           RequestMethod.PUT, RequestMethod.DELETE, 
                                           RequestMethod.PATCH, RequestMethod.OPTIONS})
    public ResponseEntity<String> handleMockRequest(HttpServletRequest request, 
                                                   @RequestBody(required = false) String requestBody) {
        
        String method = request.getMethod();
        String path = extractPath(request);
        
        log.info("Mock request received: {} {} with body length: {}", 
                method, path, requestBody != null ? requestBody.length() : 0);
        
        // Find matching mock endpoint
        Optional<MockEndpoint> mockEndpoint = mockEndpointService.findMatchingEndpoint(method, path, requestBody);
        
        if (mockEndpoint.isEmpty()) {
            log.warn("No mock endpoint found for: {} {}", method, path);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse("No mock endpoint configured for " + method + " " + path));
        }
        
        MockEndpoint endpoint = mockEndpoint.get();
        log.info("Found mock endpoint: {} (ID: {})", endpoint.getName(), endpoint.getId());
        
        // Apply delay if configured
        if (endpoint.getDelayMs() > 0) {
            try {
                Thread.sleep(endpoint.getDelayMs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Mock delay interrupted", e);
            }
        }
        
        // Parse and set response headers
        ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(endpoint.getResponseStatus());
        if (endpoint.getResponseHeaders() != null) {
            try {
                Map<String, String> headers = parseHeaders(endpoint.getResponseHeaders());
                headers.forEach(responseBuilder::header);
            } catch (Exception e) {
                log.warn("Failed to parse response headers: {}", endpoint.getResponseHeaders(), e);
            }
        }
        
        // Set default content type if not specified
        responseBuilder.header("Content-Type", "application/json");
        
        return responseBuilder.body(endpoint.getResponseBody());
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "MockForge");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get mock statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEndpoints", mockEndpointService.getAllActiveEndpoints().size());
        stats.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Extract the path from the request, removing the /mock prefix
     */
    private String extractPath(HttpServletRequest request) {
        String fullPath = request.getRequestURI();
        String contextPath = request.getContextPath();
        
        // Remove context path if present
        if (contextPath != null && !contextPath.isEmpty()) {
            fullPath = fullPath.substring(contextPath.length());
        }
        
        // Remove /mock prefix
        if (fullPath.startsWith("/mock")) {
            fullPath = fullPath.substring(5); // Remove "/mock"
        }
        
        // Ensure path starts with /
        if (!fullPath.startsWith("/")) {
            fullPath = "/" + fullPath;
        }
        
        return fullPath;
    }
    
    /**
     * Parse headers from JSON string
     */
    private Map<String, String> parseHeaders(String headersJson) throws IOException {
        if (headersJson == null || headersJson.trim().isEmpty()) {
            return new HashMap<>();
        }
        
        try {
            return objectMapper.readValue(headersJson, 
                    objectMapper.getTypeFactory().constructMapType(Map.class, String.class, String.class));
        } catch (IOException e) {
            log.warn("Failed to parse headers as JSON, treating as single header: {}", headersJson);
            // Fallback: treat as single key:value pair
            Map<String, String> headers = new HashMap<>();
            if (headersJson.contains(":")) {
                String[] parts = headersJson.split(":", 2);
                headers.put(parts[0].trim(), parts[1].trim());
            }
            return headers;
        }
    }
    
    /**
     * Create error response in JSON format
     */
    private String createErrorResponse(String message) {
        try {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", message);
            error.put("timestamp", System.currentTimeMillis());
            return objectMapper.writeValueAsString(error);
        } catch (IOException e) {
            return "{\"error\": true, \"message\": \"" + message + "\"}";
        }
    }
}