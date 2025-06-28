package org.example.paymentsystem3.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.paymentsystem3.constants.PaymentLimits;
import org.example.paymentsystem3.exception.CardException;
import org.example.paymentsystem3.exception.CustomerException;
import org.example.paymentsystem3.mapper.CardMapper;
import org.example.paymentsystem3.model.dto.request.CardRequestDto;
import org.example.paymentsystem3.model.dto.response.CardResponseDto;
import org.example.paymentsystem3.model.dto.update.CardUpdateDto;
import org.example.paymentsystem3.model.entity.CardEntity;
import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.example.paymentsystem3.model.enums.CardStatus;
import org.example.paymentsystem3.repository.CardRepository;
import org.example.paymentsystem3.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService {

    private final CardRepository cardRepository;
    private final CustomerRepository customerRepository;
    private final CardMapper cardMapper;
    private final PaymentLimits paymentLimits;

    private static final int DEFAULT_CARD_EXPIRATION_YEARS = 3;

    @Transactional(readOnly = true)
    public CardResponseDto findById(Long id) {
        CardEntity card = cardRepository.findById(id)
                .orElseThrow(() -> new CardException("card.notFound"));
        return cardMapper.toResponseDTO(card);
    }

    @Transactional(readOnly = true)
    public CardResponseDto findByCardNumber(String cardNumber) {
        CardEntity card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new CardException("card.notFound"));
        return cardMapper.toResponseDTO(card);
    }

    @Transactional(readOnly = true)
    public List<CardResponseDto> findByCustomerId(Long customerId) {
        List<CardEntity> cards = cardRepository.findByCustomerId(customerId);
        return cards.stream()
                .map(cardMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CardResponseDto> findByStatus(CardStatus status) {
        List<CardEntity> cards = cardRepository.findByCardStatus(status);
        return cards.stream()
                .map(cardMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CardResponseDto create(CardRequestDto cardRequest, Long customerId) {
        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerException("user.notFound"));

        if (cardRepository.countByCustomerId(customerId) >= paymentLimits.getMaxCardsPerCustomer()) {
            throw new CardException("card.max.limit.reached");
        }

        if (cardRepository.existsByCardNumber(cardRequest.getCardNumber())) {
            throw new CardException("card.number.exists");
        }

        CardEntity card = CardEntity.builder()
                .customer(customer)
                .cardNumber(cardRequest.getCardNumber())
                .balance(cardRequest.getBalance())
                .cardStatus(cardRequest.getStatus())
                .activationDate(cardRequest.getActivationDate())
                .expirationDate(cardRequest.getExpirationDate())
                .build();

        CardEntity savedCard = cardRepository.save(card);
        log.info("Created new card with id: {} for customer: {}", savedCard.getId(), customerId);
        return cardMapper.toResponseDTO(savedCard);
    }

    @Transactional
    public CardResponseDto createWithGeneratedNumber(Long customerId, BigDecimal initialBalance) {
        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerException("user.notFound"));

        if (cardRepository.countByCustomerId(customerId) >= paymentLimits.getMaxCardsPerCustomer()) {
            throw new CardException("card.max.limit.reached");
        }

        String cardNumber = generateUniqueCardNumber();
        LocalDateTime now = LocalDateTime.now();

        CardEntity card = CardEntity.builder()
                .customer(customer)
                .cardNumber(cardNumber)
                .balance(initialBalance != null ? initialBalance : BigDecimal.ZERO)
                .cardStatus(CardStatus.NEW)
                .activationDate(now)
                .expirationDate(now.plus(DEFAULT_CARD_EXPIRATION_YEARS, ChronoUnit.YEARS))
                .build();

        CardEntity savedCard = cardRepository.save(card);
        log.info("Created new card with generated number: {} for customer: {}", savedCard.getCardNumber(), customerId);
        return cardMapper.toResponseDTO(savedCard);
    }

    @Transactional
    public CardResponseDto update(CardUpdateDto updateDTO) {
        CardEntity card = cardRepository.findById(updateDTO.getId())
                .orElseThrow(() -> new CardException("card.notFound"));

        if (updateDTO.getBalance() != null) {
            card.setBalance(updateDTO.getBalance());
        }

        if (updateDTO.getStatus() != null) {
            card.setCardStatus(updateDTO.getStatus());
        }

        if (updateDTO.getActivationDate() != null) {
            card.setActivationDate(updateDTO.getActivationDate());
        }

        if (updateDTO.getExpirationDate() != null) {
            card.setExpirationDate(updateDTO.getExpirationDate());
        }

        CardEntity updatedCard = cardRepository.save(card);
        log.info("Updated card with id: {}", updatedCard.getId());
        return cardMapper.toResponseDTO(updatedCard);
    }

    @Transactional
    public void activateCard(Long id) {
        CardEntity card = cardRepository.findById(id)
                .orElseThrow(() -> new CardException("card.notFound"));

        if (card.getCardStatus() == CardStatus.ACTIVE) {
            throw new CardException("card.already.active");
        }

        if (card.getCardStatus() == CardStatus.EXPIRED) {
            throw new CardException("card.cannot.activate.expired");
        }

        card.setCardStatus(CardStatus.ACTIVE);
        card.setActivationDate(LocalDateTime.now());

        cardRepository.save(card);
        log.info("Activated card with id: {}", id);
    }

    @Transactional
    public void delete(Long id) {
        CardEntity card = cardRepository.findById(id)
                .orElseThrow(() -> new CardException("card.notFound"));

        cardRepository.delete(card);
        log.info("Deleted card with id: {}", id);
    }

    @Transactional(readOnly = true)
    public Boolean canUseForPayment(Long id, BigDecimal amount) {
        CardEntity card = cardRepository.findById(id)
                .orElseThrow(() -> new CardException("card.notFound"));

        if (card.getCardStatus() != CardStatus.ACTIVE) {
            log.info("Card {} cannot be used for payment: not active", id);
            return false;
        }

        if (card.getExpirationDate() == null) {
            log.info("Card {} cannot be used for payment: no expiration date", id);
            return false;
        }

        if (card.getExpirationDate().isBefore(LocalDateTime.now())) {
            log.info("Card {} cannot be used for payment: expired", id);
            return false;
        }

        if (card.getBalance() == null || card.getBalance().compareTo(amount) < 0) {
            log.info("Card {} cannot be used for payment: insufficient balance", id);
            return false;
        }

        BigDecimal remainingBalance = card.getBalance().subtract(amount);
        if (remainingBalance.compareTo(paymentLimits.getMinCardBalance()) < 0) {
            log.info("Card {} cannot be used for payment: remaining balance would be below minimum", id);
            return false;
        }

        return true;
    }

    @Transactional
    public void debitCard(Long id, BigDecimal amount) {
        CardEntity card = cardRepository.findById(id)
                .orElseThrow(() -> new CardException("card.notFound"));

        if (card.getCardStatus() != CardStatus.ACTIVE) {
            throw new CardException("card.cannot.debit.inactive");
        }

        if (card.getExpirationDate() == null) {
            throw new CardException("card.cannot.debit.no.expiration");
        }

        if (card.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new CardException("card.cannot.debit.expired");
        }

        if (card.getBalance() == null) {
            throw new CardException("card.cannot.debit.null.balance");
        }

        if (card.getBalance().compareTo(amount) < 0) {
            throw new CardException("card.insufficient.balance");
        }

        // Check if the remaining balance would be less than the minimum required amount
        BigDecimal remainingBalance = card.getBalance().subtract(amount);
        if (remainingBalance.compareTo(paymentLimits.getMinCardBalance()) < 0) {
            throw new CardException("card.minimum.balance.required");
        }

        card.setBalance(remainingBalance);
        cardRepository.save(card);
        log.info("Debited {} from card {}", amount, id);
    }

    @Transactional
    public void creditCard(Long id, BigDecimal amount) {
        CardEntity card = cardRepository.findById(id)
                .orElseThrow(() -> new CardException("card.notFound"));

        if (card.getCardStatus() != CardStatus.ACTIVE) {
            throw new CardException("card.cannot.credit.inactive");
        }

        if (card.getExpirationDate() == null) {
            throw new CardException("card.cannot.credit.no.expiration");
        }

        if (card.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new CardException("card.cannot.credit.expired");
        }

        if (card.getBalance() == null) {
            card.setBalance(amount);
        } else {
            card.setBalance(card.getBalance().add(amount));
        }
        cardRepository.save(card);
        log.info("Credited {} to card {}", amount, id);
    }


    private String generateUniqueCardNumber() {
        String cardNumber;
        do {
            cardNumber = generateRandomCardNumber();
        } while (cardRepository.existsByCardNumber(cardNumber));

        return cardNumber;
    }

    private String generateRandomCardNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(16);

        for (int i = 0; i < 16; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }

    @Transactional
    public void markExpiredCards() {
        LocalDateTime now = LocalDateTime.now();
        List<CardEntity> expiredCards = cardRepository.findExpiredCards(now);

        for (CardEntity card : expiredCards) {
            card.setCardStatus(CardStatus.EXPIRED);
        }

        if (!expiredCards.isEmpty()) {
            cardRepository.saveAll(expiredCards);
            log.info("Marked {} cards as expired", expiredCards.size());
        }
    }

    @Transactional(readOnly = true)
    public Boolean isCardExpired(Long cardId) {
        if (cardId == null) {
            throw new CardException("card.invalid.parameters");
        }

        CardEntity card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardException("card.notFound"));

        LocalDateTime expirationDate = card.getExpirationDate();
        if (expirationDate == null) {
            return false;
        }

        return expirationDate.isBefore(LocalDateTime.now());
    }
}
