package com.finance.operations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OperationRepository extends JpaRepository<Operation, Long> {

    Optional<Operation> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndCategoryId(Long userId, Long categoryId);

    @Query("""
            SELECT o FROM Operation o
            WHERE o.userId = :userId
              AND (:type IS NULL OR o.type = :type)
              AND (:categoryId IS NULL OR o.categoryId = :categoryId)
              AND (CAST(:fromDate AS LocalDate) IS NULL OR o.date >= :fromDate)
              AND (CAST(:toDate AS LocalDate) IS NULL OR o.date <= :toDate)
            ORDER BY o.date DESC, o.id DESC
            """)
    List<Operation> findFiltered(
            @Param("userId") Long userId,
            @Param("type") OperationType type,
            @Param("categoryId") Long categoryId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}