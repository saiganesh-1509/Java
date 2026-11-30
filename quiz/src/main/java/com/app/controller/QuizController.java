package com.app.controller;

import com.app.dto.*;

import com.app.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@CrossOrigin(origins = {"http://localhost:4200","http://localhost:5173","http://localhost:3000"})
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResponseDTO createQuiz(@Valid @RequestBody QuizCreateDTO dto) {
        return quizService.createQuiz(dto);
    }

    @PutMapping("/{quizId}")
    public QuizResponseDTO updateQuiz(@PathVariable Long quizId, @Valid @RequestBody QuizUpdateDTO dto) {
        return quizService.updateQuiz(quizId, dto);
    }

    @GetMapping
    public List<QuizResponseDTO> getAllQuizzes(
            @RequestParam(defaultValue = "false") boolean onlyActive) {
        return quizService.getAllQuizzes(onlyActive);
    }

    @PostMapping("/{quizId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionAdminResponseDTO addQuestion(
            @PathVariable Long quizId,
            @Valid @RequestBody QuestionCreateDTO dto) {
        return quizService.addQuestion(quizId, dto);
    }

    @GetMapping("/{quizId}/questions/admin")
    public List<QuestionAdminResponseDTO> getQuestionsAdmin(@PathVariable Long quizId) {
        return quizService.getQuestionsForAdmin(quizId);
    }

    @GetMapping("/{quizId}/questions")
    public List<QuestionStudentDTO> getQuestionsStudent(@PathVariable Long quizId) {
        return quizService.getQuestionsForStudent(quizId);
    }

    @DeleteMapping("/questions/{questionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long questionId) {
        quizService.deleteQuestion(questionId);
    }
}