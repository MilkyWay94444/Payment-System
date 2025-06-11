package org.example.paymentsystem3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.model.dto.response.AccountResponseDto;
import org.example.paymentsystem3.model.dto.update.AccountUpdateDto;
import org.example.paymentsystem3.service.AccountService;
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
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management", description = "API для управления расчетными счетами")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/{id}")
    @Operation(summary = "Получить счет по ID")
    public ResponseEntity<AccountResponseDto> getAccountById(@PathVariable Long id) {
        AccountResponseDto account = accountService.getAccountById(id);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Получить счет по номеру")
    public ResponseEntity<AccountResponseDto> getAccountByNumber(@PathVariable String accountNumber) {
        AccountResponseDto account = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Получить все счета клиента")
    public ResponseEntity<List<AccountResponseDto>> getAccountsByCustomer(@PathVariable Long customerId) {
        List<AccountResponseDto> accounts = accountService.getAllAccountsByCustomer(customerId);
        return ResponseEntity.ok(accounts);
    }

    @PostMapping("/customer/{customerId}")
    @Operation(summary = "Создать новый счет для клиента")
    public ResponseEntity<AccountResponseDto> createAccount(@PathVariable Long customerId) {
        AccountResponseDto account = accountService.createAccount(customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @PutMapping
    @Operation(summary = "Обновить данные счета")
    public ResponseEntity<AccountResponseDto> updateAccount(@Valid @RequestBody AccountUpdateDto updateDTO) {
        AccountResponseDto account = accountService.updateAccount(updateDTO);
        return ResponseEntity.ok(account);
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Активировать счет")
    public ResponseEntity<AccountResponseDto> activateAccount(@PathVariable Long id) {
        AccountResponseDto account = accountService.activateAccount(id);
        return ResponseEntity.ok(account);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить счет")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/add-balance")
    @Operation(summary = "Пополнить баланс счета")
    public ResponseEntity<AccountResponseDto> addBalance(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        AccountResponseDto account = accountService.addBalance(id, amount);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/{id}/is-expired")
    @Operation(summary = "Проверить, истек ли срок действия счета")
    public ResponseEntity<Boolean> isAccountExpired(@PathVariable Long id) {
        boolean isExpired = accountService.isAccountExpired(id);
        return ResponseEntity.ok(isExpired);
    }

    @GetMapping("/customer/{customerId}/sufficient-balance")
    @Operation(summary = "Проверить наличие счетов с достаточным балансом")
    public ResponseEntity<Boolean> hasAccountsWithSufficientBalance(
            @PathVariable Long customerId,
            @RequestParam BigDecimal amount) {
        boolean hasSufficient = accountService.hasAccountsWithSufficientBalance(customerId, amount);
        return ResponseEntity.ok(hasSufficient);
    }
}
