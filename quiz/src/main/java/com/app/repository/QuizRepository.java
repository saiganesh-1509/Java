package com.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.app.entity.Quiz;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> 
{
	List<Quiz> findByActiveTrue();
}
