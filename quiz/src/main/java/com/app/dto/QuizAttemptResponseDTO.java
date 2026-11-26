package com.app.dto;

import com.app.entity.AttemptStatus;
import java.time.LocalDateTime;

public record QuizAttemptResponseDTO(
		Long attemptId,
	    Long userId,
	    String userName,
	    Long quizId,
	    String quizTitle,
	    int totalQuestions,
	    int correctAnswers,
	    int wrongAnswers,
	    int unanswered,
	    double percentage,
	    AttemptStatus status,
	    LocalDateTime startedAt,
	    LocalDateTime submittedAt) {

}
