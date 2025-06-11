package org.example.paymentsystem3.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.paymentsystem3.model.dto.response.CustomerStatisticsResponseDto;
import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.example.paymentsystem3.model.enums.CustomerStatus;
import org.example.paymentsystem3.repository.CustomerRepository;
import org.example.paymentsystem3.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MonitoringService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    private static final BigDecimal SUSPICIOUS_AMOUNT_THRESHOLD = new BigDecimal("100");


    public void checkAndMarkSuspiciousCustomers() {
        log.info("Starting suspicious customers check...");

        List<CustomerEntity> customers = customerRepository.findAll();
        int suspiciousCount = 0;

        for (CustomerEntity customer : customers) {
            if (customer == null || customer.getId() == null) {
                continue; // Пропускаем некорректные записи
            }

            if (customer.getCustomerStatus() == null || customer.getCustomerStatus() != CustomerStatus.SUSPICIOUS) {
                BigDecimal monthlyAmount = calculateMonthlyTransactionAmount(customer.getId());

                if (monthlyAmount != null && monthlyAmount.compareTo(SUSPICIOUS_AMOUNT_THRESHOLD) > 0) {
                    customer.setCustomerStatus(CustomerStatus.SUSPICIOUS);
                    customer.setMonthlyTransactionAmount(monthlyAmount);
                    customerRepository.save(customer);
                    suspiciousCount++;

                    log.warn("Customer ID: {}, FinCode: {} marked as suspicious. Monthly transactions: {} AZN",
                            customer.getId(), customer.getFinCode(), monthlyAmount);
                }
            }
        }

        log.info("Suspicious customers check completed. {} customers marked as suspicious", suspiciousCount);
    }

    /**
     * Вычисляет сумму транзакций клиента за текущий месяц
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateMonthlyTransactionAmount(Long customerId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        BigDecimal monthlySum = transactionRepository.sumTransactionAmountByCustomerAndDateRange(
                customerId, monthStart, now);

        return monthlySum != null ? monthlySum : BigDecimal.ZERO;
    }

    /**
      Получает список клиентов с высокой транзакционной активностью
     */
    @Transactional(readOnly = true)
    public List<CustomerEntity> getHighActivityCustomers() {
        return customerRepository.findCustomersWithHighTransactionAmount(SUSPICIOUS_AMOUNT_THRESHOLD);
    }

    /**
      Получает статистику по клиентам
     */
    @Transactional(readOnly = true)
    public CustomerStatisticsResponseDto getCustomerStatistics() {
        List<CustomerEntity> allCustomers = customerRepository.findAll();

        Long totalCustomers = (long) allCustomers.size();
        Long activeCustomers = allCustomers.stream()
                .mapToLong(c -> c.getCustomerStatus() != null && c.getCustomerStatus() == CustomerStatus.ACTIVE ? 1 : 0)
                .sum();
        Long suspiciousCustomers = allCustomers.stream()
                .mapToLong(c -> c.getCustomerStatus() != null && c.getCustomerStatus() == CustomerStatus.SUSPICIOUS ? 1 : 0)
                .sum();
        Long newCustomers = allCustomers.stream()
                .mapToLong(c -> c.getCustomerStatus() != null && c.getCustomerStatus() == CustomerStatus.NEW ? 1 : 0)
                .sum();

        return CustomerStatisticsResponseDto.builder()
                .totalCustomers(totalCustomers)
                .activeCustomers(activeCustomers)
                .suspiciousCustomers(suspiciousCustomers)
                .newCustomers(newCustomers)
                .build();
    }

    /**
     * Обновляет статистику транзакций для всех клиентов
     */
    public void updateAllCustomersTransactionStats() {
        log.info("Starting transaction statistics update for all customers...");

        List<CustomerEntity> customers = customerRepository.findAll();
        int updatedCount = 0;

        for (CustomerEntity customer : customers) {
            if (customer == null || customer.getId() == null) {
                continue; // Пропускаем некорректные записи
            }

            BigDecimal monthlyAmount = calculateMonthlyTransactionAmount(customer.getId());
            BigDecimal currentAmount = customer.getMonthlyTransactionAmount();

            // Проверяем, что текущая сумма не null и не равна вычисленной сумме
            if (monthlyAmount != null && (currentAmount == null || !monthlyAmount.equals(currentAmount))) {
                customer.setMonthlyTransactionAmount(monthlyAmount);
                customerRepository.save(customer);
                updatedCount++;
            }
        }

        log.info("Transaction statistics update completed. {} customers updated", updatedCount);
    }

}
