package com.mockforge.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.mockforge.model.MockEndpoint;
import com.mockforge.service.MockEndpointService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {
    
    private final MockEndpointService mockEndpointService;
    
    @Override
    public void run(String... args) throws Exception {
        loadSampleData();
    }
    
    private void loadSampleData() {
        log.info("Loading sample mock endpoints...");
        
        // Sample 1: Simple GET endpoint
        MockEndpoint getUsersEndpoint = new MockEndpoint();
        getUsersEndpoint.setName("Get All Users");
        getUsersEndpoint.setMethod("GET");
        getUsersEndpoint.setPath("/api/users");
        getUsersEndpoint.setResponseBody("""
            [
                {"id": 1, "name": "John Doe", "email": "john@example.com"},
                {"id": 2, "name": "Jane Smith", "email": "jane@example.com"}
            ]
            """);
        getUsersEndpoint.setResponseStatus(200);
        getUsersEndpoint.setPriority(1);
        
        // Sample 2: POST endpoint with specific request body
        MockEndpoint createUserEndpoint = new MockEndpoint();
        createUserEndpoint.setName("Create User - John");
        createUserEndpoint.setMethod("POST");
        createUserEndpoint.setPath("/api/users");
        createUserEndpoint.setRequestBody("""
            {"name": "John Doe", "email": "john@example.com"}
            """);
        createUserEndpoint.setResponseBody("""
            {"id": 3, "name": "John Doe", "email": "john@example.com", "created": true}
            """);
        createUserEndpoint.setResponseStatus(201);
        createUserEndpoint.setResponseHeaders("""
            {"Location": "/api/users/3", "Content-Type": "application/json"}
            """);
        createUserEndpoint.setPriority(2);
        
        // Sample 3: Error response
        MockEndpoint errorEndpoint = new MockEndpoint();
        errorEndpoint.setName("User Not Found");
        errorEndpoint.setMethod("GET");
        errorEndpoint.setPath("/api/users/999");
        errorEndpoint.setResponseBody("""
            {"error": "User not found", "code": "USER_NOT_FOUND"}
            """);
        errorEndpoint.setResponseStatus(404);
        errorEndpoint.setPriority(1);
        
        // Sample 4: Delayed response
        MockEndpoint delayedEndpoint = new MockEndpoint();
        delayedEndpoint.setName("Slow API");
        delayedEndpoint.setMethod("GET");
        delayedEndpoint.setPath("/api/slow");
        delayedEndpoint.setResponseBody("""
            {"message": "This response was delayed", "delay": "2 seconds"}
            """);
        delayedEndpoint.setDelayMs(2000L);
        delayedEndpoint.setPriority(1);
        
        // Save all sample endpoints
        mockEndpointService.saveMockEndpoint(getUsersEndpoint);
        mockEndpointService.saveMockEndpoint(createUserEndpoint);
        mockEndpointService.saveMockEndpoint(errorEndpoint);
        mockEndpointService.saveMockEndpoint(delayedEndpoint);
        
        log.info("Sample mock endpoints loaded successfully!");
    }
}