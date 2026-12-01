package com.banking.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.CustomerRepository;
import com.banking.dto.CustomerResponseDTO;
import com.banking.dto.RegisterRequestDTO;
import com.banking.dto.UpdateCustomerRequestDTO;
import com.banking.enums.CustomerStatus;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.model.Customer;
import com.banking.serviceImpl.customerServiceImpl;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplTest {
	
	
	
	@Mock
	private CustomerRepository customerRepository;

	@InjectMocks
	private customerServiceImpl customerService;
	
	@Test
	void registerCustomer_Sucess() {
		
		RegisterRequestDTO requestDTO = new RegisterRequestDTO();
		
		requestDTO.setFirstName("Aravind");
		requestDTO.setLastName("Adunuri");
		requestDTO.setEmail("aravind@gmail.com");
		requestDTO.setMobileNumber(6309791871L);
		requestDTO.setPassword("test@12345");
		
// Used to say Which method/response shoulb be passed at the time of method call in repository.
//		accepts any type of arguments
		
		when(customerRepository.save(any(Customer.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		
		CustomerResponseDTO responseDTO = customerService.registerCustomer(requestDTO);
		
		assertNotNull(responseDTO);
		assertEquals("Aravind", responseDTO.getFirstName());
		assertEquals("Adunuri", requestDTO.getLastName());
		assertEquals("aravind@gmail.com", responseDTO.getEmail());
		assertEquals(6309791871L, responseDTO.getMobileNumber());
		assertEquals(CustomerStatus.ACTIVE, responseDTO.getStatus());
		
//		used to check the method call 
		verify(customerRepository, times(1)).save(any(Customer.class));
	}
	
	@Test
	void getCustomerById_Sucess() {
		
		Long customerId = 1L;
		
		
		Customer customer = new Customer();
		
		customer.setCustomerId(customerId);
		customer.setFirstName("Aravind");
		customer.setLastName("Adunuri");
		customer.setEmail("aravind@gmail.com");
		
		when(customerRepository.findById(customerId))
	    .thenReturn(Optional.of(customer));
		
		CustomerResponseDTO responseDTO = customerService.getCustomerById(customerId);
		
		assertNotNull(responseDTO);
		assertEquals(customerId, responseDTO.getCustomerId());
		assertEquals("Aravind", responseDTO.getFirstName());
		assertEquals("Adunuri", responseDTO.getLastName());
		assertEquals("aravind@gmail.com", responseDTO.getEmail());

		verify(customerRepository, times(1)).findById(customerId);
	}
	
	@Test
	void getCustomerByEmail_Sucess() {
		
		String email = "aravind@gmail.com";
		
		Customer customer = new Customer();
		
		customer.setCustomerId(1L);
		customer.setFirstName("Aravind");
		customer.setLastName("Adunuri");
		customer.setEmail(email);
		
		when(customerRepository.findByEmail(email)).thenReturn(Optional.of(customer));
		CustomerResponseDTO responseDTO = customerService.getCustomerByEmail(email);
		
		assertNotNull(responseDTO);
		assertEquals(1L, responseDTO.getCustomerId());
		assertEquals("Aravind", responseDTO.getFirstName());
		assertEquals("Adunuri", responseDTO.getLastName());
		assertEquals(email, responseDTO.getEmail());

		verify(customerRepository, times(1)).findByEmail(email);
	}
	
	@Test
	void getAllCustomers_Sucess() {
		
		Customer customer1 = new Customer();
	    customer1.setCustomerId(1L);
	    customer1.setFirstName("Aravind");
	    customer1.setLastName("Adunuri");
	    customer1.setEmail("aravind@gmail.com");
	    
	    Customer customer2 = new Customer();
	    customer2.setCustomerId(3L);
	    customer2.setFirstName("Shashank");
	    customer2.setLastName("Renukunta");
	    customer2.setEmail("shashank.test@gmail.com");
	    
	    when(customerRepository.findAll()).thenReturn(List.of(customer1,customer2));
	    List<CustomerResponseDTO> responseDTOs = customerService.getAllCustomers();
	    
	    assertNotNull(responseDTOs);
	    assertEquals(2, responseDTOs.size());
	    

	    assertEquals("Aravind", responseDTOs.get(0).getFirstName());
	    assertEquals("Shashank", responseDTOs.get(1).getFirstName());

	    assertEquals("aravind@gmail.com", responseDTOs.get(0).getEmail());
	    assertEquals("shashank.test@gmail.com", responseDTOs.get(1).getEmail());

	    verify(customerRepository, times(1)).findAll();
		
	}
	
	@Test
	void updateCustomer_Sucess() {
		
		Long customerId = 9L;
		
		Customer customer = new Customer();
		
		customer.setCustomerId(customerId);
		customer.setFirstName("Varun");
		customer.setLastName("Sirisanagandla");
		customer.setEmail("varun.test@gmail.com");
		customer.setStatus(CustomerStatus.ACTIVE);
		
		when(customerRepository.save(any(Customer.class)))
		.thenAnswer(invocation -> invocation.getArgument(0));

		
		UpdateCustomerRequestDTO requestDTO = new UpdateCustomerRequestDTO();
		
		requestDTO.setFirstName("Vamshi");
				
		when(customerRepository.findById(customerId))
	    .thenReturn(Optional.of(customer));
		
		CustomerResponseDTO responseDTO = customerService.updateCustomer(customerId, requestDTO);
		
		assertNotNull(responseDTO);
		assertEquals("Vamshi", responseDTO.getFirstName());
	
	    verify(customerRepository, times(1)).findById(customerId);
		verify(customerRepository, times(1)).save(any(Customer.class));
		
	}
	
	@Test
	void blockCustomer_Success() {
		
		Long customerId = 3L;
		Customer customer = new Customer();
		
		customer.setStatus(CustomerStatus.ACTIVE);
		customer.setCustomerId(customerId);
		
		when(customerRepository.findById(customerId))
	    .thenReturn(Optional.of(customer));
		when(customerRepository.save(any(Customer.class)))
		.thenReturn(customer);
		
		CustomerResponseDTO responseDTO = customerService.blockCustomer(customerId);
		
		assertNotNull(responseDTO);
		assertEquals(CustomerStatus.BLOCKED, responseDTO.getStatus());
		
	    verify(customerRepository, times(1)).findById(customerId);
		verify(customerRepository, times(1)).save(any(Customer.class));
	}
	
	@Test
	void unBlockCustomer_Success() {

	    Long customerId = 3L;

	    Customer customer = new Customer();
	    customer.setCustomerId(customerId);
	    customer.setStatus(CustomerStatus.BLOCKED);

	    when(customerRepository.findById(customerId))
	            .thenReturn(Optional.of(customer));

	    when(customerRepository.save(any(Customer.class)))
	            .thenReturn(customer);

	    CustomerResponseDTO responseDTO =
	            customerService.unBlockCustomer(customerId);

	    assertNotNull(responseDTO);
	    assertEquals(CustomerStatus.ACTIVE, responseDTO.getStatus());

	    verify(customerRepository, times(1)).findById(customerId);
	    verify(customerRepository, times(1)).save(any(Customer.class));
	}
	
	@Test
	void deleteCustome_Success() {
		
		Long customerId = 3L;
		
		Customer customer = new Customer();
		customer.setCustomerId(customerId);
		
		when(customerRepository.existsById(customerId)).thenReturn(true);
		
		String responseDTO = customerService.deleteCustomer(customerId);
		
		assertNotNull(responseDTO);
		
	    verify(customerRepository, times(1)).existsById(customerId);
		verify(customerRepository, times(1)).deleteById(customerId);
	}
	
	@Test
	void getBlockedCustomerById_Success() {

	    Long customerId = 3L;

	    Customer customer = new Customer();
	    customer.setCustomerId(customerId);
	    customer.setFirstName("Aravind");
	    customer.setLastName("Adunuri");
	    customer.setEmail("aravind@gmail.com");
	    customer.setStatus(CustomerStatus.BLOCKED);

	    when(customerRepository.existsById(customerId))
	            .thenReturn(true);

	    when(customerRepository.findById(customerId))
	            .thenReturn(Optional.of(customer));

	    CustomerResponseDTO responseDTO = customerService.getBlockedCustomerById(customerId);

	    assertNotNull(responseDTO);
	    assertEquals(customerId, responseDTO.getCustomerId());
	    assertEquals(CustomerStatus.BLOCKED, responseDTO.getStatus());

	    verify(customerRepository, times(1)).existsById(customerId);
	    verify(customerRepository, times(1)).findById(customerId);
	}
	
	@Test
	void getAllBlockedCustomers_Success() {

	    Customer customer1 = new Customer();
	    customer1.setCustomerId(1L);
	    customer1.setFirstName("Aravind");
	    customer1.setEmail("aravind@gmail.com");
	    customer1.setStatus(CustomerStatus.BLOCKED);

	    Customer customer2 = new Customer();
	    customer2.setCustomerId(2L);
	    customer2.setFirstName("Rahul");
	    customer2.setEmail("rahul@gmail.com");
	    customer2.setStatus(CustomerStatus.ACTIVE);

	    when(customerRepository.findAll())
	            .thenReturn(List.of(customer1, customer2));

	    List<CustomerResponseDTO> response = customerService.getAllBlockedCustomers();

	    assertNotNull(response);
	    assertEquals(1, response.size());

	    assertEquals("Aravind", response.get(0).getFirstName());
	    assertEquals(CustomerStatus.BLOCKED, response.get(0).getStatus());

	    verify(customerRepository, times(1)).findAll();
	}
	
//	 Negative Tests Cases
	
	
	@Test
	void getCustomerById_CustomerNotFound() {
		
		Long customerId = 55L;
		
		when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
		
		Assertions.assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomerById(customerId));
		verify(customerRepository, times(1)).findById(customerId);
	}
	
	@Test
	void getCustomerByEmail_EmailNotFound() {
		
		String email = "test@gmail.com";
		
		when(customerRepository.findByEmail(email)).thenReturn(Optional.empty());
		
		Assertions.assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomerByEmail(email));
		verify(customerRepository, times(1)).findByEmail(email);

	}
	
	@Test
	void updateCustomer_customerNotFound() {
		
		Long customerId = 6L;
		
		when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
		
		UpdateCustomerRequestDTO requestDTO = new UpdateCustomerRequestDTO();
		
		Assertions.assertThrows(CustomerNotFoundException.class, () -> customerService.updateCustomer(customerId, requestDTO));
		verify(customerRepository, times(1)).findById(customerId);
	}
	
	@Test
	void blockCustomer_CustomernotFound() {
		
		Long customerId = 3L;
		
		when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
		
		Assertions.assertThrows(CustomerNotFoundException.class, () ->customerService.blockCustomer(customerId));
		verify(customerRepository, times(1)).findById(customerId);

	}
	
	@Test
	void unBlockCustomer_CustomerNotFound() {
		
		Long customerId = 3L;
		
		when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
		
		Assertions.assertThrows(CustomerNotFoundException.class, () ->customerService.unBlockCustomer(customerId));
		verify(customerRepository, times(1)).findById(customerId);

	}
	
	@Test
	void deleteCustomer_CustomerNotFound() {
		
		Long customerId = 3L;
		
		when(customerRepository.existsById(customerId)).thenReturn(false);
		
		Assertions.assertThrows(CustomerNotFoundException.class, () -> customerService.deleteCustomer(customerId));
		verify(customerRepository, times(1)).existsById(customerId);
	}
	
	@Test
	void getBlockedCustomerById_CustomerNotFound() {
		
		Long customerId = 3L;

		when(customerRepository.existsById(customerId)).thenReturn(false);
		Assertions.assertThrows(CustomerNotFoundException.class, () ->customerService.getBlockedCustomerById(customerId));
		verify(customerRepository, times(1)).existsById(customerId);	
	}
	
	@Test
	void getAllCustomers_EmptyList() {
		
		when(customerRepository.findAll()).thenReturn(Collections.emptyList());

		    List<CustomerResponseDTO> response = customerService.getAllCustomers();

		    Assertions.assertNotNull(response);
		    Assertions.assertEquals(0, response.size());

		    verify(customerRepository, times(1)).findAll();
		}
	
	@Test
	void getAllBlockedCustomers_EmptyList() {

	    when(customerRepository.findAll()).thenReturn(Collections.emptyList());

	    List<CustomerResponseDTO> response =
	            customerService.getAllBlockedCustomers();

	    Assertions.assertNotNull(response);
	    Assertions.assertEquals(0, response.size());

	    verify(customerRepository, times(1)).findAll();
	}
	
	@Test
	void getAllBlockedCustomers_OnlyActiveCustomers() {

	    Customer customer1 = new Customer();
	    customer1.setCustomerId(1L);
	    customer1.setStatus(CustomerStatus.ACTIVE);

	    Customer customer2 = new Customer();
	    customer2.setCustomerId(2L);
	    customer2.setStatus(CustomerStatus.ACTIVE);

	    when(customerRepository.findAll()).thenReturn(List.of(customer1, customer2));

	    List<CustomerResponseDTO> response = customerService.getAllBlockedCustomers();

	    Assertions.assertNotNull(response);
	    Assertions.assertEquals(0, response.size());

	    verify(customerRepository, times(1)).findAll();
	}

}
