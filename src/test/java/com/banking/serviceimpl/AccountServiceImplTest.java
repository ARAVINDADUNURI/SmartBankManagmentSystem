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
import java.util.ArrayList;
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
import com.banking.dto.AccountBalanceResponseDTO;
import com.banking.dto.AccountRequestDTO;
import com.banking.dto.AccountResponseDTO;
import com.banking.dto.UpdateAccountBalanceDTO;
import com.banking.dto.UpdateAccountRequestDTO;
import com.banking.enums.AccountStatus;
import com.banking.enums.AccountType;
import com.banking.exceptions.AccountNotFoundException;
import com.banking.exceptions.AccountNumberNotFoundException;
import com.banking.exceptions.AccountStatusFoundException;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.UPINotFoundException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.serviceImpl.AccountServiceImpl;

@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {
	
	@Mock
	private CustomerRepository customerRepository;
	
	@Mock
	private AccountRepository accountRepository;
	
	@InjectMocks
	private AccountServiceImpl accountService;
	
	@Test
	void createAccount_Success() {
		
		Long customerId = 1L;
		
		Customer customer = new Customer();
		customer.setCustomerId(customerId);
		
		AccountRequestDTO accountRequestDto = new AccountRequestDTO();
		accountRequestDto.setCustomerId(customerId);
		
		when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
		 when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

		  AccountResponseDTO response = accountService.createAccount(accountRequestDto);
		
		  assertNotNull(response);
		  assertNotNull(response.getAccountNumber());
		  assertNotNull(response.getUpiId());
		  assertEquals(BigDecimal.ZERO, response.getBalance());
		  assertEquals(AccountStatus.ACTIVE, response.getAccountStatus());
		
		  verify(customerRepository, times(1)).findById(customerId);
		  verify(accountRepository, times(1)).save(any(Account.class));
	}
	
	@Test
	void getAccountById_Sucess() {
		
		Long accountId = 1L;
		
		Account account = new Account();
		
		account.setAccountId(accountId);
		account.setAccountNumber("SB1795748139169");
		account.setAccountType(AccountType.CURRENT);
		account.setBalance(new BigDecimal("5000.00"));
		account.setAccountStatus(AccountStatus.ACTIVE);
		
		when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
		AccountResponseDTO responseDTO = accountService.getAccountById(accountId);
		
		assertNotNull(responseDTO);
		assertEquals(accountId, responseDTO.getAccountId());
		assertEquals("SB1795748139169", responseDTO.getAccountNumber());
		assertEquals(new BigDecimal("5000.00"), responseDTO.getBalance());
		assertEquals(AccountStatus.ACTIVE, responseDTO.getAccountStatus());
		
		verify(accountRepository, times(1)).findById(accountId);

	}
	
	@Test
	void getAccountByAccountNumber_Success(){
		
		String accountNumber = "SB1795748139169";
		
		Account account = new Account();
		
		account.setAccountId(1L);
		account.setAccountNumber(accountNumber);
		account.setAccountType(AccountType.SAVINGS);
		account.setBalance(new BigDecimal("50000.00"));
		account.setAccountStatus(AccountStatus.ACTIVE);
		
		when(accountRepository.findAccountByAccountNumber(accountNumber)).thenReturn(account);
		AccountResponseDTO responseDTO = accountService.getAccountByAccountNumber(accountNumber);
		
		assertNotNull(responseDTO);
		assertEquals(1L, responseDTO.getAccountId());
		assertEquals(accountNumber, responseDTO.getAccountNumber());
		assertEquals(new BigDecimal("50000.00"), responseDTO.getBalance());
		assertEquals(AccountStatus.ACTIVE, responseDTO.getAccountStatus());
		
		verify(accountRepository, times(1)).findAccountByAccountNumber(accountNumber);
		
	}
	
	@Test
	void getAccountByUpiId_Success(){
		
		String upiId = "user1795748139170@sbank";
		
		Account account = new Account();
		account.setAccountId(1L);
		account.setAccountNumber("SB1795748139169");
		account.setUpiId(upiId);
		account.setAccountType(AccountType.SAVINGS);
		account.setBalance(new BigDecimal("50000.00"));
		account.setAccountStatus(AccountStatus.ACTIVE);
		
		when(accountRepository.findAccountByUpiId(upiId)).thenReturn(account);
		AccountResponseDTO responseDTO = accountService.getAccountByUpiId(upiId);
		
		assertNotNull(responseDTO);
		assertEquals(1L, responseDTO.getAccountId());
		assertEquals("SB1795748139169", responseDTO.getAccountNumber());
		assertEquals(upiId, responseDTO.getUpiId());
		assertEquals(new BigDecimal("50000.00"), responseDTO.getBalance());
		assertEquals(AccountStatus.ACTIVE, responseDTO.getAccountStatus());
		
		verify(accountRepository, times(1)).findAccountByUpiId(upiId);

	}
	
	@Test
	void getAccountsByCustomerId_Sucess(){
	Long customerId = 1L;

	Account account1 = new Account();
	account1.setAccountId(1L);
	account1.setAccountNumber("SB1001");
	account1.setAccountType(AccountType.SAVINGS);
	account1.setBalance(new BigDecimal("5000.00"));
	account1.setAccountStatus(AccountStatus.ACTIVE);

	Account account2 = new Account();
	account2.setAccountId(2L);
	account2.setAccountNumber("SB1002");
	account2.setAccountType(AccountType.CURRENT);
	account2.setBalance(new BigDecimal("10000.00"));
	account2.setAccountStatus(AccountStatus.ACTIVE);

	List<Account> accounts = new ArrayList<>();
	accounts.add(account1);
	accounts.add(account2);
	
	when(accountRepository.findByCustomer_CustomerId(customerId)).thenReturn(accounts);
	List<AccountResponseDTO> responseList = accountService.getAccountsByCustomerId(customerId);
	
	assertNotNull(responseList);
	assertEquals(2, responseList.size());
	assertEquals(1L, responseList.get(0).getAccountId());
	assertEquals(2L, responseList.get(1).getAccountId());
	assertEquals("SB1001", responseList.get(0).getAccountNumber());
	assertEquals("SB1002", responseList.get(1).getAccountNumber());
		
	verify(accountRepository, times(1)).findByCustomer_CustomerId(customerId);
	}
	
	@Test
	void getAllAccounts_Sucess(){
		
		Account account1 = new Account();
		account1.setAccountId(1L);
		account1.setAccountNumber("SB1001");
		account1.setAccountType(AccountType.SAVINGS);
		account1.setBalance(new BigDecimal("5000.00"));
		account1.setAccountStatus(AccountStatus.ACTIVE);

		Account account2 = new Account();
		account2.setAccountId(2L);
		account2.setAccountNumber("SB1002");
		account2.setAccountType(AccountType.CURRENT);
		account2.setBalance(new BigDecimal("10000.00"));
		account2.setAccountStatus(AccountStatus.ACTIVE);

		List<Account> accounts = new ArrayList<>();
		accounts.add(account1);
		accounts.add(account2);
		
		when(accountRepository.findAll()).thenReturn(accounts);
		
		List<AccountResponseDTO> responseList = accountService.getAllAccounts();
		
		assertNotNull(responseList);
		assertEquals(2, responseList.size());
		assertEquals(1L, responseList.get(0).getAccountId());
		assertEquals(2L, responseList.get(1).getAccountId());
		assertEquals("SB1001", responseList.get(0).getAccountNumber());
		assertEquals("SB1002", responseList.get(1).getAccountNumber());
		
		verify(accountRepository, times(1)).findAll();
		
	}
	
	
	@Test
	void updateAccount_Sucess(){
		
		Long accountId = 1L;
		
		Account account = new Account();
		
		account.setAccountId(accountId);
		account.setAccountNumber("SBI001");
		account.setAccountType(AccountType.CURRENT);
		account.setBalance(new BigDecimal("5000.00"));
		account.setBranchName("Jangaon");
		account.setAccountStatus(AccountStatus.ACTIVE);
		
		UpdateAccountRequestDTO requestDTO = new UpdateAccountRequestDTO();
		
		requestDTO.setAccountType(AccountType.SAVINGS);
		requestDTO.setBranchName("Hyderabad");
		
		when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
		when(accountRepository.save(account)).thenReturn(account);
		
		AccountResponseDTO responseDTO = accountService.updateAccount(accountId, requestDTO);
		
		assertNotNull(responseDTO);
		assertEquals(1L, responseDTO.getAccountId());
		assertEquals("SBI001", responseDTO.getAccountNumber());
		assertEquals(AccountType.SAVINGS, responseDTO.getAccountType());
		assertEquals(new BigDecimal("5000.00"), responseDTO.getBalance());
		assertEquals(AccountStatus.ACTIVE, responseDTO.getAccountStatus());

		verify(accountRepository, times(1)).findById(accountId);
		verify(accountRepository, times(1)).save(any(Account.class));
	}
	
	@Test
	void blockAccount_Success(){
		
		Long accountId = 1L;
		
		Account account = new Account();
		
		account.setAccountId(accountId);
		account.setAccountNumber("SBI001");
		account.setAccountType(AccountType.SAVINGS);
		account.setBalance(new BigDecimal("5000.00"));
		account.setAccountStatus(AccountStatus.ACTIVE);
		
		when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
		when(accountRepository.save(account)).thenReturn(account);
		
		AccountResponseDTO responseDTO = accountService.blockAccount(accountId);
		
		assertNotNull(responseDTO);
		assertEquals(accountId, responseDTO.getAccountId());
		assertEquals("SBI001", responseDTO.getAccountNumber());
		assertEquals(AccountStatus.CLOSED, responseDTO.getAccountStatus());
		
		verify(accountRepository, times(1)).findById(accountId);
		verify(accountRepository, times(1)).save(any(Account.class));
	}
	
	@Test
	void closeAccount_Success() {

	    Long accountId = 1L;

	    Account account = new Account();
	    account.setAccountId(accountId);
	    account.setAccountNumber("SBI001");
	    account.setAccountType(AccountType.SAVINGS);
	    account.setBalance(new BigDecimal("5000.00"));
	    account.setAccountStatus(AccountStatus.ACTIVE);

	    when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
	    when(accountRepository.save(account)).thenReturn(account);

	    AccountResponseDTO responseDTO = accountService.closeAccount(accountId);

	    assertNotNull(responseDTO);
	    assertEquals(accountId, responseDTO.getAccountId());
	    assertEquals("SBI001", responseDTO.getAccountNumber());
	    assertEquals(AccountStatus.CLOSED, responseDTO.getAccountStatus());

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, times(1)).save(any(Account.class));
	}
	
	@Test
	void getAccountBalance_Success() {

	    Long accountId = 1L;

	    Account account = new Account();
	    account.setAccountId(accountId);
	    account.setAccountNumber("SBI001");
	    account.setBalance(new BigDecimal("5000.00"));
	    account.setAccountStatus(AccountStatus.ACTIVE);

	    when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

	    AccountBalanceResponseDTO responseDTO = accountService.getAccountBalance(accountId);

	    assertNotNull(responseDTO);
	    assertEquals(new BigDecimal("5000.00"), responseDTO.getBalance());

	    verify(accountRepository, times(1)).findById(accountId);
	}
	
	@Test
	void updateAccountBalance_Sucess() {
	
		Long accountId = 1L;
		
		Account account = new Account();
		
		account.setAccountId(accountId);
		account.setAccountNumber("SBI001");
		account.setBalance(new BigDecimal("1000.00"));
		account.setAccountStatus(AccountStatus.ACTIVE);
		
		UpdateAccountBalanceDTO accountBalanceDTO = new UpdateAccountBalanceDTO();
		
		accountBalanceDTO.setAmount(new BigDecimal("5000.00"));
		
		when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
		when(accountRepository.save(account)).thenReturn(account);
		
		AccountBalanceResponseDTO responseDTO = accountService.updateAccountBalance(accountId, accountBalanceDTO);
		
		assertNotNull(responseDTO);
		assertEquals(new BigDecimal("5000.00"), responseDTO.getBalance());
		
	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, times(1)).save(any(Account.class));

	}

//	Negative Test Cases
	
	@Test
	void createAccount_CustomerNotFound() {

	    Long customerId = 1L;

	    AccountRequestDTO accountRequestDTO = new AccountRequestDTO();
	    accountRequestDTO.setCustomerId(customerId);

	    when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
	    assertThrows(CustomerNotFoundException.class, () -> accountService.createAccount(accountRequestDTO));

	    verify(customerRepository, times(1)).findById(customerId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
	@Test
	void getAccountById_AccountNotFound() {

	    Long accountId = 1L;

	    when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

	    assertThrows(AccountNotFoundException.class, () -> accountService.getAccountById(accountId));

	    verify(accountRepository, times(1)).findById(accountId);
	}
	
	@Test 
	void getAccountByAccountNumber_NotFound() {
		
		String accountNumber ="SBI999";
		
		when(accountRepository.findAccountByAccountNumber(accountNumber)).thenReturn(null);
		
		assertThrows(AccountNumberNotFoundException.class,() -> accountService.getAccountByAccountNumber(accountNumber));		
	    verify(accountRepository, times(1)).findAccountByAccountNumber(accountNumber);

	}
	
	@Test
	void getAccountByUpiId_NotFound() {
		
		String upiId = "SBI45JN56";
		
		when(accountRepository.findAccountByUpiId(upiId)).thenReturn(null);
		assertThrows(UPINotFoundException.class, () -> accountService.getAccountByUpiId(upiId));
		
	    verify(accountRepository, times(1)).findAccountByUpiId(upiId);
	}
	
	@Test
	void getAccountsByCustomerId_NoAccountsFound() {

	    Long customerId = 1L;

	    when(accountRepository.findByCustomer_CustomerId(customerId)).thenReturn(Collections.emptyList());

	    assertThrows(AccountNotFoundException.class,() -> accountService.getAccountsByCustomerId(customerId));

	    verify(accountRepository, times(1)).findByCustomer_CustomerId(customerId);
	}
	
	@Test
	void updateAccount_AccountNotFound() {

	    Long accountId = 1L;

	    UpdateAccountRequestDTO accountRequestDTO = new UpdateAccountRequestDTO();

	    when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

	    assertThrows(AccountNotFoundException.class,() -> accountService.updateAccount(accountId, accountRequestDTO));

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
	@Test
	void blockAccount_AccountNotFound() {

	    Long accountId = 1L;

	    when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

	    assertThrows(AccountNotFoundException.class,() -> accountService.blockAccount(accountId));

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
	@Test
	void blockAccount_AlreadyClosed() {

	    Long accountId = 1L;

	    Account account = new Account();
	    account.setAccountId(accountId);
	    account.setAccountStatus(AccountStatus.CLOSED);

	    when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

	    assertThrows(AccountStatusFoundException.class,() -> accountService.blockAccount(accountId));

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
	@Test
	void closeAccount_AccountNotFound() {

	    Long accountId = 1L;

	    when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

	    assertThrows(AccountNotFoundException.class,() -> accountService.closeAccount(accountId));

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
	@Test
	void closeAccount_AlreadyClosed() {

	    Long accountId = 1L;

	    Account account = new Account();
	    account.setAccountId(accountId);
	    account.setAccountStatus(AccountStatus.CLOSED);

	    when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

	    assertThrows(AccountStatusFoundException.class,() -> accountService.closeAccount(accountId));

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
	@Test
	void closeAccount_NullStatus() {

	    Long accountId = 1L;

	    Account account = new Account();
	    account.setAccountId(accountId);
	    account.setAccountStatus(null);

	    when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

	    assertThrows(AccountStatusFoundException.class,() -> accountService.closeAccount(accountId));

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
	@Test
	void getAccountBalance_AccountNotFound() {

	    Long accountId = 1L;

	    when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

	    assertThrows(AccountNotFoundException.class,() -> accountService.getAccountBalance(accountId));

	    verify(accountRepository, times(1)).findById(accountId);
	}
	
	@Test
	void updateAccountBalance_AccountNotFound() {

	    Long accountId = 1L;

	    UpdateAccountBalanceDTO accountBalanceDTO = new UpdateAccountBalanceDTO();

	    when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

	    assertThrows(AccountNotFoundException.class,() -> accountService.updateAccountBalance(accountId, accountBalanceDTO));

	    verify(accountRepository, times(1)).findById(accountId);
	    verify(accountRepository, never()).save(any(Account.class));
	}
	
//	Edege Cases
	
	@Test
	void getAllAccounts_EmptyList() {

	    when(accountRepository.findAll()).thenReturn(Collections.emptyList());

	    List<AccountResponseDTO> responseList = accountService.getAllAccounts();

	    assertNotNull(responseList);
	    assertTrue(responseList.isEmpty());

	    verify(accountRepository, times(1)).findAll();
	}
	
	@Test
	void getAccountsByCustomerId_NullResult(){
		
		Long customerId = 1L;
		
		when(accountRepository.findByCustomer_CustomerId(customerId)).thenReturn(null);
		
		assertThrows(AccountNotFoundException.class, () -> accountService.getAccountsByCustomerId(customerId));
		
	    verify(accountRepository, times(1)).findByCustomer_CustomerId(customerId);

	}
	
	@Test
	void blockAccount_NullStatus() {
		
		Long accountId = 1L;
		
		Account account = new Account();
		account.setAccountId(accountId);
		account.setAccountStatus(null);
		
   when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

   when(accountRepository.save(account)).thenReturn(account);

   AccountResponseDTO responseDTO = accountService.blockAccount(accountId);

   assertNotNull(responseDTO);
   assertEquals(AccountStatus.CLOSED, responseDTO.getAccountStatus());

   verify(accountRepository, times(1)).findById(accountId);
   verify(accountRepository, times(1)).save(any(Account.class));

		
	}
}
