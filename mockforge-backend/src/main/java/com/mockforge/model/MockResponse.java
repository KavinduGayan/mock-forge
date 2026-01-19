package com.mockforge.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MockResponse {
    private String body;
    private int status;
    private String headers;
    private long delayMs;
}