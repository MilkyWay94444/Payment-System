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
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management", description = "API for managing current accounts")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/{id}")
    @Operation(summary = "Get an account by ID")
    public ResponseEntity<AccountResponseDto> getAccountById(@PathVariable Long id) {
        AccountResponseDto account = accountService.getAccountById(id);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Get an account by number")
    public ResponseEntity<AccountResponseDto> getAccountByNumber(@PathVariable String accountNumber) {
        AccountResponseDto account = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all customer accounts")
    public ResponseEntity<List<AccountResponseDto>> getAccountsByCustomer(@PathVariable Long customerId) {
        List<AccountResponseDto> accounts = accountService.getAllAccountsByCustomer(customerId);
        return ResponseEntity.ok(accounts);
    }

    @PostMapping("/customer/{customerId}")
    @Operation(summary = "Create a new account for a client")
    public ResponseEntity<AccountResponseDto> createAccount(@PathVariable Long customerId) {
        AccountResponseDto account = accountService.createAccount(customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @PutMapping
    @Operation(summary = "Update account details")
    public ResponseEntity<AccountResponseDto> updateAccount(@Valid @RequestBody AccountUpdateDto updateDTO) {
        AccountResponseDto account = accountService.updateAccount(updateDTO);
        return ResponseEntity.ok(account);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/activate")
    @Operation(summary = "Activate account")
    public ResponseEntity<AccountResponseDto> activateAccount(@PathVariable Long id) {
        AccountResponseDto account = accountService.activateAccount(id);
        return ResponseEntity.ok(account);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete account")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/add-balance")
    @Operation(summary = "Replenish account balance")
    public ResponseEntity<AccountResponseDto> addBalance(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        AccountResponseDto account = accountService.addBalance(id, amount);
        return ResponseEntity.ok(account);
    }

    @PutMapping("/{id}/deduct-balance")
    @Operation(summary = "Decrease account balance")
    public ResponseEntity<AccountResponseDto> deductBalance(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        accountService.deductBalance(id, amount);
        AccountResponseDto account = accountService.getAccountById(id);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/{id}/is-expired")
    @Operation(summary = "Check whether the account has expired")
    public ResponseEntity<Boolean> isAccountExpired(@PathVariable Long id) {
        boolean isExpired = accountService.isAccountExpired(id);
        return ResponseEntity.ok(isExpired);
    }

    @GetMapping("/{id}/can-use-for-payment")
    @Operation(summary = "Check whether the account can be used for payment")
    public ResponseEntity<Boolean> canUseForPayment(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        boolean canUse = accountService.canUseForPayment(id, amount);
        return ResponseEntity.ok(canUse);
    }
}
