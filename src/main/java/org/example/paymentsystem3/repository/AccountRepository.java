package org.example.paymentsystem3.repository;

import org.example.paymentsystem3.model.entity.AccountEntity;
import org.example.paymentsystem3.model.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByAccountNumber(String accountNumber);

    List<AccountEntity> findByCustomerId(Long customerId);

    List<AccountEntity> findByAccountStatus(AccountStatus accountStatus);

    boolean existsByAccountNumber(String accountNumber);

    @Query("SELECT COUNT(a) FROM AccountEntity a WHERE a.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT a FROM AccountEntity a WHERE a.customer.id = :customerId AND a.accountStatus = :status")
    List<AccountEntity> findByCustomerIdAndStatus(@Param("customerId") Long customerId, @Param("status") AccountStatus status);

    @Query("SELECT a FROM AccountEntity a WHERE a.expirationDate < :currentDate AND a.accountStatus != 'EXPIRED'")
    List<AccountEntity> findExpiredAccounts(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT a FROM AccountEntity a WHERE a.customer.id = :customerId AND a.balance >= :minBalance AND a.accountStatus = 'ACTIVE'")
    List<AccountEntity> findActiveAccountsWithSufficientBalance(
            @Param("customerId") Long customerId,
            @Param("minBalance") BigDecimal minBalance
    );
}
