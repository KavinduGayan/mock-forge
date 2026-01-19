package com.mockforge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mockforge.model.MockEndpoint;

@Repository
public interface MockEndpointRepository extends JpaRepository<MockEndpoint, Long> {
    
    // Find by method and path (for GET requests and simple endpoints)
    List<MockEndpoint> findByMethodAndPathAndIsActiveTrueOrderByPriorityDesc(String method, String path);
    
    // Find by method, path and request body hash (for POST/PUT with body)
    Optional<MockEndpoint> findByMethodAndPathAndRequestBodyHashAndIsActiveTrue(
            String method, String path, String requestBodyHash);
    
    // Find by method and path pattern (supports wildcards)
    @Query("SELECT m FROM MockEndpoint m WHERE m.method = :method " +
           "AND m.path LIKE :pathPattern AND m.isActive = true " +
           "ORDER BY m.priority DESC, m.id DESC")
    List<MockEndpoint> findByMethodAndPathPatternAndIsActiveTrue(
            @Param("method") String method, @Param("pathPattern") String pathPattern);
    
    // Find all active endpoints for admin purposes
    List<MockEndpoint> findByIsActiveTrueOrderByCreatedAtDesc();
    
    // Find by name for management
    Optional<MockEndpoint> findByNameAndIsActiveTrue(String name);
    
    // Complex query for fuzzy matching when exact hash doesn't match
    @Query("SELECT m FROM MockEndpoint m WHERE m.method = :method " +
           "AND m.path = :path AND m.isActive = true " +
           "AND (m.requestBodyHash IS NULL OR m.requestBody IS NULL) " +
           "ORDER BY m.priority DESC")
    List<MockEndpoint> findByMethodAndPathForFallback(
            @Param("method") String method, @Param("path") String path);
}