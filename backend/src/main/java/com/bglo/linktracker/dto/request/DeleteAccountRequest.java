package com.bglo.linktracker.dto.request;

import jakarta.validation.constraints.NotBlank;

// The JSON body we expect: { "password": "..." }
public record DeleteAccountRequest(
    @NotBlank(message = "Password is required")
    String password
) {
    
    
}
