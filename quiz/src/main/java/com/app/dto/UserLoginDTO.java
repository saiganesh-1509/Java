package com.app.dto;

import jakarta.validation.constraints.*;

public record UserLoginDTO(
		@NotBlank(message = "Email is required")
	    @Email(message = "Enter a valid email")
	    String email,

	    @NotBlank(message = "Password is required")
	    String password
	) {}