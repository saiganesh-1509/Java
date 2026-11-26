package com.app.dto;

import jakarta.validation.constraints.*;

public record QuestionCreateDTO(
		
		@NotBlank(message = "Question text is required")
	    @Size(max = 2000)
	    String questionText,

	    @NotBlank(message = "Option A is required")
	    String optionA,

	    @NotBlank(message = "Option B is required")
	    String optionB,

	    @NotBlank(message = "Option C is required")
	    String optionC,

	    @NotBlank(message = "Option D is required")
	    String optionD,

	    @NotBlank(message = "Correct answer is required")
	    @Pattern(regexp = "[ABCD]", message = "Correct answer must be A, B, C, or D")
	    String correctAnswer) {

}
