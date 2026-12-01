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

import com.banking.dao.CustomerRepository;
import com.banking.dto.CustomerResponseDTO;
import com.banking.dto.RegisterRequestDTO;
import com.banking.dto.UpdateCustomerRequestDTO;
import com.banking.enums.CustomerStatus;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.CustomerStatusFoundException;
import com.banking.model.Customer;
import com.banking.service.CustomerService;
@Service
public class customerServiceImpl implements CustomerService{
	
	private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
	
	@Autowired
	CustomerRepository customerRepository;

	@Override
	public CustomerResponseDTO registerCustomer(RegisterRequestDTO registerRequestDTO) {
		
		log.trace("Entered into register customer method");
		log.debug("Create CustomerMethod in CustomerService ");
		
		Customer customer = new Customer();
		
		log.trace("Started copying registerRequestDTO into Customer Object");
		customer.setFirstName(registerRequestDTO.getFirstName());
		customer.setLastName(registerRequestDTO.getLastName());;
		customer.setEmail(registerRequestDTO.getEmail());
		customer.setMobileNumber(registerRequestDTO.getMobileNumber());
		customer.setPassword(registerRequestDTO.getPassword());
		customer.setDateOfBirth(registerRequestDTO.getDateOfBirth());
		customer.setGender(registerRequestDTO.getGender());
		customer.setAddress(registerRequestDTO.getAddress());
		customer.setCity(registerRequestDTO.getCity());
		customer.setState(registerRequestDTO.getState());
		customer.setAadharNumber(registerRequestDTO.getAadharNumber());
		customer.setPanNumber(registerRequestDTO.getPanNumber());
		customer.setRole(registerRequestDTO.getRole());
		customer.setStatus(CustomerStatus.ACTIVE);
		customer.setPinCode(registerRequestDTO.getPinCode());
		
		customer.setCreatedAt(LocalDateTime.now());
		customer.setUpdatedAt(LocalDateTime.now());
	
		
		Customer savedCustomers = customerRepository.save(customer);
		log.info("Sucessfully registered Customer With customerId : {}", savedCustomers.getCustomerId());
		
		CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO();
		
		BeanUtils.copyProperties(savedCustomers, customerResponseDTO);
			
		log.trace("Exiting from registerCustomer Method");
		return customerResponseDTO;
	}

	@Override
	public CustomerResponseDTO getCustomerById(Long customerId) {
		
		log.trace("Entered into getCustomerById Method");
		log.debug("Fetching customer from database with customerId : {}", customerId );
		
		Customer customer = customerRepository.findById(customerId)	
				.orElseThrow(() -> {
					log.warn("Customer Not found with customerId : {}", customerId);
					return new CustomerNotFoundException("No Customer not found with provided id : " + customerId);
				});
		
		log.info("Sucessfully Retrived Customer from database with customerId");
		CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO();
		
		BeanUtils.copyProperties(customer, customerResponseDTO);
		
		log.trace("Exiting from getCustomerMethod");
		return customerResponseDTO;
	}

	@Override
	public CustomerResponseDTO getCustomerByEmail(String email) {
		log.trace("Entered into getCustomerByEmail Method");
		log.debug("Fetching Customer From database with email :{}", email);
		
		Optional<Customer> customerByEmail = customerRepository.findByEmail(email);
		
		if(customerByEmail != null && !customerByEmail.isEmpty()) {
			
				log.info("customer found sucessfully by email");
				CustomerResponseDTO responseDTO = new CustomerResponseDTO();
				BeanUtils.copyProperties(customerByEmail.get(), responseDTO);
				
				log.trace("Exiting from getCustomerByEmail method");
				return responseDTO;
			}
			
		else {
			log.warn("Customer not found by email : {}", email);
			throw new CustomerNotFoundException("No Customer Has been found with the email you Provided : " + email);
		
		}
		
	}

	@Override
	public List<CustomerResponseDTO> getAllCustomers() {
		
		log.trace("Entered into getAllCustomers Method");
		log.debug("Retriving all the customers from database");
		
		List<Customer> allCustomers = customerRepository.findAll();
		
		List<CustomerResponseDTO> responseList = new ArrayList<CustomerResponseDTO>();
		
		for(Customer customer : allCustomers) {
			
			CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO();
			
			BeanUtils.copyProperties(customer, customerResponseDTO);
			
			responseList.add(customerResponseDTO);
		}
		
		log.trace("Exiting from getAllCustomers Method");
		return responseList;
	}


	@Override
	public CustomerResponseDTO blockCustomer(Long customerId) {
		
		log.trace("Entered into blockCustomer Method");
		log.debug("Fetching customers by customerId from database");
		
		Optional<Customer> byId = customerRepository.findById(customerId);
		
		if(byId.isPresent()) {
			Customer customer = byId.get();
			CustomerStatus customerStatus = customer.getStatus();
			if(customerStatus.equals(CustomerStatus.BLOCKED)) {
				
				log.warn("the status of the customer is blocked already");
				throw new CustomerStatusFoundException("The Status Of the customer is already in blocked Stage");
				
			}else {
				log.info("setting customer status into");
				customer.setStatus(CustomerStatus.BLOCKED);
			}
			
		}else {
			
			log.warn("No customer found with customerId: {}", customerId);
			throw new CustomerNotFoundException("Customer Not found with the provided Id :" + customerId);
		}
		Customer savedCustomer = customerRepository.save(byId.get());
		CustomerResponseDTO responseDTO = new CustomerResponseDTO();
		BeanUtils.copyProperties(savedCustomer, responseDTO);
		
		log.trace("Exiting from blockCustomer Method");
		return responseDTO ;
	}

	@Override
	public CustomerResponseDTO unBlockCustomer(Long customerId) {
		log.trace("Entered Into unBlockCustomer method");
		log.debug("Fetching customer from database with customerId : {}", customerId);
		
		Optional<Customer> byId = customerRepository.findById(customerId);
	
		if(byId.isPresent()) {
			Customer customer = byId.get();
			CustomerStatus customerStatus =  customer.getStatus();
			if(customerStatus.equals(customerStatus.ACTIVE)) {
				
				log.warn("the status of the customer is already in active");
				throw new CustomerStatusFoundException("The Status of the customer is Already in Active");
			}else {
				
				log.info("Setting customerStatus");
				customer.setStatus(customerStatus.ACTIVE);
			}
		}else {
			
			log.warn("Customer not found with id : {}", customerId);
			throw new CustomerNotFoundException("Customer not found with the provided Id :" + customerId);
		}
		Customer savedCustomer = customerRepository.save(byId.get());
		CustomerResponseDTO responseDTO = new CustomerResponseDTO();
		BeanUtils.copyProperties(savedCustomer, responseDTO);
		
		log.trace("Exiting from unBlockMethod method");
		return responseDTO;
	}

	@Override
	public CustomerResponseDTO updateCustomer(Long customerId, UpdateCustomerRequestDTO customerRequestDTO) {
		
		log.trace("Entered int updateCustomer method");
		log.debug("fetching customer data from the database with customerId :{}", customerId);
		
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> {
					log.warn("Customer not found with  provided id : {}", customerId);
				    return new CustomerNotFoundException("No Customer have been found with provided Id : " + customerId);
				});
		
		BeanUtils.copyProperties(customerRequestDTO, customer);
			
		log.info("saved customer into dtabase");
		  Customer updatedCustomer = customerRepository.save(customer);

		    CustomerResponseDTO responseDTO = new CustomerResponseDTO();

		    BeanUtils.copyProperties(updatedCustomer, responseDTO);
		
		    log.trace("Exiting from updateCustomer method");
		return responseDTO;
	}

	@Override
	public String deleteCustomer(Long customerId) {
		
		log.info("Entered int deleteCustomer method");
		log.debug("Fetchind cuatomer data from database with id :{}", customerId);
		
		if(!customerRepository.existsById(customerId)) {
			
			log.warn("Customer not found with id :{}", customerId);
			throw new CustomerNotFoundException("Customer Not Found with the given Id : " + customerId);
		}else {
			customerRepository.deleteById(customerId);
			
			log.trace("customer deleted sucessfully from database");
			return "Customer with id : " + customerId + " have been deleted Sucessfully..!! ";
		}
	}

	@Override
	public CustomerResponseDTO getBlockedCustomerById(Long customerId) {
		
		log.trace("Entered into getBlockedCustomerById method");
		log.debug("Fetchind cuatomer data from database with id :{}", customerId);
		
		if(!customerRepository.existsById(customerId)){
			
			log.warn("Customer not found with id :{}", customerId);
			throw new CustomerNotFoundException("Customer Not Found with the given Id : " + customerId);
		}else {
			Customer byId = customerRepository.findById(customerId).get();
			if(byId.getStatus() != CustomerStatus.BLOCKED) {
				
				log.warn("customer is notBlocked with id:{}", customerId);
				throw new CustomerStatusFoundException("Customer Account is Not Blocked ");
			}else {
				
			CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO();
			BeanUtils.copyProperties(byId, customerResponseDTO);
			
		log.trace("Exiting from getBlockedByCustomerId method");
		return customerResponseDTO ;
		}
		}
	}

	@Override
	public List<CustomerResponseDTO> getAllBlockedCustomers() {

	    log.trace("Entered into method getAllBlockedCustomers");
	    log.debug("Fetching customer from database");

	    List<Customer> allCustomers = customerRepository.findAll();

	    List<CustomerResponseDTO> responseList = new ArrayList<>();

	    for (Customer customer : allCustomers) {

	        if (customer.getStatus() == CustomerStatus.BLOCKED) {

	            CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO();

	            BeanUtils.copyProperties(customer, customerResponseDTO);

	            responseList.add(customerResponseDTO);
	        }
	    }

	    log.trace("Exiting from getAllBlockedCustomers method");

	    return responseList;
	}

}
