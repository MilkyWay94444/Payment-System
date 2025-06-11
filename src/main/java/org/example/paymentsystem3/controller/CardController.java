package org.example.paymentsystem3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.model.dto.request.CardRequestDto;
import org.example.paymentsystem3.model.dto.response.CardResponseDto;
import org.example.paymentsystem3.model.dto.update.CardUpdateDto;
import org.example.paymentsystem3.model.enums.CardStatus;
import org.example.paymentsystem3.service.CardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Card Management", description = "API для управления картами")
public class CardController {

    private final CardService cardService;

    @GetMapping("/{id}")
    @Operation(summary = "Получить карту по ID")
    public ResponseEntity<CardResponseDto> getCardById(@PathVariable Long id) {
        CardResponseDto card = cardService.findById(id);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/number/{cardNumber}")
    @Operation(summary = "Получить карту по номеру")
    public ResponseEntity<CardResponseDto> getCardByNumber(@PathVariable String cardNumber) {
        CardResponseDto card = cardService.findByCardNumber(cardNumber);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Получить все карты клиента")
    public ResponseEntity<List<CardResponseDto>> getCardsByCustomer(@PathVariable Long customerId) {
        List<CardResponseDto> cards = cardService.findByCustomerId(customerId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Получить карты по статусу")
    public ResponseEntity<List<CardResponseDto>> getCardsByStatus(@PathVariable CardStatus status) {
        List<CardResponseDto> cards = cardService.findByStatus(status);
        return ResponseEntity.ok(cards);
    }

    @PostMapping("/customer/{customerId}")
    @Operation(summary = "Создать карту с указанным номером")
    public ResponseEntity<CardResponseDto> createCard(
            @PathVariable Long customerId,
            @Valid @RequestBody CardRequestDto cardRequest) {
        CardResponseDto card = cardService.create(cardRequest, customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @PostMapping("/customer/{customerId}/generate")
    @Operation(summary = "Создать карту с автоматически сгенерированным номером")
    public ResponseEntity<CardResponseDto> createCardWithGeneratedNumber(
            @PathVariable Long customerId,
            @RequestParam(required = false) BigDecimal initialBalance) {
        CardResponseDto card = cardService.createWithGeneratedNumber(customerId, initialBalance);
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @PutMapping
    @Operation(summary = "Обновить данные карты")
    public ResponseEntity<CardResponseDto> updateCard(@Valid @RequestBody CardUpdateDto cardUpdate) {
        CardResponseDto card = cardService.update(cardUpdate);
        return ResponseEntity.ok(card);
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Активировать карту")
    public ResponseEntity<Void> activateCard(@PathVariable Long id) {
        cardService.activateCard(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить карту")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/can-use-for-payment")
    @Operation(summary = "Проверить возможность использования карты для платежа")
    public ResponseEntity<Boolean> canUseForPayment(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        boolean canUse = cardService.canUseForPayment(id, amount);
        return ResponseEntity.ok(canUse);
    }

    @PutMapping("/{id}/debit")
    @Operation(summary = "Списать средства с карты")
    public ResponseEntity<Void> debitCard(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        cardService.debitCard(id, amount);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/credit")
    @Operation(summary = "Пополнить карту")
    public ResponseEntity<Void> creditCard(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        cardService.creditCard(id, amount);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/customer/{customerId}/sufficient-balance")
    @Operation(summary = "Получить активные карты с достаточным балансом")
    public ResponseEntity<List<CardResponseDto>> getActiveCardsWithSufficientBalance(
            @PathVariable Long customerId,
            @RequestParam BigDecimal minAmount) {
        List<CardResponseDto> cards = cardService.findActiveCardsWithSufficientBalance(customerId, minAmount);
        return ResponseEntity.ok(cards);
    }
}