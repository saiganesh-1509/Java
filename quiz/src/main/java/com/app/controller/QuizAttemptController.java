package com.app.controller;

import com.app.dto.*;
import com.app.service.QuizAttemptService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attempts")
@CrossOrigin(origins = {"http://localhost:4200","http://localhost:5173","http://localhost:3000"})
public class QuizAttemptController {

    private final QuizAttemptService attemptService;

    public QuizAttemptController(QuizAttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizAttemptStartDTO startAttempt(
            @RequestParam Long quizId,
            @RequestParam Long userId) {
        return attemptService.startAttempt(quizId, userId);
    }

    @PostMapping("/{attemptId}/submit")
    public QuizResultDTO submitAttempt(
            @PathVariable Long attemptId,
            @Valid @RequestBody QuizSubmissionDTO submission) {
        return attemptService.submitAttempt(attemptId, submission);
    }

    @GetMapping("/user/{userId}")
    public List<QuizAttemptResponseDTO> getUserHistory(@PathVariable Long userId) {
        return attemptService.getUserHistory(userId);
    }

    @GetMapping("/quiz/{quizId}/leaderboard")
    public List<QuizAttemptResponseDTO> getLeaderboard(@PathVariable Long quizId) {
        return attemptService.getLeaderboard(quizId);
    }
}
