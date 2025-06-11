package org.example.paymentsystem3.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.paymentsystem3.exception.BusinessException;
import org.example.paymentsystem3.mapper.TransactionMapper;
import org.example.paymentsystem3.model.dto.request.TransactionRequestDto;
import org.example.paymentsystem3.model.dto.response.TransactionResponseDto;
import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.example.paymentsystem3.model.entity.TransactionEntity;
import org.example.paymentsystem3.model.enums.SourceType;
import org.example.paymentsystem3.model.enums.TransactionStatus;
import org.example.paymentsystem3.repository.CustomerRepository;
import org.example.paymentsystem3.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final TransactionMapper transactionMapper;
    private final CardService cardService;
    private final AccountService accountService;

    @Transactional(readOnly = true)
    public TransactionResponseDto getTransactionById(Long id) {
        TransactionEntity transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("transaction.notFound"));
        return transactionMapper.toResponseDTO(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getAllTransactionsByCustomer(Long customerId) {
        List<TransactionEntity> transactions = transactionRepository.findByCustomerId(customerId);
        return transactions.stream()
                .map(transactionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getTransactionsByStatus(TransactionStatus status) {
        List<TransactionEntity> transactions = transactionRepository.findByTransactionStatus(status);
        return transactions.stream()
                .map(transactionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionResponseDto createTransaction(TransactionRequestDto requestDTO) {
        CustomerEntity customer = customerRepository.findById(requestDTO.getCustomerId())
                .orElseThrow(() -> new BusinessException("user.notFound"));

        // Validate source exists and has sufficient balance
        if (requestDTO.getSourceType() == SourceType.CARD) {
            if (!cardService.canUseForPayment(requestDTO.getSourceId(), requestDTO.getAmount())) {
                throw new BusinessException("transaction.card.cannot.use");
            }
        } else if (requestDTO.getSourceType() == SourceType.ACCOUNT) {
            try {
                // This will throw an exception if the account doesn't have sufficient balance
                accountService.deductBalance(requestDTO.getSourceId(), BigDecimal.ZERO);
            } catch (BusinessException e) {
                throw new BusinessException("transaction.account.cannot.use");
            }
        } else {
            throw new BusinessException("transaction.invalid.source.type");
        }

        TransactionEntity transaction = TransactionEntity.builder()
                .customer(customer)
                .sourceType(requestDTO.getSourceType())
                .sourceId(requestDTO.getSourceId())
                .amount(requestDTO.getAmount())
                .transactionStatus(TransactionStatus.PENDING)
                .build();

        TransactionEntity savedTransaction = transactionRepository.save(transaction);
        log.info("Created new transaction with id: {} for customer: {}", 
                savedTransaction.getId(), customer.getId());

        return transactionMapper.toResponseDTO(savedTransaction);
    }

    @Transactional
    public void processTransaction(Long id) {
        TransactionEntity transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("transaction.notFound"));

        if (transaction.getTransactionStatus() != TransactionStatus.PENDING) {
            throw new BusinessException("transaction.not.pending");
        }

        try {
            if (transaction.getSourceType() == SourceType.CARD) {
                cardService.debitCard(transaction.getSourceId(), transaction.getAmount());
            } else if (transaction.getSourceType() == SourceType.ACCOUNT) {
                accountService.deductBalance(transaction.getSourceId(), transaction.getAmount());
            }

            transaction.setTransactionStatus(TransactionStatus.SUCCESS);
            transaction.setProcessedAt(LocalDateTime.now());

            
            CustomerEntity customer = transaction.getCustomer();
            if (customer != null) {
                customer.setLastTransactionDate(LocalDateTime.now());
                customerRepository.save(customer);
            }

            log.info("Successfully processed transaction with id: {}", id);
        } catch (Exception e) {
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            log.error("Failed to process transaction with id: {}", id, e);
        }

        transactionRepository.save(transaction);
    }

    @Transactional
    public void processAllPendingTransactions() {
        List<TransactionEntity> pendingTransactions = transactionRepository.findTodayPendingTransactions();
        log.info("Found {} pending transactions to process", pendingTransactions.size());

        for (TransactionEntity transaction : pendingTransactions) {
            try {
                processTransaction(transaction.getId());
            } catch (Exception e) {
                log.error("Error processing transaction with id: {}", transaction.getId(), e);
            }
        }
    }

    @Transactional(readOnly = true)
    public BigDecimal getMonthlyTransactionAmount(Long customerId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        BigDecimal amount = transactionRepository.sumTransactionAmountByCustomerAndDateRange(
                customerId, monthStart, now);

        return amount != null ? amount : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getTransactionsByDateRange(
            Long customerId, LocalDateTime startDate, LocalDateTime endDate) {
        List<TransactionEntity> transactions = transactionRepository.findByCustomerIdAndDateRange(
                customerId, startDate, endDate);

        return transactions.stream()
                .map(transactionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
