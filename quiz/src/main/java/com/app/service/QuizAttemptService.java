package com.app.service;

import com.app.dto.*;

import com.app.entity.*;
import com.app.repository.QuestionRepository;
import com.app.mapper.QuizAttemptMapper;
import com.app.repository.QuizAttemptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizAttemptService {

    private final QuizAttemptRepository attemptRepository;
    private final QuestionRepository questionRepository;
    private final QuizService quizService;
    private final UserService userService;
    private final QuizAttemptMapper attemptMapper;

    public QuizAttemptService(
            QuizAttemptRepository attemptRepository,
            QuestionRepository questionRepository,
            QuizService quizService,
            UserService userService,
            QuizAttemptMapper attemptMapper) {
        this.attemptRepository = attemptRepository;
        this.questionRepository = questionRepository;
        this.quizService = quizService;
        this.userService = userService;
        this.attemptMapper = attemptMapper;
    }

    @Transactional
    public QuizAttemptStartDTO startAttempt(Long quizId, Long userId) {
        Quiz quiz = quizService.getQuizEntityById(quizId);
        if (!Boolean.TRUE.equals(quiz.getActive())) {
            throw new IllegalArgumentException("Quiz is inactive");
        }
        User user = userService.getUserEntityById(userId);

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setUser(user);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setStatus(AttemptStatus.IN_PROGRESS);

        QuizAttempt saved = attemptRepository.save(attempt);
        return attemptMapper.toStartDTO(saved);
    }

    @Transactional
    public QuizResultDTO submitAttempt(Long attemptId, QuizSubmissionDTO submission) {
        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Attempt not found with id: " + attemptId));

        if (attempt.getStatus() == AttemptStatus.SUBMITTED) {
            throw new IllegalArgumentException("This attempt has already been submitted");
        }

        Long quizId = attempt.getQuiz().getId();
        List<Question> quizQuestions = questionRepository.findByQuizId(quizId);
        Set<Long> validQuestionIds = quizQuestions.stream()
                .map(Question::getId)
                .collect(Collectors.toSet());

        Map<Long, String> submittedAnswers = submission.answers();

        for (Long submittedQId : submittedAnswers.keySet()) {
            if (!validQuestionIds.contains(submittedQId)) {
                throw new IllegalArgumentException("Question ID " + submittedQId + " does not belong to quiz " + quizId);
            }
        }

        int correct = 0;
        int wrong = 0;
        int unanswered = 0;

        for (Question q : quizQuestions) {
            String chosen = submittedAnswers.get(q.getId());
            if (chosen == null || chosen.isBlank()) {
                unanswered++;
            } else if (chosen.trim().equalsIgnoreCase(q.getCorrectAnswer())) {
                correct++;
            } else {
                wrong++;
            }
        }

        int total = quizQuestions.size();
        double percentage = total == 0 ? 0.0 : Math.round(((correct * 100.0) / total) * 100.0) / 100.0;

        attempt.setTotalQuestions(total);
        attempt.setCorrectAnswers(correct);
        attempt.setWrongAnswers(wrong);
        attempt.setUnanswered(unanswered);
        attempt.setPercentage(percentage);
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(LocalDateTime.now());

        QuizAttempt saved = attemptRepository.save(attempt);
        return attemptMapper.toResultDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<QuizAttemptResponseDTO> getUserHistory(Long userId) {
        userService.getUserEntityById(userId);
        return attemptRepository.findByUserIdOrderByStartedAtDesc(userId)
                .stream()
                .map(attemptMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuizAttemptResponseDTO> getLeaderboard(Long quizId) {
        quizService.getQuizEntityById(quizId);
        return attemptRepository.findByQuizIdOrderByPercentageDesc(quizId)
                .stream()
                .map(attemptMapper::toResponseDTO)
                .toList();
    }
}