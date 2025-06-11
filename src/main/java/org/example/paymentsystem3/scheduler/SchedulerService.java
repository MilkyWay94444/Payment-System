package org.example.paymentsystem3.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.paymentsystem3.service.AccountService;
import org.example.paymentsystem3.service.CardService;
import org.example.paymentsystem3.service.MonitoringService;
import org.example.paymentsystem3.service.TransactionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final CardService cardService;
    private final MonitoringService monitoringService;

    /**
     * Обрабатывает все pending транзакции каждую ночь в полночь
     */
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void processNightlyTransactions() {
        log.info("Starting nightly transaction processing...");

        try {
            transactionService.processAllPendingTransactions();
            log.info("Nightly transaction processing completed successfully");
        } catch (Exception e) {
            log.error("Error during nightly transaction processing", e);
        }
    }

    /**
     * Проверяет и помечает истекшие карты и счета
     * Выполняется каждый час
     */
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void checkExpiredPaymentMethods() {
        log.info("Checking for expired payment methods...");

        try {
            accountService.markExpiredAccounts();
            cardService.markExpiredCards();
            log.info("Expired payment methods check completed");
        } catch (Exception e) {
            log.error("Error during expired payment methods check", e);
        }
    }

    /**
     * Проверяет подозрительную активность клиентов
     * Выполняется каждый день в 1:00
     */
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void checkSuspiciousActivity() {
        log.info("Checking for suspicious customer activity...");

        try {
            monitoringService.checkAndMarkSuspiciousCustomers();
            log.info("Suspicious activity check completed");
        } catch (Exception e) {
            log.error("Error during suspicious activity check", e);
        }
    }
}
