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
import org.springframework.security.access.prepost.PreAuthorize;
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
@Tag(name = "Card Management", description = "API for card management")
public class CardController {

    private final CardService cardService;

    @GetMapping("/{id}")
    @Operation(summary = "Get a card by ID")
    public ResponseEntity<CardResponseDto> getCardById(@PathVariable Long id) {
        CardResponseDto card = cardService.findById(id);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/number/{cardNumber}")
    @Operation(summary = "Get a card by number")
    public ResponseEntity<CardResponseDto> getCardByNumber(@PathVariable String cardNumber) {
        CardResponseDto card = cardService.findByCardNumber(cardNumber);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all customer cards")
    public ResponseEntity<List<CardResponseDto>> getCardsByCustomer(@PathVariable Long customerId) {
        List<CardResponseDto> cards = cardService.findByCustomerId(customerId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get cards by status")
    public ResponseEntity<List<CardResponseDto>> getCardsByStatus(@PathVariable CardStatus status) {
        List<CardResponseDto> cards = cardService.findByStatus(status);
        return ResponseEntity.ok(cards);
    }

    @PostMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a card with the specified number")
    public ResponseEntity<CardResponseDto> createCard(
            @PathVariable Long customerId,
            @Valid @RequestBody CardRequestDto cardRequest) {
        CardResponseDto card = cardService.create(cardRequest, customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @PostMapping("/customer/{customerId}/generate")
    @Operation(summary = "Create a card with an automatically generated number")
    public ResponseEntity<CardResponseDto> createCardWithGeneratedNumber(
            @PathVariable Long customerId,
            @RequestParam(required = false) BigDecimal initialBalance) {
        CardResponseDto card = cardService.createWithGeneratedNumber(customerId, initialBalance);
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update card data")
    public ResponseEntity<CardResponseDto> updateCard(@Valid @RequestBody CardUpdateDto cardUpdate) {
        CardResponseDto card = cardService.update(cardUpdate);
        return ResponseEntity.ok(card);
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate card")
    public ResponseEntity<Void> activateCard(@PathVariable Long id) {
        cardService.activateCard(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete card")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/can-use-for-payment")
    @Operation(summary = "Check whether the card can be used for payment")
    public ResponseEntity<Boolean> canUseForPayment(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        boolean canUse = cardService.canUseForPayment(id, amount);
        return ResponseEntity.ok(canUse);
    }

    @PutMapping("/{id}/deduct-balance")
    @Operation(summary = "Decrease account balance")
    public ResponseEntity<CardResponseDto> debitCard(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        cardService.debitCard(id, amount);
        CardResponseDto card = cardService.findById(id);
        return ResponseEntity.ok(card);
    }

    @PutMapping("/{id}/add-balance")
    @Operation(summary = "Replenish account balance")
    public ResponseEntity<CardResponseDto> creditCard(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        cardService.creditCard(id, amount);
        CardResponseDto card = cardService.findById(id);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/{id}/is-expired")
    @Operation(summary = "Check whether the card has expired")
    public ResponseEntity<Boolean> isCardExpired(@PathVariable Long id) {
        boolean isExpired = cardService.isCardExpired(id);
        return ResponseEntity.ok(isExpired);
    }
}
