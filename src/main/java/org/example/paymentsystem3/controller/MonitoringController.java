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
@Tag(name = "Monitoring", description = "API for system monitoring (for admins only)")
public class MonitoringController {

    private final MonitoringService monitoringService;
    //это тоже посмотреть,походу неправильно работает
    @PostMapping("/check-suspicious")
    @Operation(summary = "Check and flag suspicious customers")
    public ResponseEntity<Void> checkAndMarkSuspiciousCustomers() {
        monitoringService.checkAndMarkSuspiciousCustomers();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/customer/{customerId}/monthly-amount")
    @Operation(summary = "Calculate the monthly amount of customer transactions")
    public ResponseEntity<BigDecimal> calculateMonthlyTransactionAmount(@PathVariable Long customerId) {
        BigDecimal monthlyAmount = monitoringService.calculateMonthlyTransactionAmount(customerId);
        return ResponseEntity.ok(monthlyAmount);
    }

    //это удалить
    @GetMapping("/high-activity-customers")
    @Operation(summary = "Get customers with high activity")
    public ResponseEntity<List<CustomerEntity>> getHighActivityCustomers() {
        List<CustomerEntity> customers = monitoringService.getHighActivityCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get statistics on clients")
    public ResponseEntity<CustomerStatisticsResponseDto> getCustomerStatistics() {
        CustomerStatisticsResponseDto statistics = monitoringService.getCustomerStatistics();
        return ResponseEntity.ok(statistics);
    }

    @PostMapping("/update-transaction-stats")
    @Operation(summary = "Update transaction statistics for all clients")
    public ResponseEntity<Void> updateAllCustomersTransactionStats() {
        monitoringService.updateAllCustomersTransactionStats();
        return ResponseEntity.ok().build();
    }
}
