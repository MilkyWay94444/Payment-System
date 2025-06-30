package org.example.paymentsystem3.repository;

import org.example.paymentsystem3.model.entity.TransactionEntity;
import org.example.paymentsystem3.model.enums.SourceType;
import org.example.paymentsystem3.model.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    List<TransactionEntity> findByCustomerId(Long customerId);

    List<TransactionEntity> findByTransactionStatus(TransactionStatus status);


    @Query("SELECT t FROM TransactionEntity t WHERE t.customer.id = :customerId AND t.createdAt BETWEEN :startDate AND :endDate")
    List<TransactionEntity> findByCustomerIdAndDateRange(
            @Param("customerId") Long customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT SUM(t.amount) FROM TransactionEntity t WHERE t.customer.id = :customerId AND t.createdAt BETWEEN :startDate AND :endDate AND t.transactionStatus = 'SUCCESS'")
    BigDecimal sumTransactionAmountByCustomerAndDateRange(
            @Param("customerId") Long customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT t FROM TransactionEntity t WHERE t.transactionStatus = 'PENDING'")
    List<TransactionEntity> findAllPendingTransactions();


    @Query("SELECT COUNT(t) > 0 FROM TransactionEntity t WHERE t.customer.id = :customerId AND t.sourceType = :sourceType AND t.transactionStatus = :status")
    boolean existsByCustomerIdAndSourceTypeAndStatus(
            @Param("customerId") Long customerId, 
            @Param("sourceType") SourceType sourceType, 
            @Param("status") TransactionStatus status);
}
