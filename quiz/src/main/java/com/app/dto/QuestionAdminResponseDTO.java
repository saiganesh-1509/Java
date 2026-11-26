package com.app.dto;

public record QuestionAdminResponseDTO(
		Long id,
	    String questionText,
	    String optionA,
	    String optionB,
	    String optionC,
	    String optionD,
	    String correctAnswer) {

}
