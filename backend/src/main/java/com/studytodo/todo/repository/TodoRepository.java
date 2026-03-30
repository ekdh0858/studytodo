package com.studytodo.todo.repository;

import com.studytodo.todo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TodoRepository extends JpaRepository<Todo, UUID> {

    List<Todo> findAllByUserIdAndDueDate(UUID userId, LocalDate dueDate);
}
