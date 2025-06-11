package org.example.paymentsystem3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.model.dto.request.CustomerRequestDto;
import org.example.paymentsystem3.model.dto.response.CustomerResponseDto;
import org.example.paymentsystem3.model.dto.update.CustomerUpdateDto;
import org.example.paymentsystem3.model.enums.CustomerStatus;
import org.example.paymentsystem3.service.CustomerService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "API для управления клиентами")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/{id}")
    @Operation(summary = "Получить клиента по ID")
    public ResponseEntity<CustomerResponseDto> getCustomerById(@PathVariable Long id) {
        CustomerResponseDto customer = customerService.findById(id);
        return ResponseEntity.ok(customer);
    }


    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить всех клиентов (только для админов)")
    public ResponseEntity<List<CustomerResponseDto>> getAllCustomers() {
        List<CustomerResponseDto> customers = customerService.findAll();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить клиентов по статусу")
    public ResponseEntity<List<CustomerResponseDto>> getCustomersByStatus(@PathVariable CustomerStatus status) {
        List<CustomerResponseDto> customers = customerService.findByCustomerStatus(status);
        return ResponseEntity.ok(customers);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Создать нового клиента")
    public ResponseEntity<CustomerResponseDto> createCustomer(@Valid @RequestBody CustomerRequestDto customerRequest) {
        CustomerResponseDto customer = customerService.create(customerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    @PutMapping
    @Operation(summary = "Обновить данные клиента")
    public ResponseEntity<CustomerResponseDto> updateCustomer(@Valid @RequestBody CustomerUpdateDto customerUpdate) {
        CustomerResponseDto customer = customerService.update(customerUpdate);
        return ResponseEntity.ok(customer);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить клиента")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/suspicious")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить подозрительных клиентов")
    public ResponseEntity<List<CustomerResponseDto>> getSuspiciousCustomers() {
        List<CustomerResponseDto> customers = customerService.findSuspiciousCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/high-activity")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить клиентов с высокой активностью")
    public ResponseEntity<List<CustomerResponseDto>> getHighActivityCustomers() {
        List<CustomerResponseDto> customers = customerService.findHighActivityCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{customerId}/can-create-card")
    @Operation(summary = "Проверить возможность создания карты")
    public ResponseEntity<Boolean> canCreateCard(@PathVariable Long customerId) {
        boolean canCreate = customerService.canCreateCard(customerId);
        return ResponseEntity.ok(canCreate);
    }

    @GetMapping("/{customerId}/can-create-account")
    @Operation(summary = "Проверить возможность создания счета")
    public ResponseEntity<Boolean> canCreateAccount(@PathVariable Long customerId) {
        boolean canCreate = customerService.canCreateAccount(customerId);
        return ResponseEntity.ok(canCreate);
    }
}
