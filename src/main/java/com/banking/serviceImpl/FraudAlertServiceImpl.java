package com.banking.serviceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.banking.dao.CustomerRepository;
import com.banking.dao.FraudAlertRepository;
import com.banking.dao.TransactionRepository;
import com.banking.dto.FraudAlertRequestDTO;
import com.banking.dto.FraudAlertResponseDTO;
import com.banking.enums.AlertStatus;
import com.banking.enums.RiskLevel;
import com.banking.exceptions.FraudAlertNotFoundException;
import com.banking.model.Customer;
import com.banking.model.FraudAlert;
import com.banking.model.Transactions;
import com.banking.service.AccountService;
import com.banking.service.FraudAlertService;

@Service
public class FraudAlertServiceImpl implements FraudAlertService{
	
	private static final org.slf4j.Logger log = LoggerFactory.getLogger(FraudAlertService.class);
	
	@Autowired
	FraudAlertRepository fraudAlertRepository;
	
	@Autowired
	CustomerRepository customerRepository;
	
	@Autowired
	TransactionRepository transactionRepository;
	
	@Override
public FraudAlertResponseDTO createFraudAlert(FraudAlertRequestDTO alertRequestDTO) {
		
	log.trace("Entered Into createFraudAlertMethod");
	log.debug("Create fraudAlert Object");

	// 1. Create FraudAlert Entity
	    FraudAlert fraudAlert = new FraudAlert();

	    // 2. Set basic fields
	    fraudAlert.setReason(alertRequestDTO.getReason());
	    fraudAlert.setRiskLevel(alertRequestDTO.getRiskLevel());

	    // 3. Set detected time
	    fraudAlert.setDetectedAt(LocalDateTime.now());

	    // 4. Set initial values
	    fraudAlert.setAdminRemarks(null);
	    fraudAlert.setResolvedAt(null);

	    // 5. Fetch Transaction
	    Transactions transaction = transactionRepository
	            .findById(alertRequestDTO.getTransactionId())
	            .orElseThrow(() ->
	                    new RuntimeException("Transaction not found"));

	    fraudAlert.setTransaction(transaction);

	    // 6. Fetch Customer
	    Customer customer = customerRepository
	            .findById(alertRequestDTO.getCustomerId())
	            .orElseThrow(() ->
	                    new RuntimeException("Customer not found"));

	    fraudAlert.setCustomer(customer);

	    // 7. Save FraudAlert
	    log.info("Saving FraudAlert into database");

	    FraudAlert savedAlert = fraudAlertRepository.save(fraudAlert);

	    // 8. Create Response DTO
	    FraudAlertResponseDTO responseDTO = new FraudAlertResponseDTO();

	    responseDTO.setAlertId(savedAlert.getAlertId());
	    responseDTO.setReason(savedAlert.getReason());
	    responseDTO.setRiskLevel(savedAlert.getRiskLevel());
	    responseDTO.setDetectedAt(savedAlert.getDetectedAt());
	    responseDTO.setAdminRemarks(savedAlert.getAdminRemarks());
	    responseDTO.setResolvedAt(savedAlert.getResolvedAt());

	    responseDTO.setTransactionId(savedAlert.getTransaction().getTransactionId());

	    responseDTO.setCustomerId(savedAlert.getCustomer().getCustomerId());

	    responseDTO.setCustomerName(savedAlert.getCustomer().getFirstName() + savedAlert.getCustomer().getLastName());

	    log.info("FraudAlert created successfully");

	    log.trace("Exiting from createFraudAlert method");

	    return responseDTO;
	}
	
	@Override
	public FraudAlertResponseDTO getFraudAlertById(Long alertId) {
		
		log.trace("Entered into getFraudAlertById method");
		log.debug("Fetching fraudAlerts from database byalertId;{}", alertId);
		
		Optional<FraudAlert> byId = fraudAlertRepository.findById(alertId);
		FraudAlert alert = byId.get();
		if(!byId.isPresent()) {
			
			log.warn("Fraud alert not found with id:{}", alertId);
			throw new FraudAlertNotFoundException("Fraud Alert is Not Found With the Provided alertId : " + alertId);
		}
		
		
		FraudAlertResponseDTO alertResponseDTO = new FraudAlertResponseDTO();
		BeanUtils.copyProperties(alert, alertResponseDTO);
		
		alertResponseDTO.setTransactionId(alert.getTransaction().getTransactionId());
		alertResponseDTO.setCustomerId(alert.getCustomer().getCustomerId());
		alertResponseDTO.setCustomerName(alert.getCustomer().getFirstName() + alert.getCustomer().getLastName());
		
		log.trace("Exiting from getFraudAlertById method");
		return alertResponseDTO;
	}

	@Override
	public List<FraudAlertResponseDTO> getAllFraudAlerts() {
		
		log.trace("Entered into getAllFraudAlerts method");
		log.debug("Fetching the All alerts from the database");
		
		List<FraudAlert> allAlerts = fraudAlertRepository.findAll();
		ArrayList<FraudAlertResponseDTO> arrayList = new ArrayList<FraudAlertResponseDTO>();
		
		for(FraudAlert alert : allAlerts) {
			FraudAlertResponseDTO alertResponseDTO = new FraudAlertResponseDTO();
			BeanUtils.copyProperties(alert, alertResponseDTO);
			arrayList.add(alertResponseDTO);
			
			alertResponseDTO.setTransactionId(alert.getTransaction().getTransactionId());
			alertResponseDTO.setCustomerId(alert.getCustomer().getCustomerId());
			alertResponseDTO.setCustomerName(alert.getCustomer().getFirstName() + alert.getCustomer().getLastName());
			
		}
		
		log.trace("Exiting getAllFrudAlerts method");
		return arrayList;
	}

	@Override
	public List<FraudAlertResponseDTO> getAlertsByRiskLevel(RiskLevel riskLevel) {
		
		log.trace("Entered into getAlertsByRiskLevel method");
		log.debug("fetching the data from database with riskLevel:{}", riskLevel);
		
		List<FraudAlert> byRiskLevel = fraudAlertRepository.findByRiskLevel(riskLevel);
		ArrayList<FraudAlertResponseDTO> responseList = new ArrayList<FraudAlertResponseDTO>();
		for(FraudAlert fraudAlert : byRiskLevel) {
			
			FraudAlertResponseDTO alertResponseDTO = new FraudAlertResponseDTO();
			BeanUtils.copyProperties(fraudAlert, alertResponseDTO);
			responseList.add(alertResponseDTO);
			
			alertResponseDTO.setTransactionId(fraudAlert.getTransaction().getTransactionId());
			alertResponseDTO.setCustomerId(fraudAlert.getCustomer().getCustomerId());
			alertResponseDTO.setCustomerName(fraudAlert.getCustomer().getFirstName() + fraudAlert.getCustomer().getLastName());
		}
		log.trace("Exiting from getAlertsByRiskLevel method");
		return responseList;
	}

	
	
public FraudAlertResponseDTO resolveFraurdAlert(Long alertId) {
	
	log.trace("Entered into method resolveFraudAlert method");
	log.debug("Fetching data from database with alertId : {}", alertId);
    // 1. Find the alert by ID
    Optional<FraudAlert> optionalAlert = fraudAlertRepository.findById(alertId);
    
    if (optionalAlert.isPresent()) {
        FraudAlert alert = optionalAlert.get();
        
        // 2. Update the status (assuming a setStatus method exists in your model)
        log.info("Setting alert Status");
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());
        alert.setAdminRemarks("Okay some what impact");
        
        // 3. Save the updated alert
        log.info("Saving into database");
        FraudAlert updatedAlert = fraudAlertRepository.save(alert);
        
        // 4. Convert to DTO and return
        FraudAlertResponseDTO responseDTO = new FraudAlertResponseDTO();
        BeanUtils.copyProperties(updatedAlert, responseDTO);
        
        responseDTO.setTransactionId(updatedAlert.getTransaction().getTransactionId());
		responseDTO.setCustomerId(updatedAlert.getCustomer().getCustomerId());
		responseDTO.setCustomerName(updatedAlert.getCustomer().getFirstName() + updatedAlert.getCustomer().getLastName());
		responseDTO.setAdminRemarks(alert.getAdminRemarks());
		responseDTO.setResolvedAt(alert.getResolvedAt());
		
        
        log.trace("Exiting resolveFraudAlertMethod");
        return responseDTO;
    }else {
    	
    	log.warn("No fraud alert is found with id : {}", alertId);
    	throw new FraudAlertNotFoundException("Fraud Alert is not found with the provided Id :" + alertId);
    }
    
    
}

 
	}

