package com.banking.serviceImpl;

import java.math.BigDecimal;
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
import com.banking.dao.SavingsRepository;
import com.banking.dto.SavingsRequestDTO;
import com.banking.dto.SavingsResponseDTO;
import com.banking.enums.GoalStatus;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.InsufficientBalanceException;
import com.banking.exceptions.NoSavingsAccountFoundException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Savings;
import com.banking.service.SavingsService;

@Service
public class SavingsServiceImpl implements SavingsService {
	
	public static final Logger log = LoggerFactory.getLogger(SavingsService.class);
	
	@Autowired
	SavingsRepository savingsRepository;
	
	@Autowired
	CustomerRepository customerRepository;
	
	@Autowired
	AccountRepository accountRepository;

	@Override
	public SavingsResponseDTO createSavingsAccount(SavingsRequestDTO savingsRequestDTO) {
		log.trace("Entered into the CreateSavingsAcount Method");
		log.trace("creating new savings object");
		Savings savings = new Savings();
		Customer customer = customerRepository.findById(savingsRequestDTO.getCustomerId())
		        .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));
		savings.setCustomer(customer);	
		
		log.debug("retriving details from savingsRequestDTO");
		savings.setGoalName(savingsRequestDTO.getGoalName());
		savings.setCurrentAmount(savingsRequestDTO.getCurrentAmount());
		savings.setTargetedAmount(savingsRequestDTO.getTargetedAmount());
		savings.setTargetedDate(savingsRequestDTO.getTargetedDate());
		savings.setGoalStatus(GoalStatus.ACTIVE);
		savings.setCreatedAt(LocalDateTime.now());
		savings.setUpdatedAt(LocalDateTime.now());
		
		log.trace("Saving the data into the database");
		Savings savedAccounts = savingsRepository.save(savings);
		
		SavingsResponseDTO savingsResponseDTO = new SavingsResponseDTO();
		BeanUtils.copyProperties(savedAccounts, savingsResponseDTO);
		
//		savedAccounts.setStatus(savedAccounts.getStatus());
		
		savingsResponseDTO.setCustomerId(savedAccounts.getCustomer().getCustomerId());
		
		log.trace("Exiting from the createSavingsAccount method");
		return savingsResponseDTO;
	}

	@Override
	public SavingsResponseDTO getSavingsByGoalId(Long goalId) {
		
		log.trace("Entered getSavingsByAccountId method");
		log.debug("Fetching data from database");
		
		Savings savings = savingsRepository.findById(goalId)
				.orElseThrow(() -> new NoSavingsAccountFoundException("No Savings account have benn found with the provided gaolId : " + goalId));
//		if(!byId.isPresent()) {
//			log.warn("Savings Account not found with id :{]", goalId);
//			throw new NoSavingsAccountFoundException("No Savings account have benn found with the provided gaolId : " + goalId);
//		}else {
			
//			Savings savings = byId.get();
			savings.setGoalId(goalId);
			
			SavingsResponseDTO responseDTO = new SavingsResponseDTO();
			BeanUtils.copyProperties(savings, responseDTO);
			responseDTO.setCustomerId(savings.getCustomer().getCustomerId());
			
			log.trace("Exiting getSavingsByAccountId method");
			return responseDTO;
		
	
	}

	@Override
	public List<SavingsResponseDTO> getAllSavingsAccount() {
	
	log.trace("Entered into getAllSavingsAccounts method");
	log.debug("Fetching sll the accounts from the database");
	
	List<Savings> allSavingsAccounts = savingsRepository.findAll();
	
	ArrayList<SavingsResponseDTO> responseList = new ArrayList<SavingsResponseDTO>();
	for(Savings savingsAccounts : allSavingsAccounts) {
		
		SavingsResponseDTO responseDTO = new SavingsResponseDTO();
		
		BeanUtils.copyProperties(savingsAccounts, responseDTO);
		responseDTO.setCustomerId(savingsAccounts.getCustomer().getCustomerId());
		responseList.add(responseDTO);
	}
		log.trace("Exiting from the getAllSavingsAccounts Method");
		return responseList;
	}

	
	@Override
	public SavingsResponseDTO getSavingsAccountByCustomerId(Long customerId) {
		
		log.trace("Entered into getSavingsAccountByCustomerId methpod");
		log.debug("fetching customer data from the database");
		
		Customer customer = customerRepository.findById(customerId).orElseThrow(() -> {
		log.warn("Customer not found with the customer id:{}", customerId);
		return new CustomerNotFoundException("No customer record have been found with the provided CustomerId : " + customerId);
		});
		
//		if(!byId.isPresent()) {
//			throw new CustomerNotFoundException("No customer record have been found with the provided CustomerId : " + customerId);
//		}
//			Customer customer = byId;
		log.trace("Getting customerSavings");
		Savings savings = customer.getSavings();
		

		if(savings == null) {
		log.warn("No accounts have been found with customerId:{}", customerId);
		throw new NoSavingsAccountFoundException("No Savings account have been found with the provided Customer Id : " + customerId);
			}else {
				savings.setCustomer(customer);
				SavingsResponseDTO responseDTO = new SavingsResponseDTO();
				BeanUtils.copyProperties(savings, responseDTO);
				responseDTO.setCustomerId(savings.getCustomer().getCustomerId());
				log.trace("Exiting from getSavingsAccountByCustomerId method");
				return responseDTO;
			}
		
	}

	
	@Override
	public SavingsResponseDTO depositAmount(Long accountId, BigDecimal amount) {
		
		log.trace("Entering into the depositAmount method");
		log.debug("Fetching the data from the database");
		
		Savings savings = savingsRepository.findByAccount_AccountId(accountId)
				.orElseThrow(() -> {
				log.warn("No savings account found with accountId:{}",accountId );	
				return new NoSavingsAccountFoundException("No Savings account found with the provided account ID: " + accountId);
				});
		
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			log.warn("Deposit Amount must be greater than 0");
			throw new IllegalArgumentException("Deposit amount must be greater than zero");
		}
		
		BigDecimal currentAmount = savings.getCurrentAmount() != null ? savings.getCurrentAmount() : BigDecimal.ZERO;
		savings.setCurrentAmount(currentAmount.add(amount));
		
		log.info("saving the updated data into the database");
		Savings updatedSavings = savingsRepository.save(savings);
		
		SavingsResponseDTO responseDTO = new SavingsResponseDTO();
		BeanUtils.copyProperties(updatedSavings, responseDTO);
		responseDTO.setCustomerId(updatedSavings.getCustomer().getCustomerId());
		
		log.trace("Exiting depositAmountmrthod");
		return responseDTO;
	}


	@Override
	public SavingsResponseDTO withDrawAmount(Long accountId, BigDecimal amount) {
		
		log.trace("Entered into the withDrawAmount method");
		log.debug("frtching the data from the database");
		
		Savings savings = savingsRepository.findByAccount_AccountId(accountId)
				.orElseThrow(() ->{
				log.warn("savings account not found with accountId:{}", accountId);	
				return new NoSavingsAccountFoundException("No Savings account found with the provided Id : " + accountId);
				});
		
		if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 ) {
			log.warn("withdraw amount greater than 0");
			throw new IllegalArgumentException("WithDraw amount must be greater tha Zero ");
			
		}
		log.info("Comparing the data With null");
		BigDecimal currentAmount =   savings.getCurrentAmount() != null ? savings.getCurrentAmount() : BigDecimal.ZERO;
		int compareTo = amount.compareTo(currentAmount);
		if(compareTo == 1) {
			log.warn("InsufficientBalance");
			throw new  InsufficientBalanceException("No Sufficient balance is found");
			
		}
		savings.setCurrentAmount(currentAmount.subtract(amount));
		
		log.info("Saving the updated data into the database");
		Savings updatedSavings = savingsRepository.save(savings);
		
		SavingsResponseDTO responseDTO = new SavingsResponseDTO();
		responseDTO.setCustomerId(updatedSavings.getCustomer().getCustomerId());
		BeanUtils.copyProperties(updatedSavings, responseDTO);
		
		log.trace("Exiting withDrawAmount method");
		return responseDTO;
	}

}
