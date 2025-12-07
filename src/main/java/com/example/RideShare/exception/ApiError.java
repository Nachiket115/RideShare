package com.example.RideShare.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ApiError {

    private String error;
    private String message;
    private Instant timestamp;
}
