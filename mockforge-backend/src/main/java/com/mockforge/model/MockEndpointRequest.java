package com.mockforge.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MockEndpointRequest {
    
    private String name;
    private String method;
    private String path;
    private String requestBody;
    private String requestHeaders;
    private String responseBody;
    private Integer responseStatus = 200;
    private String responseHeaders;
    private Boolean isActive = true;
    private Integer priority = 0;
    private Long delayMs = 0L;
}