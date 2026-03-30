package com.studytodo.category.service;

import com.studytodo.category.dto.CategoryRequest;
import com.studytodo.category.dto.CategoryResponse;
import com.studytodo.category.entity.Category;
import com.studytodo.category.repository.CategoryRepository;
import com.studytodo.common.exception.BusinessException;
import com.studytodo.common.exception.ErrorCode;
import com.studytodo.user.entity.User;
import com.studytodo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories(String userId) {
        UUID userUUID = UUID.fromString(userId);
        return categoryRepository.findAllByUserId(userUUID).stream()
                .map(CategoryResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoryResponse createCategory(String userId, CategoryRequest request) {
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Category category = Category.builder()
                .user(user)
                .name(request.getName())
                .color(request.getColor())
                .build();

        Category saved = categoryRepository.save(category);
        return CategoryResponse.from(saved);
    }

    @Transactional
    public void deleteCategory(String userId, UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));

        if (!category.getUser().getId().equals(UUID.fromString(userId))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        categoryRepository.delete(category);
    }
}
