package com.app.dto;

import jakarta.validation.constraints.*;

public record QuizCreateDTO(
		@NotBlank(message = "Quiz title is required")
	    @Size(max = 150)
	    String title,

	    @Size(max = 1000)
	    String description,

	    @NotNull(message = "Duration is required")
	    @Min(value = 1, message = "Duration must be at least 1 minute")
	    Integer durationMinutes) {

}
