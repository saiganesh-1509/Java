package com.app.dto;

import jakarta.validation.constraints.*;

public record UserRegisterDTO(
	    @NotBlank(message = "Name is required")
	    @Size(max = 100, message = "Name cannot exceed 100 characters")
	    String name,

	    @NotBlank(message = "Email is required")
	    @Email(message = "Enter a valid email")
	    String email,

	    @NotBlank(message = "Password is required")
	    @Size(min = 8, message = "Password must be at least 8 characters")
	    String password
	) {}