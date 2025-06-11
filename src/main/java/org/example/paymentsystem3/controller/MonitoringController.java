package org.example.paymentsystem3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.model.dto.response.CustomerStatisticsResponseDto;
import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.example.paymentsystem3.service.MonitoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Monitoring", description = "API для мониторинга системы (только для админов)")
public class MonitoringController {

    private final MonitoringService monitoringService;

    @PostMapping("/check-suspicious")
    @Operation(summary = "Проверить и отметить подозрительных клиентов")
    public ResponseEntity<Void> checkAndMarkSuspiciousCustomers() {
        monitoringService.checkAndMarkSuspiciousCustomers();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/customer/{customerId}/monthly-amount")
    @Operation(summary = "Вычислить месячную сумму транзакций клиента")
    public ResponseEntity<BigDecimal> calculateMonthlyTransactionAmount(@PathVariable Long customerId) {
        BigDecimal monthlyAmount = monitoringService.calculateMonthlyTransactionAmount(customerId);
        return ResponseEntity.ok(monthlyAmount);
    }

    @GetMapping("/high-activity-customers")
    @Operation(summary = "Получить клиентов с высокой активностью")
    public ResponseEntity<List<CustomerEntity>> getHighActivityCustomers() {
        List<CustomerEntity> customers = monitoringService.getHighActivityCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Получить статистику по клиентам")
    public ResponseEntity<CustomerStatisticsResponseDto> getCustomerStatistics() {
        CustomerStatisticsResponseDto statistics = monitoringService.getCustomerStatistics();
        return ResponseEntity.ok(statistics);
    }

    @PostMapping("/update-transaction-stats")
    @Operation(summary = "Обновить статистику транзакций для всех клиентов")
    public ResponseEntity<Void> updateAllCustomersTransactionStats() {
        monitoringService.updateAllCustomersTransactionStats();
        return ResponseEntity.ok().build();
    }
}
