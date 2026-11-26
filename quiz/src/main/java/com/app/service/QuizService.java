package com.app.service;

import com.app.dto.*;

import com.app.entity.Question;
import com.app.entity.Quiz;
import com.app.mapper.QuestionMapper;
import com.app.mapper.QuizMapper;
import com.app.repository.QuestionRepository;
import com.app.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class QuizService {

	private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;

    public QuizService(
            QuizRepository quizRepository,
            QuestionRepository questionRepository,
            QuizMapper quizMapper,
            QuestionMapper questionMapper) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.quizMapper = quizMapper;
        this.questionMapper = questionMapper;
    }

    @Transactional
    public QuizResponseDTO createQuiz(QuizCreateDTO dto) {
        Quiz saved = quizRepository.save(quizMapper.toEntity(dto));
        return quizMapper.toResponseDTO(saved, 0);
    }

    @Transactional
    public QuizResponseDTO updateQuiz(Long quizId, QuizUpdateDTO dto) {
        Quiz quiz = getQuizEntityById(quizId);
        quizMapper.updateEntity(quiz, dto);
        Quiz saved = quizRepository.save(quiz);
        return quizMapper.toResponseDTO(saved, questionRepository.countByQuizId(quizId));
    }

    @Transactional(readOnly = true)
    public List<QuizResponseDTO> getAllQuizzes(boolean onlyActive) {
        List<Quiz> quizzes = onlyActive ? quizRepository.findByActiveTrue() : quizRepository.findAll();
        return quizzes.stream()
                .map(q -> quizMapper.toResponseDTO(q, questionRepository.countByQuizId(q.getId())))
                .toList();
    }

    @Transactional
    public QuestionAdminResponseDTO addQuestion(Long quizId, QuestionCreateDTO dto) {
        Quiz quiz = getQuizEntityById(quizId);
        Question saved = questionRepository.save(questionMapper.toEntity(dto, quiz));
        return questionMapper.toAdminDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<QuestionAdminResponseDTO> getQuestionsForAdmin(Long quizId) {
        getQuizEntityById(quizId);
        return questionRepository.findByQuizId(quizId).stream()
                .map(questionMapper::toAdminDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuestionStudentDTO> getQuestionsForStudent(Long quizId) {
        Quiz quiz = getQuizEntityById(quizId);
        if (!Boolean.TRUE.equals(quiz.getActive())) {
            throw new IllegalArgumentException("This quiz is not currently active");
        }
        return questionRepository.findByQuizId(quizId).stream()
                .map(questionMapper::toStudentDTO)
                .toList();
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new NoSuchElementException("Question not found with id: " + questionId);
        }
        questionRepository.deleteById(questionId);
    }

    public Quiz getQuizEntityById(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found with id: " + quizId));
    }
}