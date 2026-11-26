package com.app.dto;

import com.app.entity.UserRole;

public record UserResponseDTO(
		Long id,
	    String name,
	    String email,
	    UserRole role)
{}
