package com.studytodo.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CategoryRequest {

    @NotBlank(message = "카테고리 이름을 입력해주세요.")
    @Size(max = 20, message = "카테고리 이름은 최대 20자까지 입력 가능합니다.")
    private String name;

    @NotBlank(message = "색상을 입력해주세요.")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "색상은 #RRGGBB 형식이어야 합니다.")
    private String color;
}
