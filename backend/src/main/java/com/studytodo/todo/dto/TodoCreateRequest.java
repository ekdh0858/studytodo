package com.studytodo.todo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class TodoCreateRequest {

    @NotBlank(message = "할일 제목을 입력해주세요.")
    @Size(max = 100, message = "할일 제목은 최대 100자까지 입력 가능합니다.")
    private String title;

    private UUID categoryId;

    private LocalDate dueDate;
}
