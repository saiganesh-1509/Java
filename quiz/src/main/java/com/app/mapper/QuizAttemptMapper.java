package com.app.mapper;

import com.app.dto.QuizAttemptResponseDTO;
import com.app.dto.QuizAttemptStartDTO;
import com.app.dto.QuizResultDTO;
import com.app.entity.QuizAttempt;
import org.springframework.stereotype.Component;

@Component
public class QuizAttemptMapper {

    public QuizAttemptStartDTO toStartDTO(QuizAttempt attempt) {
        return new QuizAttemptStartDTO(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getStartedAt(),
                attempt.getQuiz().getDurationMinutes()
        );
    }

    public QuizResultDTO toResultDTO(QuizAttempt attempt) {
        return new QuizResultDTO(
                attempt.getTotalQuestions(),
                attempt.getCorrectAnswers(),
                attempt.getWrongAnswers(),
                attempt.getUnanswered(),
                attempt.getPercentage()
        );
    }

    public QuizAttemptResponseDTO toResponseDTO(QuizAttempt attempt) {
        return new QuizAttemptResponseDTO(
                attempt.getId(),
                attempt.getUser().getId(),
                attempt.getUser().getName(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getTotalQuestions(),
                attempt.getCorrectAnswers(),
                attempt.getWrongAnswers(),
                attempt.getUnanswered(),
                attempt.getPercentage(),
                attempt.getStatus(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt()
        );
    }
}