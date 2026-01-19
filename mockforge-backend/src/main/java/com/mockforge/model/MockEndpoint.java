package com.mockforge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mock_endpoints")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MockEndpoint {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String method; // GET, POST, PUT, DELETE, etc.
    
    @Column(nullable = false)
    private String path; // /api/users, /api/orders/{id}, etc.
    
    @Column(columnDefinition = "TEXT")
    private String requestBodyHash; // SHA-256 hash for efficient querying
    
    @Column(columnDefinition = "CLOB")
    private String requestBody; // Full request body (can be large)
    
    @Column(columnDefinition = "TEXT")
    private String requestHeaders; // JSON string of expected headers
    
    @Column(columnDefinition = "CLOB")
    private String responseBody; // Mock response body (optional)
    
    @Column(nullable = false)
    private Integer responseStatus = 200; // HTTP status code
    
    @Column(columnDefinition = "TEXT")
    private String responseHeaders; // JSON string of response headers
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @Column(nullable = false)
    private Integer priority = 0; // Higher priority endpoints matched first
    
    private Long delayMs = 0L; // Optional response delay for testing
    
    @Column(updatable = false)
    private Long createdAt = System.currentTimeMillis();
    
    private Long updatedAt = System.currentTimeMillis();
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = System.currentTimeMillis();
    }
}