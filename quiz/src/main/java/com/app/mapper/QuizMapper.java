package com.app.mapper;

import com.app.dto.QuizCreateDTO;
import com.app.dto.QuizResponseDTO;
import com.app.dto.QuizUpdateDTO;
import com.app.entity.Quiz;
import org.springframework.stereotype.Component;

@Component
public class QuizMapper {

    public Quiz toEntity(QuizCreateDTO dto) {
        Quiz quiz = new Quiz();
        quiz.setTitle(dto.title().trim());
        quiz.setDescription(dto.description());
        quiz.setDurationMinutes(dto.durationMinutes());
        quiz.setActive(true);
        return quiz;
    }

    public void updateEntity(Quiz quiz, QuizUpdateDTO dto) {
        quiz.setTitle(dto.title().trim());
        quiz.setDescription(dto.description());
        quiz.setDurationMinutes(dto.durationMinutes());
        quiz.setActive(dto.active());
    }

    public QuizResponseDTO toResponseDTO(Quiz quiz, long totalQuestions) {
        return new QuizResponseDTO(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getDurationMinutes(),
                quiz.getActive(),
                totalQuestions
        );
    }
}
