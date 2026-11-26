package com.app.dto;

import jakarta.validation.constraints.*;

public record QuizUpdateDTO(
		@NotBlank(message = "Quiz title is required")
	    @Size(max = 150)
	    String title,

	    @Size(max = 1000)
	    String description,

	    @NotNull
	    @Min(1)
	    Integer durationMinutes,

	    @NotNull
	    Boolean active) {

}
