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
import com.banking.dao.LoanRepository;
import com.banking.dto.LoanApplicationRequestDTO;
import com.banking.dto.LoanApprovalDTO;
import com.banking.dto.LoanResponseDTO;
import com.banking.dto.UpdateLoanRequestDTO;
import com.banking.enums.LoanStatus;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.LoanIsNotApprovedException;
import com.banking.exceptions.LoanIsNotRejectedException;
import com.banking.exceptions.LoanNotFoundException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Loan;
import com.banking.serviceImpl.LoanServiceImpl;

@ExtendWith(MockitoExtension.class)
public class LoanServiceImplTest {
	
	@Mock
	private CustomerRepository customerRepository;
	
	@Mock
	private AccountRepository accountRepository;

	@Mock
	private LoanRepository loanRepository;
	
	@InjectMocks
	LoanServiceImpl loanService;
	
	@Test
	void applayLoan_Success() {
		
		Long customerId = 1L;
		
		Customer customer = new Customer();
		customer.setCustomerId(customerId);
		
		
		LoanApplicationRequestDTO requestDTO = new LoanApplicationRequestDTO();
		requestDTO.setAccountId(1L);
		requestDTO.setRequestedAmount(new BigDecimal("5000.00"));
		requestDTO.setTenureMonths(5);
		requestDTO.setPurpose("HomeLoan");
		
		Account account = new Account();
		account.setAccountId(1L);
		
		Loan loan = new Loan();
		loan.setLoanId(1L);
		loan.setCustomer(customer);
		loan.setAccount(account);
		
		when(accountRepository.findById(requestDTO.getAccountId())).thenReturn(Optional.of(account));
		when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
		when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
		
		LoanResponseDTO responseDTO = loanService.applayLoan(requestDTO, customerId);
		
		assertNotNull(responseDTO);
		assertEquals(LoanStatus.PENDING, responseDTO.getLoanStatus());
		assertEquals(new BigDecimal("5000.00"), responseDTO.getRequestedAmount());
		assertEquals(1L, requestDTO.getAccountId());
		
		verify(customerRepository, times(1)).findById(customerId);
		verify(accountRepository, times(1)).findById(requestDTO.getAccountId());
		verify(loanRepository, times(1)).save(any(Loan.class));
	
	}
	
	@Test
	void applayLoan_CustomerNotFound(){
		
		Long customerId = 1L;
		
		LoanApplicationRequestDTO requestDTO = new LoanApplicationRequestDTO();
		requestDTO.setAccountId(1L);
		requestDTO.setRequestedAmount(new BigDecimal("5000.00"));
		requestDTO.setTenureMonths(5);
		requestDTO.setPurpose("HomeLoan");
		
		assertThrows(CustomerNotFoundException.class, () -> loanService.applayLoan(requestDTO, customerId));
		
		verify(customerRepository, times(1)).findById(customerId);
		verify(accountRepository, never()).findById(requestDTO.getAccountId());
		verify(loanRepository, never()).save(any(Loan.class));
		
	}
	
	@Test
	void applayLoan_AccountNotFound() {
		
		Long customerId = 1L;
		
		Customer customer = new Customer();
		customer.setCustomerId(customerId);
		
		LoanApplicationRequestDTO requestDTO = new LoanApplicationRequestDTO();
		requestDTO.setAccountId(1L);
		requestDTO.setRequestedAmount(new BigDecimal("5000.00"));
		requestDTO.setTenureMonths(5);
		requestDTO.setPurpose("HomeLoan");
		
		when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
		when(accountRepository.findById(requestDTO.getAccountId())).thenReturn(Optional.empty());
		
		assertThrows(RuntimeException.class, () -> loanService.applayLoan(requestDTO, customerId));
		
		verify(customerRepository, times(1)).findById(customerId);
		verify(accountRepository, times(1)).findById(requestDTO.getAccountId());
		verify(loanRepository, never()).save(any(Loan.class));
	}
	
	@Test
	void getAllLoans_Success() {

	    List<Loan> loans = Arrays.asList(createLoan(LoanStatus.PENDING),createLoan(LoanStatus.APPROVED));

	    when(loanRepository.findAll()).thenReturn(loans);

	    List<LoanResponseDTO> responseList = loanService.getAllLoans();

	    assertNotNull(responseList);
	    assertEquals(2, responseList.size());

	    verify(loanRepository, times(1)).findAll();
	}

	@Test
	void getAllLoans_EmptyList() {

	    when(loanRepository.findAll()).thenReturn(Collections.emptyList());

	    List<LoanResponseDTO> responseList = loanService.getAllLoans();

	    assertNotNull(responseList);
	    assertTrue(responseList.isEmpty());

	    verify(loanRepository, times(1)).findAll();
	}
	
	@Test
	void getLoansByCustomerId_Success() {

	    Long customerId = 1L;

	    Customer customer = new Customer();
	    customer.setCustomerId(customerId);

	    List<Loan> loans = Arrays.asList(createLoan(LoanStatus.PENDING));

	    when(customerRepository.findById(customerId)) .thenReturn(Optional.of(customer));
	    when(loanRepository.findByCustomer_CustomerId(customerId)).thenReturn(loans);

	    List<LoanResponseDTO> responseList = loanService.getLoansByCustomerId(customerId);

	    assertNotNull(responseList);
	    assertEquals(1, responseList.size());

	    verify(customerRepository, times(1)).findById(customerId);
	    verify(loanRepository, times(1)).findByCustomer_CustomerId(customerId);
	}

	@Test
	void getLoansByCustomerId_CustomerNotFound() {

	    Long customerId = 1L;

	    when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

	    assertThrows(CustomerNotFoundException.class,() -> loanService.getLoansByCustomerId(customerId));

	    verify(customerRepository, times(1)).findById(customerId);
	    verify(loanRepository, never()).findByCustomer_CustomerId(customerId);
	}

	@Test
	void getLoansByCustomerId_EmptyList() {

	    Long customerId = 1L;

	    Customer customer = new Customer();
	    customer.setCustomerId(customerId);

	    when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

	    when(loanRepository.findByCustomer_CustomerId(customerId)).thenReturn(Collections.emptyList());

	    List<LoanResponseDTO> responseList = loanService.getLoansByCustomerId(customerId);

	    assertNotNull(responseList);
	    assertTrue(responseList.isEmpty());

	    verify(loanRepository, times(1)).findByCustomer_CustomerId(customerId);
	}
	
	@Test
	void approveLoan_Success() {

	    Long loanId = 1L;

	    Loan loan = createLoan(LoanStatus.PENDING);

	    LoanApprovalDTO approvalDTO = new LoanApprovalDTO();
	    approvalDTO.setLoanStatus(LoanStatus.APPROVED);
	    approvalDTO.setApprovedAmount(new BigDecimal("5000.00"));
	    approvalDTO.setInterestRate(new BigDecimal("8.5"));
	    approvalDTO.setAdminRemarks("Approved");

	    when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

	    when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    LoanResponseDTO responseDTO = loanService.approveLoan(approvalDTO, loanId);

	    assertNotNull(responseDTO);
	    assertEquals(LoanStatus.APPROVED, responseDTO.getLoanStatus());
	    assertEquals(new BigDecimal("5000.00"), responseDTO.getApprovedAmount());

	    verify(loanRepository, times(1)).findById(loanId);
	    verify(loanRepository, times(1)).save(any(Loan.class));
	}

	@Test
	void approveLoan_LoanNotFound() {

	    Long loanId = 1L;

	    LoanApprovalDTO approvalDTO = new LoanApprovalDTO();

	    when(loanRepository.findById(loanId)).thenReturn(Optional.empty());

	    assertThrows(LoanNotFoundException.class,() -> loanService.approveLoan(approvalDTO, loanId));

	    verify(loanRepository, never()).save(any(Loan.class));
	}

	@Test
	void approveLoan_LoanNotPending() {

	    Long loanId = 1L;

	    Loan loan = createLoan(LoanStatus.REJECTED);

	    LoanApprovalDTO approvalDTO = new LoanApprovalDTO();

	    when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

	    assertThrows(LoanIsNotApprovedException.class,() -> loanService.approveLoan(approvalDTO, loanId));

	    verify(loanRepository, never()).save(any(Loan.class));
	}
	
	@Test
	void rejectLoan_Success() {

	    Long loanId = 1L;

	    Loan loan = createLoan(LoanStatus.PENDING);

	    when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

	    when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    LoanResponseDTO responseDTO = loanService.rejectLoan(loanId);

	    assertNotNull(responseDTO);
	    assertEquals(LoanStatus.REJECTED, responseDTO.getLoanStatus());

	    verify(loanRepository, times(1)).findById(loanId);
	    verify(loanRepository, times(1)).save(any(Loan.class));
	}

	@Test
	void rejectLoan_LoanNotFound() {

	    Long loanId = 1L;

	    when(loanRepository.findById(loanId)).thenReturn(Optional.empty());

	    assertThrows(LoanNotFoundException.class,() -> loanService.rejectLoan(loanId));

	    verify(loanRepository, never()).save(any(Loan.class));
	}

	@Test
	void rejectLoan_LoanNotPending() {

	    Long loanId = 1L;

	    Loan loan = createLoan(LoanStatus.APPROVED);

	    when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

	    assertThrows(LoanIsNotRejectedException.class,() -> loanService.rejectLoan(loanId));

	    verify(loanRepository, never()).save(any(Loan.class));
	}
	
	@Test
	void updateLoanStatus_Success() {

	    Long loanId = 1L;

	    Loan loan = createLoan(LoanStatus.PENDING);

	    UpdateLoanRequestDTO requestDTO = new UpdateLoanRequestDTO();
	    requestDTO.setTenureMonths(10);
	    requestDTO.setPurpose("Education Loan");

	    when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

	    when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    LoanResponseDTO responseDTO = loanService.updateLoanStatus(loanId, requestDTO);

	    assertNotNull(responseDTO);
	    assertEquals(10, responseDTO.getTenureMonths());
	    assertEquals("Education Loan", responseDTO.getPurpose());

	    verify(loanRepository, times(1)).findById(loanId);
	    verify(loanRepository, times(1)).save(any(Loan.class));
	}

	@Test
	void updateLoanStatus_LoanNotFound() {

	    Long loanId = 1L;

	    UpdateLoanRequestDTO requestDTO = new UpdateLoanRequestDTO();

	    when(loanRepository.findById(loanId)).thenReturn(Optional.empty());

	    assertThrows(LoanNotFoundException.class,()-> loanService.updateLoanStatus(loanId, requestDTO));

	    verify(loanRepository, never()).save(any(Loan.class));
	}
	
	@Test
	void getLoanByStatus_Success() {

	    LoanStatus loanStatus = LoanStatus.PENDING;

	    List<Loan> loans = Arrays.asList(createLoan(LoanStatus.PENDING));

	    when(loanRepository.findByLoanStatus(loanStatus)).thenReturn(loans);

	    List<LoanResponseDTO> responseList = loanService.getLoanByStatus(loanStatus);

	    assertNotNull(responseList);
	    assertEquals(1, responseList.size());
	    assertEquals(LoanStatus.PENDING, responseList.get(0).getLoanStatus());

	    verify(loanRepository, times(1)).findByLoanStatus(loanStatus);
	}

	@Test
	void getLoanByStatus_NotFound() {

	    LoanStatus loanStatus = LoanStatus.PENDING;

	    when(loanRepository.findByLoanStatus(loanStatus)).thenReturn(Collections.emptyList());

	    assertThrows(LoanNotFoundException.class,()-> loanService.getLoanByStatus(loanStatus));

	    verify(loanRepository, times(1)).findByLoanStatus(loanStatus);
	}
	
	@Test
	void dispurseLoan_Success() {

	    Long loanId = 1L;

	    Loan loan = createLoan(LoanStatus.APPROVED);

	    when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

	    when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    LoanResponseDTO responseDTO = loanService.dispurseLoan(loanId);

	    assertNotNull(responseDTO);
	    assertEquals(LoanStatus.DISBURSED, responseDTO.getLoanStatus());

	    verify(loanRepository, times(1)).findById(loanId);
	    verify(loanRepository, times(1)).save(any(Loan.class));
	}

	@Test
	void dispurseLoan_LoanNotFound() {

	    Long loanId = 1L;

	    when(loanRepository.findById(loanId)).thenReturn(Optional.empty());

	    assertThrows(LoanNotFoundException.class,() -> loanService.dispurseLoan(loanId));

	    verify(loanRepository, never()).save(any(Loan.class));
	}

	@Test
	void dispurseLoan_LoanNotApproved() {

	    Long loanId = 1L;

	    Loan loan = createLoan(LoanStatus.PENDING);

	    when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

	    assertThrows(LoanIsNotApprovedException.class,() -> loanService.dispurseLoan(loanId));

	    verify(loanRepository, never()).save(any(Loan.class));
	}
	
	private Loan createLoan(LoanStatus status) {

	    Customer customer = new Customer();
	    customer.setCustomerId(1L);

	    Account account = new Account();
	    account.setAccountId(1L);

	    Loan loan = new Loan();

	    loan.setLoanId(1L);
	    loan.setCustomer(customer);
	    loan.setAccount(account);
	    loan.setLoanStatus(status);
	    loan.setRequestedAmount(new BigDecimal("5000.00"));
	    loan.setApprovedAmount(new BigDecimal("5000.00"));
	    loan.setTenureMonths(5);
	    loan.setIntrestRate(new BigDecimal("8.5"));
	    loan.setPurpose("HomeLoan");

	    return loan;
	}

}
