package com.bglo.linktracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// The JSON body we expect: { "username": "...", "password": "..." }
public record RegisterRequest(
    
    @NotNull(message = "Username is required")
    @Pattern(regexp = "[A-Za-z0-9_-]{3,30}", message = "Username must be 3 to 30 letters, numbers, _ or -")
    String username,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
    String password
) {
}
