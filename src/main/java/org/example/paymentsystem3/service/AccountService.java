package org.example.paymentsystem3.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.paymentsystem3.constants.PaymentLimits;
import org.example.paymentsystem3.exception.BusinessException;
import org.example.paymentsystem3.exception.AccountException;
import org.example.paymentsystem3.exception.CustomerException;
import org.example.paymentsystem3.mapper.AccountMapper;
import org.example.paymentsystem3.model.dto.response.AccountResponseDto;
import org.example.paymentsystem3.model.dto.update.AccountUpdateDto;
import org.example.paymentsystem3.model.entity.AccountEntity;
import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.example.paymentsystem3.model.enums.AccountStatus;
import org.example.paymentsystem3.repository.AccountRepository;
import org.example.paymentsystem3.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountMapper accountMapper;
    private final PaymentLimits paymentLimits;

    @Transactional(readOnly = true)
    public List<AccountResponseDto> getAllAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId)
                .stream()
                .map(accountMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountResponseDto getAccountById(Long id) {
        AccountEntity account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountException("account.notFound"));
        return accountMapper.toResponseDTO(account);
    }

    @Transactional(readOnly = true)
    public AccountResponseDto getAccountByNumber(String accountNumber) {
        AccountEntity account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountException("account.notFound"));
        return accountMapper.toResponseDTO(account);
    }

    public AccountResponseDto createAccount(Long customerId) {

        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerException("customer.notFound"));


        if (accountRepository.countByCustomerId(customerId) >= paymentLimits.getMaxAccountsPerCustomer()) {
            throw new AccountException("account.limit.exceeded");
        }


        AccountEntity account = AccountEntity.builder()
                .accountNumber(generateAccountNumber())
                .customer(customer)
                .balance(BigDecimal.ZERO)
                .accountStatus(AccountStatus.NEW)
                .activationDate(LocalDateTime.now())
                .expirationDate(LocalDateTime.now().plusYears(5)) // Срок действия 5 лет
                .build();

        account = accountRepository.save(account);
        return accountMapper.toResponseDTO(account);
    }

    public AccountResponseDto updateAccount(AccountUpdateDto updateDTO) {
        AccountEntity account = accountRepository.findById(updateDTO.getId())
                .orElseThrow(() -> new AccountException("account.notFound"));

        accountMapper.updateEntityFromDTO(updateDTO, account);
        account = accountRepository.save(account);
        return accountMapper.toResponseDTO(account);
    }

    public AccountResponseDto activateAccount(Long id) {
        AccountEntity account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountException("account.notFound"));

        if (account.getAccountStatus() != AccountStatus.NEW) {
            throw new AccountException("account.already.activated");
        }

        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setActivationDate(LocalDateTime.now());
        account = accountRepository.save(account);
        return accountMapper.toResponseDTO(account);
    }

    public void deleteAccount(Long id) {
        AccountEntity account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountException("account.notFound"));

        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        } else if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new AccountException("account.has.balance");
        }

        accountRepository.delete(account);
    }

    public AccountResponseDto addBalance(Long id, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AccountException("account.amount.invalid");
        }

        AccountEntity account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountException("account.notFound"));

        if (account.getBalance() == null) {
            account.setBalance(amount);
        } else {
            account.setBalance(account.getBalance().add(amount));
        }
        account = accountRepository.save(account);
        return accountMapper.toResponseDTO(account);
    }

    public void deductBalance(Long accountId, BigDecimal amount) {
        if (accountId == null || amount == null) {
            throw new AccountException("account.invalid.parameters");
        }

        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountException("account.notFound"));

        if (account.getBalance() == null) {
            throw new AccountException("account.insufficient.balance");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new AccountException("account.insufficient.balance");
        }

        // Check if the remaining balance would be less than the minimum required amount
        BigDecimal remainingBalance = account.getBalance().subtract(amount);
        if (remainingBalance.compareTo(paymentLimits.getMinAccountBalance()) < 0) {
            throw new AccountException("account.minimum.balance.required");
        }

        account.setBalance(remainingBalance);
        accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public boolean isAccountExpired(Long accountId) {
        if (accountId == null) {
            throw new AccountException("account.invalid.parameters");
        }

        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountException("account.notFound"));

        LocalDateTime expirationDate = account.getExpirationDate();
        if (expirationDate == null) {
            return false;
        }

        return expirationDate.isBefore(LocalDateTime.now());
    }

    public void markExpiredAccounts() {
        LocalDateTime now = LocalDateTime.now();
        List<AccountEntity> expiredAccounts = accountRepository.findExpiredAccounts(now);

        for (AccountEntity account : expiredAccounts) {
            account.setAccountStatus(AccountStatus.EXPIRED);
        }

        if (!expiredAccounts.isEmpty()) {
            accountRepository.saveAll(expiredAccounts);
        }
    }

    @Transactional(readOnly = true)
    public boolean canUseForPayment(Long accountId, BigDecimal amount) {
        if (accountId == null || amount == null) {
            return false;
        }

        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountException("account.notFound"));

        if (account.getAccountStatus() != AccountStatus.ACTIVE) {
            log.info("Account {} cannot be used for payment: not active", accountId);
            return false;
        }

        if (account.getExpirationDate() == null) {
            log.info("Account {} cannot be used for payment: no expiration date", accountId);
            return false;
        }

        if (account.getExpirationDate().isBefore(LocalDateTime.now())) {
            log.info("Account {} cannot be used for payment: expired", accountId);
            return false;
        }

        if (account.getBalance() == null || account.getBalance().compareTo(amount) < 0) {
            log.info("Account {} cannot be used for payment: insufficient balance", accountId);
            return false;
        }

        BigDecimal remainingBalance = account.getBalance().subtract(amount);
        if (remainingBalance.compareTo(paymentLimits.getMinAccountBalance()) < 0) {
            log.info("Account {} cannot be used for payment: remaining balance would be below minimum", accountId);
            return false;
        }

        return true;
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = generateRandomAccountNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private String generateRandomAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
