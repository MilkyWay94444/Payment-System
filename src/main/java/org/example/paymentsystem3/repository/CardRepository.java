package org.example.paymentsystem3.repository;

import org.example.paymentsystem3.model.entity.CardEntity;
import org.example.paymentsystem3.model.enums.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<CardEntity, Long> {

    Optional<CardEntity> findByCardNumber(String cardNumber);

    List<CardEntity> findByCustomerId(Long customerId);

    List<CardEntity> findByCardStatus(CardStatus cardStatus);

    boolean existsByCardNumber(String cardNumber);

    @Query("SELECT COUNT(c) FROM CardEntity c WHERE c.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT c FROM CardEntity c WHERE c.expirationDate < :currentDate AND c.cardStatus != 'EXPIRED'")
    List<CardEntity> findExpiredCards(@Param("currentDate") LocalDateTime currentDate);


}
