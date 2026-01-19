package com.mockforge.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mockforge.model.MockEndpoint;
import com.mockforge.repository.MockEndpointRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class MockEndpointService {
    
    private final MockEndpointRepository mockEndpointRepository;
    
    /**
     * Create or update a mock endpoint
     */
    @Transactional
    public MockEndpoint saveMockEndpoint(MockEndpoint endpoint) {
        // Generate hash for request body if present
        if (endpoint.getRequestBody() != null && !endpoint.getRequestBody().trim().isEmpty()) {
            endpoint.setRequestBodyHash(generateHash(endpoint.getRequestBody()));
        }
        
        log.info("Saving mock endpoint: {} {} {}", 
                endpoint.getMethod(), endpoint.getPath(), endpoint.getName());
        
        return mockEndpointRepository.save(endpoint);
    }
    
    /**
     * Find matching mock endpoint for incoming request
     * Uses a multi-tier matching strategy:
     * 1. Exact match (method + path + request body hash)
     * 2. Method + path match (for endpoints without specific body requirements)
     * 3. Pattern matching (for dynamic paths)
     */
    public Optional<MockEndpoint> findMatchingEndpoint(String method, String path, String requestBody) {
        log.debug("Looking for mock endpoint: {} {}", method, path);
        
        // Tier 1: Exact match with request body hash (most specific)
        if (requestBody != null && !requestBody.trim().isEmpty()) {
            String requestBodyHash = generateHash(requestBody);
            Optional<MockEndpoint> exactMatch = mockEndpointRepository
                    .findByMethodAndPathAndRequestBodyHashAndIsActiveTrue(method, path, requestBodyHash);
            if (exactMatch.isPresent()) {
                log.debug("Found exact match with body hash for: {} {}", method, path);
                return exactMatch;
            }
        }
        
        // Tier 2: Method and path match (ignoring request body)
        List<MockEndpoint> pathMatches = mockEndpointRepository
                .findByMethodAndPathAndIsActiveTrueOrderByPriorityDesc(method, path);
        if (!pathMatches.isEmpty()) {
            log.debug("Found path match for: {} {}", method, path);
            return Optional.of(pathMatches.get(0)); // Return highest priority
        }
        
        // Tier 3: Fallback to endpoints without specific body requirements
        List<MockEndpoint> fallbackMatches = mockEndpointRepository
                .findByMethodAndPathForFallback(method, path);
        if (!fallbackMatches.isEmpty()) {
            log.debug("Found fallback match for: {} {}", method, path);
            return Optional.of(fallbackMatches.get(0));
        }
        
        // Tier 4: Pattern matching for dynamic paths (e.g., /api/users/{id})
        // Convert path to pattern and search
        String pathPattern = convertToPattern(path);
        if (!pathPattern.equals(path)) {
            List<MockEndpoint> patternMatches = mockEndpointRepository
                    .findByMethodAndPathPatternAndIsActiveTrue(method, pathPattern);
            if (!patternMatches.isEmpty()) {
                log.debug("Found pattern match for: {} {} with pattern: {}", method, path, pathPattern);
                return Optional.of(patternMatches.get(0));
            }
        }
        
        log.debug("No mock endpoint found for: {} {}", method, path);
        return Optional.empty();
    }
    
    /**
     * Get all active endpoints
     */
    public List<MockEndpoint> getAllActiveEndpoints() {
        return mockEndpointRepository.findByIsActiveTrueOrderByCreatedAtDesc();
    }
    
    /**
     * Get endpoint by ID
     */
    public Optional<MockEndpoint> getEndpointById(Long id) {
        return mockEndpointRepository.findById(id);
    }
    
    /**
     * Delete endpoint (soft delete by setting isActive = false)
     */
    @Transactional
    public boolean deleteEndpoint(Long id) {
        Optional<MockEndpoint> endpoint = mockEndpointRepository.findById(id);
        if (endpoint.isPresent()) {
            MockEndpoint ep = endpoint.get();
            ep.setIsActive(false);
            mockEndpointRepository.save(ep);
            log.info("Soft deleted endpoint: {}", id);
            return true;
        }
        return false;
    }
    
    /**
     * Generate SHA-256 hash for request body
     */
    private String generateHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("Error generating hash", e);
            return String.valueOf(input.hashCode()); // Fallback to simple hash
        }
    }
    
    /**
     * Convert path with IDs to pattern for matching
     * e.g., /api/users/123 -> /api/users/%
     */
    private String convertToPattern(String path) {
        // Simple pattern matching - replace numbers and UUIDs with wildcards
        return path.replaceAll("/\\d+", "/%")
                  .replaceAll("/[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}", "/%");
    }
}