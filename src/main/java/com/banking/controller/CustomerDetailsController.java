package com.banking.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.dto.CustomerResponseDTO;
import com.banking.dto.RegisterRequestDTO;
import com.banking.dto.UpdateCustomerRequestDTO;
import com.banking.model.Customer;
import com.banking.service.CustomerService;

@RestController
@RequestMapping("/customer")
public class CustomerDetailsController {
	
	@Autowired
	CustomerService customerService;
	
	@PostMapping("/add")
	public ResponseEntity addCustomer(@RequestBody RegisterRequestDTO registerRequestDTO ) {
		CustomerResponseDTO customerResponseDTO = customerService.registerCustomer(registerRequestDTO);
		return new ResponseEntity(customerResponseDTO, HttpStatus.CREATED);
		
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@GetMapping("/byId/{customerId}")
	public ResponseEntity getCustomerById(@PathVariable Long customerId) {
		CustomerResponseDTO customerById = customerService.getCustomerById(customerId);
		
		return ResponseEntity.ok(customerById);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/getAll")
	public ResponseEntity getAllCustomers() {
		List<CustomerResponseDTO>allCustomers = customerService.getAllCustomers();
		return ResponseEntity.ok(allCustomers);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@GetMapping("/getByEmail/{email}")
	public ResponseEntity getCustomerByEmailId(@PathVariable String email) {
		CustomerResponseDTO customerByEmail = customerService.getCustomerByEmail(email);
		return ResponseEntity.ok(customerByEmail);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/delete/{customerId}")
	public ResponseEntity deleteCustomerById(@PathVariable Long customerId) {
		String customerById = customerService.deleteCustomer(customerId);
		return ResponseEntity.ok(customerById);
		
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@PutMapping("/update/{customerId}")
	public CustomerResponseDTO updateCustomerById(@PathVariable Long customerId, @RequestBody UpdateCustomerRequestDTO customerRequestDTO ) {
		return customerService.updateCustomer(customerId, customerRequestDTO);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/blocked/{customerId}")
	public ResponseEntity getBlockedCustomerById(@PathVariable Long customerId) {
		CustomerResponseDTO customerById = customerService.getBlockedCustomerById(customerId);
		return ResponseEntity.ok(customerById);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/getAllBlocked")
	public ResponseEntity getAllBlockedCustomers() {
		List<CustomerResponseDTO>allblockedCustomers = customerService.getAllBlockedCustomers();
		return ResponseEntity.ok(allblockedCustomers);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PatchMapping("block/{customerId}")
	public ResponseEntity<CustomerResponseDTO> blockCustomer(@PathVariable Long customerId){
		CustomerResponseDTO blockCustomer = customerService.blockCustomer(customerId);
		return ResponseEntity.ok(blockCustomer);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PatchMapping("/unBlock/{customerId}")
	public ResponseEntity<CustomerResponseDTO> unBlockCustomer(@PathVariable Long customerId){
		CustomerResponseDTO unBlockCustomer = customerService.unBlockCustomer(customerId);
		return ResponseEntity.ok(unBlockCustomer);
	}
	
}
