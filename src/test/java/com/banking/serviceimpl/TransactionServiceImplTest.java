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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.AccountRepository;
import com.banking.dao.CustomerRepository;
import com.banking.dao.TransactionRepository;
import com.banking.dto.TransactionRequestDTO;
import com.banking.dto.TransactionResponseDTO;
import com.banking.enums.FraudStatus;
import com.banking.enums.TransactionStatus;
import com.banking.enums.TransactionType;
import com.banking.exceptions.AccountNotFoundException;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.TransactionsNotFoundException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transactions;
import com.banking.serviceImpl.TransactionServiceImpl;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;


    @Test
    void createTransaction_Success() {

        TransactionRequestDTO requestDTO = new TransactionRequestDTO();
        requestDTO.setSenderAccountId(1L);
        requestDTO.setReceiverAccountId(2L);
        requestDTO.setAmount(new BigDecimal("1000.00"));
        requestDTO.setTransactionType(TransactionType.DEPOSIT);
        requestDTO.setDescription("Deposited Successfully");

        Account sender = createAccount(1L, "SBI1001");
        Account receiver = createAccount(2L, "SBI1002");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(receiver));

        when(transactionRepository.save(any(Transactions.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response = transactionService.createTransaction(requestDTO);

        assertNotNull(response);
        assertEquals("SBI1001", response.getSenderAccountNumber());
        assertEquals("SBI1002", response.getReciverAccountNumber());
        assertEquals(new BigDecimal("1000.00"), response.getAmount());
        assertEquals(TransactionType.DEPOSIT, response.getTransactionType());
        assertEquals(TransactionStatus.SUCCESS, response.getTransactionStatus());
        assertEquals(FraudStatus.NORMAL, response.getFraudStatus());
        assertNotNull(response.getTransactionReference());

        verify(accountRepository, times(1)).findById(1L);
        verify(accountRepository, times(1)).findById(2L);
        verify(transactionRepository, times(1)).save(any(Transactions.class));
    }


    
    @Test
    void createTransaction_SenderNotFound() {

        TransactionRequestDTO requestDTO = createRequestDTO();

        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,() -> transactionService.createTransaction(requestDTO));

        assertEquals("Sender Account Not Found", exception.getMessage());

        verify(accountRepository, times(1)).findById(1L);
        verify(accountRepository, never()).findById(2L);
        verify(transactionRepository, never()).save(any(Transactions.class));
    }


    @Test
    void createTransaction_ReceiverNotFound() {

        TransactionRequestDTO requestDTO = createRequestDTO();

        Account sender = createAccount(1L, "SBI1001");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findById(2L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,() -> transactionService.createTransaction(requestDTO));

        assertEquals("Receiver Account Not Found", exception.getMessage());

        verify(accountRepository, times(1)).findById(1L);
        verify(accountRepository, times(1)).findById(2L);
        verify(transactionRepository, never()).save(any(Transactions.class));
    }


    @Test
    void getTransactionById_Success() {

        Transactions transaction = createTransaction(1L);

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        TransactionResponseDTO response = transactionService.getTransactionById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getTransactionId());
        assertEquals(new BigDecimal("1000.00"), response.getAmount());
        assertEquals(TransactionType.DEPOSIT, response.getTransactionType());

        verify(transactionRepository, times(1)).findById(1L);
    }


      @Test
    void getTransactionById_NotFound() {

        when(transactionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TransactionsNotFoundException.class,() -> transactionService.getTransactionById(1L));

        verify(transactionRepository, times(1)).findById(1L);
    }


     @Test
    void getAllTransactions_Success() {

        List<Transactions> transactions = new ArrayList<>();
        transactions.add(createTransaction(1L));
        transactions.add(createTransaction(2L));

        when(transactionRepository.findAll()).thenReturn(transactions);

        List<TransactionResponseDTO> response = transactionService.getAllTransactions();

        assertNotNull(response);
        assertEquals(2, response.size());

        verify(transactionRepository, times(1)).findAll();
    }


    @Test
    void getAllTransactions_EmptyList() {

        when(transactionRepository.findAll()).thenReturn(new ArrayList<>());

        List<TransactionResponseDTO> response = transactionService.getAllTransactions();

        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(transactionRepository, times(1)).findAll();
    }


    @Test
    void getTranctionsByAccountId_Success() {

        Account account = createAccount(2L, "SBI1002");

        List<Transactions> transactions = new ArrayList<>();
        transactions.add(createTransaction(1L));

        account.setRecivedTransaction(transactions);

        when(accountRepository.findById(2L)).thenReturn(Optional.of(account));

        List<TransactionResponseDTO> response = transactionService.getTranctionsByAccountId(2L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getTransactionId());

        verify(accountRepository, times(1)).findById(2L);
    }

    @Test
    void getTranctionsByAccountId_AccountNotFound() {

        when(accountRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> transactionService.getTranctionsByAccountId(2L));

        verify(accountRepository, times(1)).findById(2L);
    }

    @Test
    void getTranctionsByAccountId_NoTransactions() {

        Account account = createAccount(2L, "SBI1002");
        account.setRecivedTransaction(new ArrayList<>());

        when(accountRepository.findById(2L)).thenReturn(Optional.of(account));

        assertThrows(TransactionsNotFoundException.class,
                () -> transactionService.getTranctionsByAccountId(2L));

        verify(accountRepository, times(1)).findById(2L);
    }


    @Test
    void getTransactionsByCustomerId_Success() {

        Customer customer = new Customer();

        Account account = createAccount(1L, "SBI1001");

        Transactions transaction = createTransaction(1L);

        List<Transactions> sentTransactions = new ArrayList<>();
        sentTransactions.add(transaction);

        account.setSentTransactions(sentTransactions);
        account.setRecivedTransaction(new ArrayList<>());

        List<Account> accounts = new ArrayList<>();
        accounts.add(account);

        customer.setAccounts(accounts);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        List<TransactionResponseDTO> response = transactionService.getTransactionsByCustomerId(1L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getTransactionId());

        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    void getTransactionsByCustomerId_CustomerNotFound() {

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> transactionService.getTransactionsByCustomerId(1L));

        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    void getTransactionsByDateRange_Success() {

        LocalDateTime startDate = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2026, 12, 31, 23, 59);

        List<Transactions> transactions = new ArrayList<>();
        transactions.add(createTransaction(1L));

        when(transactionRepository.findByTransactionDateBetween(startDate, endDate)).thenReturn(transactions);
        List<TransactionResponseDTO> response = transactionService.getTransactionsByDateRange(startDate, endDate);

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(transactionRepository, times(1)).findByTransactionDateBetween(startDate, endDate);
    }

    @Test
    void getTransactionsByDateRange_NotFound() {

        LocalDateTime startDate = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2026, 12, 31, 23, 59);

        when(transactionRepository.findByTransactionDateBetween(startDate, endDate)).thenReturn(new ArrayList<>());

        assertThrows(TransactionsNotFoundException.class,() -> transactionService.getTransactionsByDateRange(startDate, endDate));

        verify(transactionRepository, times(1)).findByTransactionDateBetween(startDate, endDate);
    }


    @Test
    void getTransactionsByTransactionStatus_Success() {

        List<Transactions> transactions = new ArrayList<>();
        transactions.add(createTransaction(1L));

        when(transactionRepository.findTransactionsByTransactionStatus(TransactionStatus.SUCCESS)).thenReturn(transactions);

        List<TransactionResponseDTO> response = transactionService.getTransactionsByTransactionStatus(TransactionStatus.SUCCESS);

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(transactionRepository, times(1)).findTransactionsByTransactionStatus(TransactionStatus.SUCCESS);
    }

    @Test
    void getTransactionsByTransactionStatus_NotFound() {

        when(transactionRepository.findTransactionsByTransactionStatus(TransactionStatus.SUCCESS)).thenReturn(new ArrayList<>());

        assertThrows(TransactionsNotFoundException.class,() -> transactionService.getTransactionsByTransactionStatus(TransactionStatus.SUCCESS));

        verify(transactionRepository, times(1)).findTransactionsByTransactionStatus(TransactionStatus.SUCCESS);
    }


    // HELPER METHODS

    private TransactionRequestDTO createRequestDTO() {

        TransactionRequestDTO requestDTO = new TransactionRequestDTO();
        requestDTO.setSenderAccountId(1L);
        requestDTO.setReceiverAccountId(2L);
        requestDTO.setAmount(new BigDecimal("1000.00"));
        requestDTO.setTransactionType(TransactionType.DEPOSIT);
        requestDTO.setDescription("Test Transaction");

        return requestDTO;
    }


    private Account createAccount(Long id, String accountNumber) {

        Account account = new Account();
        account.setAccountId(id);
        account.setAccountNumber(accountNumber);

        return account;
    }


    private Transactions createTransaction(Long id) {

        Account sender = createAccount(1L, "SBI1001");
        Account receiver = createAccount(2L, "SBI1002");

        Transactions transaction = new Transactions();

        transaction.setTransactionId(id);
        transaction.setTransactionReference("TXN" + id);
        transaction.setAmount(new BigDecimal("1000.00"));
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setTransactionStatus(TransactionStatus.SUCCESS);
        transaction.setDescription("Test Transaction");
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setFraudStatus(FraudStatus.NORMAL);
        transaction.setSenderAccount(sender);
        transaction.setReciverAccount(receiver);

        return transaction;
    }
}