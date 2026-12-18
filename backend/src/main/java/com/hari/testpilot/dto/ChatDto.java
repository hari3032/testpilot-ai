package com.hari.testpilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatDto(@NotBlank(message = "Message is required") @Size(max = 1000) String message) {
    public record ChatResponse(String reply, String mode) {}
}
