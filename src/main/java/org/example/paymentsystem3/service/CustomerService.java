package org.example.paymentsystem3.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.paymentsystem3.constants.PaymentLimits;
import org.example.paymentsystem3.exception.BusinessException;
import org.example.paymentsystem3.exception.CustomerException;
import org.example.paymentsystem3.mapper.CustomerMapper;
import org.example.paymentsystem3.model.dto.request.CustomerRequestDto;
import org.example.paymentsystem3.model.dto.response.CustomerResponseDto;
import org.example.paymentsystem3.model.dto.update.CustomerUpdateDto;
import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.example.paymentsystem3.model.enums.CustomerStatus;
import org.example.paymentsystem3.repository.AccountRepository;
import org.example.paymentsystem3.repository.CardRepository;
import org.example.paymentsystem3.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final CustomerMapper customerMapper;
    private final PaymentLimits paymentLimits;

    @Transactional(readOnly = true)
    public CustomerResponseDto findById(Long id) {
        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerException("customer.notFound"));
        return customerMapper.toResponseDTO(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> findAll() {
        List<CustomerEntity> customers = customerRepository.findAll();
        return customers.stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> findByCustomerStatus(CustomerStatus status) {
        List<CustomerEntity> customers = customerRepository.findByCustomerStatus(status);
        return customers.stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerResponseDto create(CustomerRequestDto customerRequest) {
        if (customerRepository.existsByFinCode(customerRequest.getFinCode())) {
            throw new CustomerException("customer.fincode.exists");
        }

        CustomerEntity customer = CustomerEntity.builder()
                .firstName(customerRequest.getFirstName())
                .lastName(customerRequest.getLastName())
                .finCode(customerRequest.getFinCode())
                .age(customerRequest.getAge())
                .customerStatus(CustomerStatus.NEW)
                .monthlyTransactionAmount(BigDecimal.ZERO)
                .build();

        CustomerEntity savedCustomer = customerRepository.save(customer);
        log.info("Created new customer with id: {}", savedCustomer.getId());
        return customerMapper.toResponseDTO(savedCustomer);
    }

    @Transactional
    public CustomerResponseDto update(CustomerUpdateDto customerUpdate) {
        CustomerEntity customer = customerRepository.findById(customerUpdate.getId())
                .orElseThrow(() -> new CustomerException("customer.notFound"));

        customer.setFirstName(customerUpdate.getFirstName());
        customer.setLastName(customerUpdate.getLastName());
        customer.setAge(customerUpdate.getAge());

        CustomerEntity updatedCustomer = customerRepository.save(customer);
        log.info("Updated customer with id: {}", updatedCustomer.getId());
        return customerMapper.toResponseDTO(updatedCustomer);
    }

    @Transactional
    public void delete(Long id) {
        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerException("customer.notFound"));

        customerRepository.delete(customer);
        log.info("Deleted customer with id: {}", id);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> findSuspiciousCustomers() {
        List<CustomerEntity> customers = customerRepository.findByCustomerStatus(CustomerStatus.SUSPICIOUS);
        return customers.stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> findHighActivityCustomers() {
        List<CustomerEntity> customers = customerRepository.findCustomersWithHighTransactionAmount(
                paymentLimits.getSuspiciousMonthlyLimit()); // Using configured suspicious monthly limit
        return customers.stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public boolean canCreateCard(Long customerId) {
        long cardCount = cardRepository.countByCustomerId(customerId);
        return cardCount < paymentLimits.getMaxCardsPerCustomer();
    }

    @Transactional(readOnly = true)
    public boolean canCreateAccount(Long customerId) {
        long accountCount = accountRepository.countByCustomerId(customerId);
        return accountCount < paymentLimits.getMaxAccountsPerCustomer();
    }
}
