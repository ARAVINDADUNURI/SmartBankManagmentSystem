package com.banking.serviceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.banking.dao.AccountRepository;
import com.banking.dao.CustomerRepository;
import com.banking.dao.TransactionRepository;
import com.banking.dto.TransactionRequestDTO;
import com.banking.dto.TransactionResponseDTO;
import com.banking.enums.FraudStatus;
import com.banking.enums.TransactionStatus;
import com.banking.exceptions.AccountNotFoundException;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.TransactionsNotFoundException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transactions;
import com.banking.service.TransactionService;

@Service
public class TransactionServiceImpl implements TransactionService {
	
	private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
	
	@Autowired
	TransactionRepository transactionRepository;
	
	@Autowired
	AccountRepository accountRepository;
	
	@Autowired
	CustomerRepository customerRepository;


@Override
public TransactionResponseDTO createTransaction(
        TransactionRequestDTO transactionRequestDTO) {

    log.trace("Entered createTransaction method");

    log.info("Fetching sender and receiver accounts");

    Account sender = accountRepository.findById(
            transactionRequestDTO.getSenderAccountId())
            .orElseThrow(() ->
                new RuntimeException("Sender Account Not Found"));

    Account receiver = accountRepository.findById(
            transactionRequestDTO.getReceiverAccountId())
            .orElseThrow(() ->
                new RuntimeException("Receiver Account Not Found"));

    log.debug("Creating transaction object");

    Transactions transaction = new Transactions();

    transaction.setSenderAccount(sender);
    transaction.setReciverAccount(receiver);
    transaction.setAmount(transactionRequestDTO.getAmount());
    transaction.setTransactionType(transactionRequestDTO.getTransactionType());
    transaction.setDescription(transactionRequestDTO.getDescription());

    transaction.setTransactionStatus(TransactionStatus.SUCCESS);
    transaction.setTransactionReference("TXN" + System.currentTimeMillis());
    transaction.setTransactionDate(LocalDateTime.now());
    transaction.setFraudStatus(FraudStatus.NORMAL);

    log.info("Saving transaction into database");

    Transactions savedTransactions = transactionRepository.save(transaction);

    TransactionResponseDTO responseDTO = new TransactionResponseDTO();
    
    responseDTO.setTransactionStatus(transaction.getTransactionStatus());
    responseDTO.setFraudStatus(transaction.getFraudStatus());
    
     BeanUtils.copyProperties(savedTransactions, responseDTO);
     
     
     responseDTO.setSenderAccountNumber(savedTransactions.getSenderAccount().getAccountNumber());
     responseDTO.setReciverAccountNumber(savedTransactions.getReciverAccount().getAccountNumber());

    log.trace("Exiting createTransaction method");

    return responseDTO;
}


	@Override
	public TransactionResponseDTO getTransactionById(Long transactionId) {
		
		log.trace("Entered getTransactionById method");
		log.debug("Fetching the transaction data from database");
		
		Transactions transactionsById = transactionRepository.findById(transactionId)
				.orElseThrow(() -> {
				log.warn("No ttansaction found with transaction id :{}", transactionId);	
				return new TransactionsNotFoundException("No Transactions have been found with the provided Id : " + transactionId);
				});
				
			TransactionResponseDTO responseDTO = new TransactionResponseDTO();
			
			BeanUtils.copyProperties(transactionsById, responseDTO);
		
			responseDTO.setSenderAccountNumber(transactionsById.getSenderAccount().getAccountNumber());
			responseDTO.setReciverAccountNumber(transactionsById.getReciverAccount().getAccountNumber());
			
			log.trace("Exiting getTransactionById method");
			return responseDTO;
		
	}

	@Override
	public List<TransactionResponseDTO> getAllTransactions() {
		
		log.trace("Entering getAllTransactions method" );
		log.debug("fetching all the transactions from database");
		
		List<Transactions> allTransactions = transactionRepository.findAll();
		
		ArrayList<TransactionResponseDTO> responseList = new ArrayList<TransactionResponseDTO>();
		for(Transactions transactions : allTransactions) {
			TransactionResponseDTO responseDTO = new TransactionResponseDTO();
			BeanUtils.copyProperties(transactions, responseDTO);
			
			responseDTO.setSenderAccountNumber(transactions.getSenderAccount().getAccountNumber());
			responseDTO.setReciverAccountNumber(transactions.getReciverAccount().getAccountNumber());
			
			log.info("Copying data into list");
			responseList.add(responseDTO);
		}
		log.trace("Exiting getAllTransactions method");
		return responseList;
	}

	@Override
	public List<TransactionResponseDTO> getTranctionsByAccountId(Long accountId) {
		
		log.trace("Entered getTranctionsByAccountId method");
		log.debug("Fetching the data from the data base");
		
		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> {
				log.warn("No account found: {}", accountId);
				return new AccountNotFoundException("No Accounts Have been Found with provided account Id : " + accountId);
				});
		
		ArrayList<TransactionResponseDTO> responseList = new ArrayList<TransactionResponseDTO>();
		
		List<Transactions> transactions = account.getRecivedTransaction();
		if(transactions.isEmpty()) {
			
			log.warn("No transaction found");
			throw new TransactionsNotFoundException("No transactions have been found for this account : " + accountId);
		}
		
		for(Transactions transaction : transactions) {
			TransactionResponseDTO responseDTO = new TransactionResponseDTO();
			BeanUtils.copyProperties(transaction, responseDTO);
			responseList.add(responseDTO);
			
			responseDTO.setSenderAccountNumber(transaction.getSenderAccount().getAccountNumber());
			responseDTO.setReciverAccountNumber(transaction.getSenderAccount().getAccountNumber());
			
		}
		log.trace("Exiting getTranctionsByAccountId method");
		return responseList;

		
	}

	@Override
	public List<TransactionResponseDTO> getTransactionsByCustomerId(Long customerId) {
		
		log.trace("Entered getTransactionsByCustomerId method");
		log.debug("Fetching customer data from the database");
		
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() ->{
				log.warn("Customer not found :{}", customerId);	
				return new CustomerNotFoundException("No Customer have been found with the provided customerId : " + customerId);
				});
		ArrayList<TransactionResponseDTO> responseList = new ArrayList<TransactionResponseDTO>();
		
		log.info("Fetching customer accounts");
		List<Account> accountsList = customer.getAccounts();
		
		for(Account list : accountsList) {
				
			log.info("Fetching recived and sent transactions");
			List<Transactions> recivedTransaction = list.getRecivedTransaction();
			List<Transactions> sentTransactions = list.getSentTransactions();
			
			
			log.info("Account Number: {}", list.getAccountNumber());
			log.info("Received Transactions Count: {}", recivedTransaction.size());
			log.info("Sent Transactions Count: {}", sentTransactions.size());
			
			for(Transactions transactionsRecived : recivedTransaction) {
					TransactionResponseDTO responseDTO = new TransactionResponseDTO();
					BeanUtils.copyProperties(transactionsRecived, responseDTO);
					responseList.add(responseDTO);
				}
			for(Transactions transactionsSent : sentTransactions) {
				TransactionResponseDTO responseDTO = new TransactionResponseDTO();
				BeanUtils.copyProperties(transactionsSent, responseDTO);
				responseList.add(responseDTO);
				
				responseDTO.setSenderAccountNumber(transactionsSent.getSenderAccount().getAccountNumber());
				responseDTO.setReciverAccountNumber(transactionsSent.getReciverAccount().getAccountNumber());

			}
			if(accountsList.isEmpty()) {
				log.warn("No transactions found");
				throw new TransactionsNotFoundException("No Transactions are found for this account with provided customerId : " + customerId);
				
			}
			
		}
		
		log.warn("Exiting getTransactionsByCustomerId method");
		return responseList;
	}


	

	@Override
	public List<TransactionResponseDTO> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
		
		log.trace("Entered getTransactionsByDateRange method");
		log.debug("Fetching transaction data By date range from database");
		
		List<Transactions> transactionsByDateRange = transactionRepository.findByTransactionDateBetween(startDate, endDate);
		ArrayList<TransactionResponseDTO> responseList = new ArrayList<TransactionResponseDTO>();
		
		if(transactionsByDateRange.isEmpty()) {
			log.warn("Transactions not found");
			throw new TransactionsNotFoundException("No Transactions Have been Found with the provided start&end dates : " + startDate + endDate);
		}
		
		for(Transactions transactions : transactionsByDateRange) {
			
			TransactionResponseDTO responseDTO = new TransactionResponseDTO();
			BeanUtils.copyProperties(transactions, responseDTO);
			
			responseDTO.setSenderAccountNumber(transactions.getSenderAccount().getAccountNumber());
			responseDTO.setReciverAccountNumber(transactions.getReciverAccount().getAccountNumber());
			
			log.info("copying the data into the list");
			responseList.add(responseDTO);
		}
		log.trace("Exiting getTransactionsByDateRange method");
		return responseList;
	}

	@Override
	public List<TransactionResponseDTO> getTransactionsByTransactionStatus(TransactionStatus transactionStatus) {
		
		log.trace("Entered getTransactionsByTransactionStatus method");
		log.debug("Fetching the data from database");
		
		List<Transactions> transactionsByTransactionStatus = transactionRepository.findTransactionsByTransactionStatus(transactionStatus);
		ArrayList<TransactionResponseDTO> responseList = new ArrayList<TransactionResponseDTO>();
		if(transactionsByTransactionStatus.isEmpty()) {
			
			log.warn("Transactions not found byTransactionStatus: {}", transactionStatus);
			throw new TransactionsNotFoundException("No Transactions have been found with the provided transactionStatus : " + transactionStatus);
		}
		
		for(Transactions transactions : transactionsByTransactionStatus) {
			
			TransactionResponseDTO responseDTO = new TransactionResponseDTO();
			BeanUtils.copyProperties(transactions, responseDTO);
			responseDTO.setSenderAccountNumber(transactions.getSenderAccount().getAccountNumber());
			responseDTO.setReciverAccountNumber(transactions.getReciverAccount().getAccountNumber());
			
			log.info("copying the data into list");
			responseList.add(responseDTO);
		}
		
		log.trace("Exiting getTransactionsByTransactionStatus methood");
		return responseList;
	}

}
