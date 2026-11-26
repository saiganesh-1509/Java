package com.app.mapper;

import com.app.dto.QuestionAdminResponseDTO;
import com.app.dto.QuestionCreateDTO;
import com.app.dto.QuestionStudentDTO;
import com.app.entity.Question;
import com.app.entity.Quiz;
import org.springframework.stereotype.Component;

@Component
public class QuestionMapper {

    public Question toEntity(QuestionCreateDTO dto, Quiz quiz) {
        Question q = new Question();
        q.setQuiz(quiz);
        q.setQuestionText(dto.questionText().trim());
        q.setOptionA(dto.optionA().trim());
        q.setOptionB(dto.optionB().trim());
        q.setOptionC(dto.optionC().trim());
        q.setOptionD(dto.optionD().trim());
        q.setCorrectAnswer(dto.correctAnswer().toUpperCase());
        return q;
    }

    public QuestionAdminResponseDTO toAdminDTO(Question q) {
        return new QuestionAdminResponseDTO(
                q.getId(),
                q.getQuestionText(),
                q.getOptionA(),
                q.getOptionB(),
                q.getOptionC(),
                q.getOptionD(),
                q.getCorrectAnswer()
        );
    }

    public QuestionStudentDTO toStudentDTO(Question q) {
        return new QuestionStudentDTO(
                q.getId(),
                q.getQuestionText(),
                q.getOptionA(),
                q.getOptionB(),
                q.getOptionC(),
                q.getOptionD()
        );
    }
}