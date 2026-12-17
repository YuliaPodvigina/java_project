package com.finance.operations;

import jakarta.validation.Valid;
import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operations")
public class OperationController {

    private final OperationRepository operationRepository;
    private final CategoryRepository categoryRepository;

    public OperationController(OperationRepository operationRepository, CategoryRepository categoryRepository) {
        this.operationRepository = operationRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<OperationDto> list(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) OperationType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        List<Operation> operations = operationRepository.findFiltered(userId, type, categoryId, from, to);
        List<OperationDto> result = new ArrayList<>();
        for (Operation operation : operations) {
            result.add(toDto(userId, operation));
        }
        return result;
    }

    @GetMapping("/{id}")
    public OperationDto getOne(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        Operation operation = operationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Операция не найдена"));
        return toDto(userId, operation);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OperationDto create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody OperationRequest request
    ) {
        Operation operation = new Operation();
        fill(userId, operation, request);
        operationRepository.save(operation);
        return toDto(userId, operation);
    }

    @PutMapping("/{id}")
    public OperationDto update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody OperationRequest request
    ) {
        Operation operation = operationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Операция не найдена"));
        fill(userId, operation, request);
        operationRepository.save(operation);
        return toDto(userId, operation);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        Operation operation = operationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Операция не найдена"));
        operationRepository.delete(operation);
    }

    private void fill(Long userId, Operation operation, OperationRequest request) {
        Long categoryId = request.categoryId();
        if (categoryId != null) {
            categoryRepository.findByIdAndUserId(categoryId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));
        }
        operation.setUserId(userId);
        operation.setAmount(request.amount());
        operation.setDate(request.date());
        operation.setCategoryId(categoryId);
        operation.setComment(request.comment());
        operation.setType(request.type());
    }

    private OperationDto toDto(Long userId, Operation operation) {
        String categoryName = null;
        if (operation.getCategoryId() != null) {
            categoryName = categoryRepository.findByIdAndUserId(operation.getCategoryId(), userId)
                    .map(Category::getName)
                    .orElse(null);
        }
        return new OperationDto(
                operation.getId(),
                operation.getAmount(),
                operation.getDate(),
                operation.getCategoryId(),
                categoryName,
                operation.getComment(),
                operation.getType()
        );
    }
}
