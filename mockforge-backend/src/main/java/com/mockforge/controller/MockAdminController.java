package com.mockforge.controller;

import com.mockforge.model.MockEndpoint;
import com.mockforge.model.MockEndpointRequest;
import com.mockforge.service.MockEndpointService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // For development - configure properly in production
public class MockAdminController {
    
    private final MockEndpointService mockEndpointService;
    
    /**
     * Create a new mock endpoint
     */
    @PostMapping("/endpoints")
    public ResponseEntity<MockEndpoint> createEndpoint(@RequestBody MockEndpointRequest request) {
        log.info("Creating mock endpoint: {} {}", request.getMethod(), request.getPath());
        
        MockEndpoint endpoint = new MockEndpoint();
        endpoint.setName(request.getName());
        endpoint.setMethod(request.getMethod().toUpperCase());
        endpoint.setPath(request.getPath());
        endpoint.setRequestBody(request.getRequestBody());
        endpoint.setRequestHeaders(request.getRequestHeaders());
        endpoint.setResponseBody(request.getResponseBody());
        endpoint.setResponseStatus(request.getResponseStatus());
        endpoint.setResponseHeaders(request.getResponseHeaders());
        endpoint.setIsActive(request.getIsActive());
        endpoint.setPriority(request.getPriority());
        endpoint.setDelayMs(request.getDelayMs());
        
        MockEndpoint savedEndpoint = mockEndpointService.saveMockEndpoint(endpoint);
        return ResponseEntity.ok(savedEndpoint);
    }
    
    /**
     * Get all mock endpoints
     */
    @GetMapping("/endpoints")
    public ResponseEntity<List<MockEndpoint>> getAllEndpoints() {
        List<MockEndpoint> endpoints = mockEndpointService.getAllActiveEndpoints();
        return ResponseEntity.ok(endpoints);
    }
    
    /**
     * Get specific mock endpoint
     */
    @GetMapping("/endpoints/{id}")
    public ResponseEntity<MockEndpoint> getEndpoint(@PathVariable Long id) {
        Optional<MockEndpoint> endpoint = mockEndpointService.getEndpointById(id);
        return endpoint.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Update existing mock endpoint
     */
    @PutMapping("/endpoints/{id}")
    public ResponseEntity<MockEndpoint> updateEndpoint(@PathVariable Long id, 
                                                      @RequestBody MockEndpointRequest request) {
        Optional<MockEndpoint> existingEndpoint = mockEndpointService.getEndpointById(id);
        if (existingEndpoint.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        MockEndpoint endpoint = existingEndpoint.get();
        endpoint.setName(request.getName());
        endpoint.setMethod(request.getMethod().toUpperCase());
        endpoint.setPath(request.getPath());
        endpoint.setRequestBody(request.getRequestBody());
        endpoint.setRequestHeaders(request.getRequestHeaders());
        endpoint.setResponseBody(request.getResponseBody());
        endpoint.setResponseStatus(request.getResponseStatus());
        endpoint.setResponseHeaders(request.getResponseHeaders());
        endpoint.setIsActive(request.getIsActive());
        endpoint.setPriority(request.getPriority());
        endpoint.setDelayMs(request.getDelayMs());
        
        MockEndpoint savedEndpoint = mockEndpointService.saveMockEndpoint(endpoint);
        return ResponseEntity.ok(savedEndpoint);
    }
    
    /**
     * Delete mock endpoint
     */
    @DeleteMapping("/endpoints/{id}")
    public ResponseEntity<Void> deleteEndpoint(@PathVariable Long id) {
        boolean deleted = mockEndpointService.deleteEndpoint(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}