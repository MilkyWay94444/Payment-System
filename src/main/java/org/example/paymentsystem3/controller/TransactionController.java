package org.example.paymentsystem3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.model.dto.request.AccountToAccountTransferRequestDto;
import org.example.paymentsystem3.model.dto.request.AccountToCardTransferRequestDto;
import org.example.paymentsystem3.model.dto.request.CardToAccountTransferRequestDto;
import org.example.paymentsystem3.model.dto.request.CardToCardTransferRequestDto;
import org.example.paymentsystem3.model.dto.request.TransactionRequestDto;
import org.example.paymentsystem3.model.dto.response.TransactionResponseDto;
import org.example.paymentsystem3.model.enums.TransactionStatus;
import org.example.paymentsystem3.service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transaction Management", description = "API для управления транзакциями")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping("/{id}")
    @Operation(summary = "Получить транзакцию по ID")
    public ResponseEntity<TransactionResponseDto> getTransactionById(@PathVariable Long id) {
        TransactionResponseDto transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Получить все транзакции клиента")
    public ResponseEntity<List<TransactionResponseDto>> getTransactionsByCustomer(@PathVariable Long customerId) {
        List<TransactionResponseDto> transactions = transactionService.getAllTransactionsByCustomer(customerId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить транзакции по статусу (только для админов)")
    public ResponseEntity<List<TransactionResponseDto>> getTransactionsByStatus(@PathVariable TransactionStatus status) {
        List<TransactionResponseDto> transactions = transactionService.getTransactionsByStatus(status);
        return ResponseEntity.ok(transactions);
    }

    @PostMapping
    @Operation(summary = "Создать новую транзакцию")
    public ResponseEntity<TransactionResponseDto> createTransaction(@Valid @RequestBody TransactionRequestDto requestDTO) {
        TransactionResponseDto transaction = transactionService.createTransaction(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PutMapping("/{id}/process")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обработать конкретную транзакцию (только для админов)")
    public ResponseEntity<Void> processTransaction(@PathVariable Long id) {
        transactionService.processTransaction(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/process-all-pending")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обработать все ожидающие транзакции (только для админов)")
    public ResponseEntity<Void> processAllPendingTransactions() {
        transactionService.processAllPendingTransactions();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/customer/{customerId}/monthly-amount")
    @Operation(summary = "Получить месячную сумму транзакций клиента")
    public ResponseEntity<BigDecimal> getMonthlyTransactionAmount(@PathVariable Long customerId) {
        BigDecimal monthlyAmount = transactionService.getMonthlyTransactionAmount(customerId);
        return ResponseEntity.ok(monthlyAmount);
    }

    @GetMapping("/customer/{customerId}/date-range")
    @Operation(summary = "Получить транзакции клиента за период")
    public ResponseEntity<List<TransactionResponseDto>> getTransactionsByDateRange(
            @PathVariable Long customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<TransactionResponseDto> transactions = transactionService.getTransactionsByDateRange(
                customerId, startDate, endDate);
        return ResponseEntity.ok(transactions);
    }

    @PostMapping("/card-to-card")
    @Operation(summary = "Перевод средств между картами")
    public ResponseEntity<TransactionResponseDto> transferBetweenCards(@Valid @RequestBody CardToCardTransferRequestDto transferRequest) {
        TransactionResponseDto transaction = transactionService.transferBetweenCards(transferRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PostMapping("/card-to-account")
    @Operation(summary = "Перевод средств с карты на счет")
    public ResponseEntity<TransactionResponseDto> transferFromCardToAccount(@Valid @RequestBody CardToAccountTransferRequestDto transferRequest) {
        TransactionResponseDto transaction = transactionService.transferFromCardToAccount(transferRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PostMapping("/account-to-card")
    @Operation(summary = "Перевод средств со счета на карту")
    public ResponseEntity<TransactionResponseDto> transferFromAccountToCard(@Valid @RequestBody AccountToCardTransferRequestDto transferRequest) {
        TransactionResponseDto transaction = transactionService.transferFromAccountToCard(transferRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PostMapping("/account-to-account")
    @Operation(summary = "Перевод средств между счетами")
    public ResponseEntity<TransactionResponseDto> transferBetweenAccounts(@Valid @RequestBody AccountToAccountTransferRequestDto transferRequest) {
        TransactionResponseDto transaction = transactionService.transferBetweenAccounts(transferRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }
}
