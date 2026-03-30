package com.studytodo.todo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.studytodo.todo.entity.Todo;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TodoResponse {

    private UUID id;
    private String title;
    private LocalDate dueDate;
    @JsonProperty("isCompleted")
    private boolean isCompleted;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID categoryId;
    private String categoryName;
    private String categoryColor;

    public static TodoResponse from(Todo todo) {
        return TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .dueDate(todo.getDueDate())
                .isCompleted(todo.isCompleted())
                .completedAt(todo.getCompletedAt())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .categoryId(todo.getCategory() != null ? todo.getCategory().getId() : null)
                .categoryName(todo.getCategory() != null ? todo.getCategory().getName() : null)
                .categoryColor(todo.getCategory() != null ? todo.getCategory().getColor() : null)
                .build();
    }
}
