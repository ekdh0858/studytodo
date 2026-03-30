package com.studytodo.todo.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class ProgressResponse {

    private int total;
    private int completed;
    private double percent;
    private List<CategoryProgress> byCategory;

    @Getter
    @Builder
    public static class CategoryProgress {
        private UUID categoryId;
        private String name;
        private int total;
        private int completed;
        private double percent;
    }
}
