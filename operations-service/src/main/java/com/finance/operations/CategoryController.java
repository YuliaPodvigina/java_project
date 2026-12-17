package com.finance.operations;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final OperationRepository operationRepository;

    public CategoryController(CategoryRepository categoryRepository, OperationRepository operationRepository) {
        this.categoryRepository = categoryRepository;
        this.operationRepository = operationRepository;
    }

    @GetMapping
    public List<CategoryDto> list(@RequestAttribute("userId") Long userId) {
        List<Category> categories = categoryRepository.findByUserIdOrderByNameAsc(userId);
        List<CategoryDto> result = new ArrayList<>();
        for (Category category : categories) {
            result.add(new CategoryDto(category.getId(), category.getName()));
        }
        return result;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody CategoryRequest request
    ) {
        Category category = categoryRepository.save(new Category(userId, request.name().trim()));
        return new CategoryDto(category.getId(), category.getName());
    }

    @PutMapping("/{id}")
    public CategoryDto update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request
    ) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Категория не найдена"));
        category.setName(request.name().trim());
        categoryRepository.save(category);
        return new CategoryDto(category.getId(), category.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Категория не найдена"));
        if (operationRepository.existsByUserIdAndCategoryId(userId, id)) {
            throw new ConflictException("Сначала удалите операции в этой категории");
        }
        categoryRepository.delete(category);
    }
}
