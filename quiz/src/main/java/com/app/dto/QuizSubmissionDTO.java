package com.app.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public record QuizSubmissionDTO(
		@NotNull(message = "Answers cannot be null")
	    Map<
	        @NotNull @Positive Long,
	        @Pattern(regexp = "[ABCD]", message = "Answer must be A, B, C, or D") String
	    > answers) {

}
