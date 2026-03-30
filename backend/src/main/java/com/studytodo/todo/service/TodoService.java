package com.studytodo.todo.service;

import com.studytodo.category.entity.Category;
import com.studytodo.category.repository.CategoryRepository;
import com.studytodo.common.exception.BusinessException;
import com.studytodo.common.exception.ErrorCode;
import com.studytodo.todo.dto.*;
import com.studytodo.todo.entity.Todo;
import com.studytodo.todo.repository.TodoRepository;
import com.studytodo.user.entity.User;
import com.studytodo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<TodoResponse> getTodosByDate(String userId, LocalDate date) {
        UUID userUUID = UUID.fromString(userId);
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return todoRepository.findAllByUserIdAndDueDate(userUUID, targetDate).stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public TodoResponse createTodo(String userId, TodoCreateRequest request) {
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
            if (!category.getUser().getId().equals(UUID.fromString(userId))) {
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
        }

        Todo todo = Todo.builder()
                .user(user)
                .category(category)
                .title(request.getTitle())
                .dueDate(request.getDueDate())
                .build();

        Todo saved = todoRepository.save(todo);
        return TodoResponse.from(saved);
    }

    @Transactional
    public TodoResponse updateTodo(String userId, UUID todoId, TodoUpdateRequest request) {
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));

        if (!todo.getUser().getId().equals(UUID.fromString(userId))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        if (request.getTitle() != null) {
            todo.setTitle(request.getTitle());
        }

        if (request.getDueDate() != null) {
            todo.setDueDate(request.getDueDate());
        }

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
            if (!category.getUser().getId().equals(UUID.fromString(userId))) {
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            todo.setCategory(category);
        }

        return TodoResponse.from(todo);
    }

    @Transactional
    public void deleteTodo(String userId, UUID todoId) {
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));

        if (!todo.getUser().getId().equals(UUID.fromString(userId))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        todoRepository.delete(todo);
    }

    @Transactional
    public TodoResponse completeTodo(String userId, UUID todoId, TodoCompleteRequest request) {
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));

        if (!todo.getUser().getId().equals(UUID.fromString(userId))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        todo.setCompleted(request.isCompleted());
        todo.setCompletedAt(request.isCompleted() ? LocalDateTime.now() : null);

        return TodoResponse.from(todo);
    }

    @Transactional(readOnly = true)
    public ProgressResponse getProgress(String userId, LocalDate date) {
        UUID userUUID = UUID.fromString(userId);
        LocalDate targetDate = date != null ? date : LocalDate.now();

        List<Todo> todos = todoRepository.findAllByUserIdAndDueDate(userUUID, targetDate);

        int total = todos.size();
        int completed = (int) todos.stream().filter(Todo::isCompleted).count();
        double percent = total == 0 ? 0.0 : Math.round((completed * 100.0 / total) * 10.0) / 10.0;

        Map<UUID, List<Todo>> byCategory = todos.stream()
                .filter(t -> t.getCategory() != null)
                .collect(Collectors.groupingBy(t -> t.getCategory().getId()));

        List<ProgressResponse.CategoryProgress> categoryProgressList = byCategory.entrySet().stream()
                .map(entry -> {
                    List<Todo> categoryTodos = entry.getValue();
                    int catTotal = categoryTodos.size();
                    int catCompleted = (int) categoryTodos.stream().filter(Todo::isCompleted).count();
                    double catPercent = catTotal == 0 ? 0.0 : Math.round((catCompleted * 100.0 / catTotal) * 10.0) / 10.0;
                    String categoryName = categoryTodos.get(0).getCategory().getName();

                    return ProgressResponse.CategoryProgress.builder()
                            .categoryId(entry.getKey())
                            .name(categoryName)
                            .total(catTotal)
                            .completed(catCompleted)
                            .percent(catPercent)
                            .build();
                })
                .collect(Collectors.toList());

        return ProgressResponse.builder()
                .total(total)
                .completed(completed)
                .percent(percent)
                .byCategory(categoryProgressList)
                .build();
    }
}
