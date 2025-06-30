package org.example.paymentsystem3.repository;

import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.example.paymentsystem3.model.enums.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    boolean existsByFinCode(String finCode);

    List<CustomerEntity> findByCustomerStatus(CustomerStatus customerStatus);

    @Query("SELECT c FROM CustomerEntity c WHERE c.monthlyTransactionAmount > :amount")
    List<CustomerEntity> findCustomersWithHighTransactionAmount(@Param("amount") BigDecimal amount);


}
