package com.banking.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.AccountRepository;
import com.banking.dao.CustomerRepository;
import com.banking.dao.SavingsRepository;
import com.banking.dto.SavingsRequestDTO;
import com.banking.dto.SavingsResponseDTO;
import com.banking.enums.GoalStatus;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.InsufficientBalanceException;
import com.banking.exceptions.NoSavingsAccountFoundException;
import com.banking.model.Customer;
import com.banking.model.Savings;
import com.banking.serviceImpl.SavingsServiceImpl;

@ExtendWith(MockitoExtension.class)
public class SavingsServiceImplTest {
	
	 @Mock
	    private SavingsRepository savingsRepository;

	    @Mock
	    private CustomerRepository customerRepository;

	    @Mock
	    private AccountRepository accountRepository;

	    @InjectMocks
	    private SavingsServiceImpl savingsService;

	    
	    @Test
	    void createSavingsAccount_Success() {

	        Long customerId = 1L;

	        Customer customer = new Customer();
	        customer.setCustomerId(customerId);

	        SavingsRequestDTO requestDTO = new SavingsRequestDTO();
	        requestDTO.setCustomerId(customerId);
	        requestDTO.setGoalName("Home");
	        requestDTO.setCurrentAmount(new BigDecimal("5000.00"));
	        requestDTO.setTargetedAmount(new BigDecimal("50000.00"));
	        requestDTO.setTargetedDate(LocalDate.of(2027, 12, 31));

	        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
	        when(savingsRepository.save(any(Savings.class))).thenAnswer(invocation -> {
	                    Savings savings = invocation.getArgument(0);
	                    savings.setGoalId(1L);
	                    return savings;
	                });

	        SavingsResponseDTO responseDTO = savingsService.createSavingsAccount(requestDTO);

	        assertNotNull(responseDTO);
	        assertEquals(1L, responseDTO.getGoalId());
	        assertEquals(customerId, responseDTO.getCustomerId());
	        assertEquals("Home", responseDTO.getGoalName());
	        assertEquals(new BigDecimal("5000.00"), responseDTO.getCurrentAmount());
	        assertEquals(new BigDecimal("50000.00"), responseDTO.getTargetedAmount());
	        assertEquals(GoalStatus.ACTIVE, responseDTO.getGoalStatus());

	        verify(customerRepository, times(1)).findById(customerId);
	        verify(savingsRepository, times(1)).save(any(Savings.class));
	    }

	    @Test
	    void createSavingsAccount_CustomerNotFound() {

	        Long customerId = 1L;

	        SavingsRequestDTO requestDTO = new SavingsRequestDTO();
	        requestDTO.setCustomerId(customerId);

	        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

	        assertThrows(CustomerNotFoundException.class,() -> savingsService.createSavingsAccount(requestDTO));

	        verify(customerRepository, times(1)).findById(customerId);
	        verify(savingsRepository, never()).save(any(Savings.class));
	    }
	    
	    @Test
	    void getSavingsByGoalId_Success() {

	        Long goalId = 1L;

	        Savings savings = createSavings(GoalStatus.ACTIVE);

	        when(savingsRepository.findById(goalId)).thenReturn(Optional.of(savings));

	        SavingsResponseDTO responseDTO = savingsService.getSavingsByGoalId(goalId);

	        assertNotNull(responseDTO);
	        assertEquals(goalId, responseDTO.getGoalId());
	        assertEquals(GoalStatus.ACTIVE, responseDTO.getGoalStatus());
	        assertEquals("Home", responseDTO.getGoalName());

	        verify(savingsRepository, times(1)).findById(goalId);
	    }

	    @Test
	    void getSavingsByGoalId_NotFound() {

	        Long goalId = 1L;

	        when(savingsRepository.findById(goalId)).thenReturn(Optional.empty());

	        assertThrows(NoSavingsAccountFoundException.class,() -> savingsService.getSavingsByGoalId(goalId));

	        verify(savingsRepository, times(1)).findById(goalId);
	    }
	    
	    @Test
	    void getAllSavingsAccount_Success() {

	        List<Savings> savingsList = Arrays.asList(createSavings(GoalStatus.ACTIVE),createSavings(GoalStatus.ACTIVE)
	        );

	        when(savingsRepository.findAll()).thenReturn(savingsList);

	        List<SavingsResponseDTO> responseList = savingsService.getAllSavingsAccount();

	        assertNotNull(responseList);
	        assertEquals(2, responseList.size());

	        verify(savingsRepository, times(1)).findAll();
	    }

	    @Test
	    void getAllSavingsAccount_EmptyList() {

	        when(savingsRepository.findAll()).thenReturn(Collections.emptyList());

	        List<SavingsResponseDTO> responseList = savingsService.getAllSavingsAccount();

	        assertNotNull(responseList);
	        assertTrue(responseList.isEmpty());

	        verify(savingsRepository, times(1)).findAll();
	    }
	    
	    @Test
	    void getSavingsAccountByCustomerId_Success() {

	        Long customerId = 1L;

	        Customer customer = new Customer();
	        customer.setCustomerId(customerId);

	        Savings savings = createSavings(GoalStatus.ACTIVE);
	        savings.setCustomer(customer);

	        customer.setSavings(savings);

	        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

	        SavingsResponseDTO responseDTO = savingsService.getSavingsAccountByCustomerId(customerId);

	        assertNotNull(responseDTO);
	        assertEquals(customerId, responseDTO.getCustomerId());
	        assertEquals("Home", responseDTO.getGoalName());

	        verify(customerRepository, times(1)).findById(customerId);
	    }

	    @Test
	    void getSavingsAccountByCustomerId_CustomerNotFound() {

	        Long customerId = 1L;

	        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

	        assertThrows(CustomerNotFoundException.class, () -> savingsService.getSavingsAccountByCustomerId(customerId));

	        verify(customerRepository, times(1)).findById(customerId);
	    }

	    @Test
	    void getSavingsAccountByCustomerId_NoSavingsAccount() {

	        Long customerId = 1L;

	        Customer customer = new Customer();
	        customer.setCustomerId(customerId);
	        customer.setSavings(null);

	        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
	        assertThrows(NoSavingsAccountFoundException.class,() -> savingsService.getSavingsAccountByCustomerId(customerId));
	        verify(customerRepository, times(1)).findById(customerId);
	    }
	    
	    @Test
	    void depositAmount_Success() {

	        Long accountId = 1L;
	        BigDecimal amount = new BigDecimal("500.00");

	        Savings savings = createSavings(GoalStatus.ACTIVE);

	        when(savingsRepository.findByAccount_AccountId(accountId)).thenReturn(Optional.of(savings));

	        when(savingsRepository.save(any(Savings.class))).thenAnswer(invocation -> invocation.getArgument(0));

	        SavingsResponseDTO responseDTO = savingsService.depositAmount(accountId, amount);

	        assertNotNull(responseDTO);
	        assertEquals(new BigDecimal("1500.00"), responseDTO.getCurrentAmount());

	        verify(savingsRepository, times(1)).findByAccount_AccountId(accountId);
	        verify(savingsRepository, times(1)).save(any(Savings.class));
	    }

	    @Test
	    void depositAmount_SavingsNotFound() {

	        Long accountId = 1L;
	        BigDecimal amount = new BigDecimal("500.00");

	        when(savingsRepository.findByAccount_AccountId(accountId)).thenReturn(Optional.empty());
	        assertThrows(NoSavingsAccountFoundException.class,() -> savingsService.depositAmount(accountId, amount));

	        verify(savingsRepository, times(1)).findByAccount_AccountId(accountId);
	        verify(savingsRepository, never()).save(any(Savings.class));
	    }

	    @Test
	    void depositAmount_InvalidAmount() {

	        Long accountId = 1L;

	        Savings savings = createSavings(GoalStatus.ACTIVE);

	        when(savingsRepository.findByAccount_AccountId(accountId)).thenReturn(Optional.of(savings));
	        assertThrows(IllegalArgumentException.class,() -> savingsService.depositAmount(accountId, BigDecimal.ZERO));

	        verify(savingsRepository, times(1)).findByAccount_AccountId(accountId);
	        verify(savingsRepository, never()).save(any(Savings.class));
	    }
	    
	    @Test
	    void withDrawAmount_Success() {

	        Long accountId = 1L;
	        BigDecimal amount = new BigDecimal("200.00");

	        Savings savings = createSavings(GoalStatus.ACTIVE);

	        when(savingsRepository.findByAccount_AccountId(accountId)).thenReturn(Optional.of(savings));
	        when(savingsRepository.save(any(Savings.class))).thenAnswer(invocation -> invocation.getArgument(0));

	        SavingsResponseDTO responseDTO = savingsService.withDrawAmount(accountId, amount);

	        assertNotNull(responseDTO);
	        assertEquals(new BigDecimal("800.00"), responseDTO.getCurrentAmount());

	        verify(savingsRepository, times(1)).findByAccount_AccountId(accountId);
	        verify(savingsRepository, times(1)).save(any(Savings.class));
	    }

	    @Test
	    void withDrawAmount_SavingsNotFound() {

	        Long accountId = 1L;
	        BigDecimal amount = new BigDecimal("200.00");

	        when(savingsRepository.findByAccount_AccountId(accountId)).thenReturn(Optional.empty());

	        assertThrows(NoSavingsAccountFoundException.class, () -> savingsService.withDrawAmount(accountId, amount));

	        verify(savingsRepository, times(1)).findByAccount_AccountId(accountId);
	        verify(savingsRepository, never()).save(any(Savings.class));
	    }

	    @Test
	    void withDrawAmount_InvalidAmount() {

	        Long accountId = 1L;

	        Savings savings = createSavings(GoalStatus.ACTIVE);

	        when(savingsRepository.findByAccount_AccountId(accountId)).thenReturn(Optional.of(savings));

	        assertThrows(IllegalArgumentException.class,() -> savingsService.withDrawAmount(accountId, BigDecimal.ZERO));

	        verify(savingsRepository, times(1)).findByAccount_AccountId(accountId);
	        verify(savingsRepository, never()).save(any(Savings.class));
	    }

	    @Test
	    void withDrawAmount_InsufficientBalance() {

	        Long accountId = 1L;
	        BigDecimal amount = new BigDecimal("2000.00");

	        Savings savings = createSavings(GoalStatus.ACTIVE);

	        when(savingsRepository.findByAccount_AccountId(accountId)).thenReturn(Optional.of(savings));

	        assertThrows(InsufficientBalanceException.class,() -> savingsService.withDrawAmount(accountId, amount));

	        verify(savingsRepository, times(1)).findByAccount_AccountId(accountId);
	        verify(savingsRepository, never()).save(any(Savings.class));
	    }
	    
	    private Savings createSavings(GoalStatus status) {

	        Customer customer = new Customer();
	        customer.setCustomerId(1L);

	        Savings savings = new Savings();

	        savings.setGoalId(1L);
	        savings.setGoalName("Home");
	        savings.setCurrentAmount(new BigDecimal("1000.00"));
	        savings.setTargetedAmount(new BigDecimal("50000.00"));
	        savings.setTargetedDate(LocalDate.of(2027, 12, 31));
	        savings.setGoalStatus(status);
	        savings.setCreatedAt(LocalDateTime.now());
	        savings.setUpdatedAt(LocalDateTime.now());
	        savings.setCustomer(customer);

	        return savings;
	    }
	    
}


