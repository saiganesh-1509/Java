package com.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.app.entity.Question;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuizId(Long quizId);
    long countByQuizId(Long quizId);
}
