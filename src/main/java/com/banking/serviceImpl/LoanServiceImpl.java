package com.banking.serviceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
import com.banking.service.LoanService;

@Service
public class LoanServiceImpl implements LoanService {
	
	public static final Logger log = LoggerFactory.getLogger(LoanService.class);
	
	@Autowired
	LoanRepository loanRepository;
	
	@Autowired
	CustomerRepository customerRepository;
	
	@Autowired
	AccountRepository accountRepository;

	@Override
	public LoanResponseDTO getLoanById(Long loanId) {
		
		log.trace("Entered Into getByLoan method");
		log.debug("fetching loanData from the database by loanId:{}", loanId);
		
		Optional<Loan> byId = loanRepository.findById(loanId);
		log.trace("getting data from database");
		Loan loan = byId.get();
		
		if(!byId.isPresent()) {
			log.warn("loan not found with id :{}", loanId);
			throw new LoanNotFoundException("Loan is not found with the provided Id : " + loanId);
			
		}
		LoanResponseDTO loanResponseDTO = new LoanResponseDTO();
		BeanUtils.copyProperties(loan, loanResponseDTO);
		
		loanResponseDTO.setAccountId(loan.getAccount().getAccountId());
		loanResponseDTO.setCustomerId(loan.getCustomer().getCustomerId());
		log.trace("Exiting from getLoanById method");
		return loanResponseDTO;
	}

	@Override
	public List<LoanResponseDTO> getAllLoans() {
		
		log.trace("Entered Into getAllLoans method");
		log.debug("Fetching all the loans feom database");
		List<Loan> allLoans = loanRepository.findAll();
		
		List<LoanResponseDTO> responseList = new ArrayList<LoanResponseDTO>();
		
		for(Loan loan : allLoans) {
			LoanResponseDTO responseDTO = new LoanResponseDTO();
			BeanUtils.copyProperties(loan, responseDTO);
			
			responseDTO.setAccountId(loan.getAccount().getAccountId());
			responseDTO.setCustomerId(loan.getCustomer().getCustomerId());
			responseList.add(responseDTO);
		}
		log.trace("Exiting from getAllLoans method");
		return responseList;
	}

	@Override
	public List<LoanResponseDTO> getLoansByCustomerId(Long customerId) {
		
		log.trace("Entered Into getLoanByCustomerId method" );
		log.debug("fetching customer From database with id:{]", customerId);
		
	Optional<Customer> byId = customerRepository.findById(customerId);
	
	if(!byId.isPresent()) {
		log.warn("no customer found with id :{}", customerId);
		throw new CustomerNotFoundException("No Customer found with the provided CustomerId : " + customerId);
		
	}else {
		
		log.debug("Fetching loansByCustomerId from database");
		List<Loan> loansByCustomerId = loanRepository.findByCustomer_CustomerId(customerId);
		ArrayList<LoanResponseDTO> responseList = new ArrayList<LoanResponseDTO>();
		for(Loan loans : loansByCustomerId) {
			LoanResponseDTO loanResponseDTO = new LoanResponseDTO();
			BeanUtils.copyProperties(loans,loanResponseDTO);
			
			loanResponseDTO.setAccountId(loans.getAccount().getAccountId());
			loanResponseDTO.setCustomerId(loans.getCustomer().getCustomerId());
			
			responseList.add(loanResponseDTO);
		}
		log.trace("Exiting from getLoansByCustomerId method");
		return responseList;
	}
		
}

	@Override
	public LoanResponseDTO approveLoan(LoanApprovalDTO approvalDTO,Long loanId) {
		
		log.trace("Entered Into approveLoan Method");
		log.debug("Fetching the data from database by loanId:{}", loanId);
		
		Optional<Loan> byId = loanRepository.findById(loanId);
		if(!byId.isPresent()) {
			log.warn("Loan not found with loanId : {}", loanId);
			throw new LoanNotFoundException("No Loan Found with the provided Id : " + loanId);
		}else {
			
			Loan loan = byId.get();
			log.info("fetching loan Status");
			LoanStatus loanStatus = loan.getLoanStatus();
			if(loanStatus == LoanStatus.PENDING) {
				
				log.info("Setting loan Status");
				loan.setLoanStatus(approvalDTO.getLoanStatus());
				loan.setApprovedAmount(approvalDTO.getApprovedAmount());
				loan.setIntrestRate(approvalDTO.getInterestRate());
				loan.setAdminRemarks(approvalDTO.getAdminRemarks());
				loan.setReviewedDate(LocalDateTime.now());
				
				Loan savedLoan = loanRepository.save(loan);
				
				log.info("Loan data has been saved into database sucessfully");
				LoanResponseDTO loanResponseDTO = new LoanResponseDTO();
				BeanUtils.copyProperties(savedLoan, loanResponseDTO);
				
				loanResponseDTO.setAccountId(savedLoan.getAccount().getAccountId());
				loanResponseDTO.setCustomerId(savedLoan.getCustomer().getCustomerId());
				
				log.trace("Exiting from approveLoan method");
				return loanResponseDTO;
			}else {
				log.warn("Loan is not Approved");
				throw new LoanIsNotApprovedException("The Applied Loan Is not approved yet ");
			}
		}
	
		
	}

	@Override
	public LoanResponseDTO rejectLoan(Long loanId) {
		
		log.trace("Entered Into rejectLoan method");
		log.debug("Fetching the data from database by loanId:{}", loanId);
		Optional<Loan> byId = loanRepository.findById(loanId);
		
		if(!byId.isPresent()) {
			log.warn("Loan ot found with loanId: {}", loanId);
			throw new LoanNotFoundException("Loan is not found with the provided loanId : " + loanId);
			
		}else {
			Loan loan = byId.get();
			log.info("fetching loan Status");
			LoanStatus loanStatus = loan.getLoanStatus();
			if(loanStatus == LoanStatus.PENDING) {
				
				log.info("Setting loan Status");
				loan.setLoanStatus(loanStatus.REJECTED);
				Loan savedLoan = loanRepository.save(loan);
				
				log.info("Loan data has been saved into database sucessfully");
				LoanResponseDTO loanResponseDTO = new LoanResponseDTO();
				BeanUtils.copyProperties(savedLoan, loanResponseDTO);
				
				log.trace("Exiting from rejectLoan method");
				return loanResponseDTO;
			}else {
				log.warn("Loan is not rejected");
				throw new LoanIsNotRejectedException("Loan cannot be rejected because its current status is: " + loanStatus);
			}
		}
		
	}

	@Override
	public LoanResponseDTO updateLoanStatus(Long loanId, UpdateLoanRequestDTO updateLoanRequestDTO) {
		
		log.trace("Entered Into updateLoanStatus method");
		log.debug("Fetching the data from database by loanId:{}", loanId);

		Optional<Loan> byId = loanRepository.findById(loanId);
		
	
		if(!byId.isPresent()) {
			log.warn("Loan is not found with loanId: {}", loanId);
			throw new LoanNotFoundException("No Loan Is found with the provided id : " + loanId);
		}else {
			
			Loan loan = byId.get();
			BeanUtils.copyProperties(updateLoanRequestDTO, loan);
			
			Loan savedLoan = loanRepository.save(loan);
			LoanResponseDTO responseDTO = new LoanResponseDTO();
			BeanUtils.copyProperties(savedLoan, responseDTO);
			
			responseDTO.setAccountId(savedLoan.getAccount().getAccountId());
			responseDTO.setCustomerId(savedLoan.getCustomer().getCustomerId());
			log.trace("Exiting from updateLoanStatus method");
			return responseDTO;
		
		}
	}

	@Override
	public List<LoanResponseDTO> getLoanByStatus(LoanStatus loanStatus) {
		
		log.trace("Entered Into getLoanByStatus method");
		log.debug("Fetching the data from database by laonStatus:{}", loanStatus);

		List<Loan> byStatus = loanRepository.findByLoanStatus(loanStatus);
		
		if(byStatus == null || byStatus.isEmpty()) {
			log.warn("No Loans Are found with staus : {}", loanStatus);
			throw new LoanNotFoundException("No Loans are Found By the Status : " + loanStatus);
		}else{
			ArrayList<LoanResponseDTO> responseList = new ArrayList<LoanResponseDTO>();
			for(Loan loanStatus1 : byStatus) {
				LoanResponseDTO responseDTO = new LoanResponseDTO();
				BeanUtils.copyProperties(loanStatus1, responseDTO);
				
				responseDTO.setAccountId(loanStatus1.getAccount().getAccountId());
				responseDTO.setCustomerId(loanStatus1.getCustomer().getCustomerId());
				responseList.add(responseDTO);
			}
			log.trace("Exiting from getLoanByStatus method");
			return responseList;
		}
		
	}

	@Override
	public LoanResponseDTO dispurseLoan(Long loanId) {
		
		log.trace("Entered Into dispurseLoan Method");
		log.debug("Fetching the data from database by loanId:{}", loanId);

		Optional<Loan> byId = loanRepository.findById(loanId);
		if (!byId.isPresent()) {
			log.warn("loan not found with id: {}", loanId);
			throw new LoanNotFoundException("No Loan Found with the provided Id : " + loanId);
		} else {
			Loan loan = byId.get();
			log.info("Fetching loanStatus");
			LoanStatus loanStatus = loan.getLoanStatus();
			
			// Check if the loan is approved and ready for disbursement
			if (loanStatus == LoanStatus.APPROVED) {
				
				log.info("Setting loanStatus");
				loan.setLoanStatus(LoanStatus.DISBURSED);
				// or appropriate enum value
				Loan savedLoan = loanRepository.save(loan);
				log.info("Data saved into database Sucessfully");
				
				LoanResponseDTO loanResponseDTO = new LoanResponseDTO();
				BeanUtils.copyProperties(savedLoan, loanResponseDTO);
				
				loanResponseDTO.setAccountId(savedLoan.getAccount().getAccountId());
				loanResponseDTO.setCustomerId(savedLoan.getCustomer().getCustomerId());
				
				log.trace("Exiting from dispurseLoan method");
				return loanResponseDTO;
			} else {
				log.warn("Loan must br approved before dispursed");
				throw new LoanIsNotApprovedException("The loan must be approved before it can be disbursed.");
			}
		}
	
	}

	@Override
	public LoanResponseDTO applayLoan(LoanApplicationRequestDTO applicationRequestDTO, Long customerId) {
		
		log.trace("Entered Into applayLoan method");
		log.debug("Fetching the data from database by customerId:{}", customerId);

		Optional<Customer> byId = customerRepository.findById(customerId);
		if(!byId.isPresent()) {
			log.warn("Customer not found with id :{}", customerId);
			throw new CustomerNotFoundException("Customer Not Found with Provided Id : " + customerId);
		}else {
			 Customer customer = byId.get();
			 Loan loan = new Loan();
			 BeanUtils.copyProperties(applicationRequestDTO, loan);
			 
			 log.info("Setting Loan Status");
			 loan.setLoanStatus(LoanStatus.PENDING);
			 loan.setRequestedAmount(applicationRequestDTO.getRequestedAmount());
			 loan.setTenureMonths(applicationRequestDTO.getTenureMonths());
			 loan.setPurpose(applicationRequestDTO.getPurpose());
			 loan.setAppliedDate(LocalDateTime.now());
			 loan.setCustomer(customer);
			
			 Account account = accountRepository.findById(applicationRequestDTO.getAccountId())
					    .orElseThrow(() -> new RuntimeException("Account not found"));
			 loan.setAccount(account);
			 
			 Loan savedLoan = loanRepository.save(loan);
			 log.info("Data Saved into database sucessfully");
			 LoanResponseDTO loanResponseDTO = new LoanResponseDTO();
			 BeanUtils.copyProperties(savedLoan, loanResponseDTO);
			 
			 loanResponseDTO.setAccountId(savedLoan.getAccount().getAccountId());
			 loanResponseDTO.setCustomerId(savedLoan.getCustomer().getCustomerId());
			
			 
			log.trace("Exiting from applayLoan method");
			 return loanResponseDTO;
		}
		
	}

}
