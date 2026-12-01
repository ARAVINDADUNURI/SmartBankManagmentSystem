package com.banking.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.CustomerRepository;
import com.banking.dao.OtpVerification;
import com.banking.dto.OtpVerificationRequestDTO;
import com.banking.dto.OtpVerificationResponseDTO;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.model.Customer;
import com.banking.model.OtpVerificationEntity;
import com.banking.serviceImpl.OtpVerificationServiceImpl;
import com.banking.serviceImpl.TwilioServiceImpl;

	@ExtendWith(MockitoExtension.class)
	class OtpVerificationServiceImplTest {

	    @Mock
	    private OtpVerification otpVerificationRepository;

	    @Mock
	    private CustomerRepository customerRepository;

	    @Mock
	    private TwilioServiceImpl twilioService;

	    @InjectMocks
	    private OtpVerificationServiceImpl otpVerificationService;

	   	
	    @Test
	    void generateOtp_Success() {

	        Long customerId = 1L;

	        Customer customer = new Customer();
	        customer.setCustomerId(customerId);
	        customer.setEmail("test@gmail.com");
	        customer.setMobileNumber(9876543210L);

	        OtpVerificationRequestDTO requestDTO = new OtpVerificationRequestDTO();

	        requestDTO.setCustomer(customer);

	        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

	        when(twilioService.sendOtp("9876543210")).thenReturn("pending");

	        when(otpVerificationRepository.save(any(OtpVerificationEntity.class)))
	                .thenAnswer(invocation -> {
	                    OtpVerificationEntity entity = invocation.getArgument(0);
	                    entity.setOtpId(1L);
	                    return entity;
	                });

	        OtpVerificationResponseDTO responseDTO = otpVerificationService.generateOtp(requestDTO);

	        assertNotNull(responseDTO);
	        assertEquals(1L, responseDTO.getOtpId());
	        assertEquals("test@gmail.com", responseDTO.getEmail());
	        assertEquals("OTP_VERIFICATION", responseDTO.getPurpose());
	        assertFalse(responseDTO.getVeried());
	        assertTrue(responseDTO.getMessage().contains("pending"));

	        verify(customerRepository, times(1)).findById(customerId);
	        verify(twilioService, times(1)).sendOtp("9876543210");
	        verify(otpVerificationRepository, times(1)).save(any(OtpVerificationEntity.class));
	    }
	    
	    @Test
	    void generateOtp_CustomerNotFound() {

	        Long customerId = 1L;

	        Customer customer = new Customer();
	        customer.setCustomerId(customerId);

	        OtpVerificationRequestDTO requestDTO = new OtpVerificationRequestDTO();
	        requestDTO.setCustomer(customer);

	        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
	        assertThrows(CustomerNotFoundException.class,() -> otpVerificationService.generateOtp(requestDTO));

	        verify(customerRepository, times(1)).findById(customerId);
	        verify(twilioService, never()).sendOtp(anyString());
	        verify(otpVerificationRepository, never()).save(any(OtpVerificationEntity.class));
	    }
	    
	    @Test
	    void verifyOtp_Success() {

	        Long otpId = 1L;

	        OtpVerificationEntity entity = new OtpVerificationEntity();
	        entity.setOtpId(otpId);
	        entity.setEmail("test@gmail.com");
	        entity.setPurpose("OTP_VERIFICATION");
	        entity.setVerfied(false);

	        when(otpVerificationRepository.findById(otpId)).thenReturn(Optional.of(entity));
	        when(twilioService.verifyOtp("9876543210", "123456")).thenReturn("approved");
	        when(otpVerificationRepository.save(any(OtpVerificationEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

	        OtpVerificationResponseDTO responseDTO = otpVerificationService.verifyOtp("9876543210", "123456", otpId);

	        assertNotNull(responseDTO);
	        assertEquals(otpId, responseDTO.getOtpId());
	        assertEquals("test@gmail.com", responseDTO.getEmail());
	        assertTrue(responseDTO.getVeried());
	        assertEquals("OTP verified successfully", responseDTO.getMessage());

	        assertTrue(entity.getVerfied());

	        verify(otpVerificationRepository, times(1)).findById(otpId);
	        verify(twilioService, times(1)).verifyOtp("9876543210", "123456");
	        verify(otpVerificationRepository, times(1)).save(any(OtpVerificationEntity.class));
	    }
	    
	    @Test
	    void verifyOtp_VerificationFailed() {

	        Long otpId = 1L;

	        OtpVerificationEntity entity = new OtpVerificationEntity();
	        entity.setOtpId(otpId);
	        entity.setEmail("test@gmail.com");
	        entity.setPurpose("OTP_VERIFICATION");
	        entity.setVerfied(false);

	        when(otpVerificationRepository.findById(otpId)).thenReturn(Optional.of(entity));

	        when(twilioService.verifyOtp("9876543210", "123456")).thenReturn("pending");

	        OtpVerificationResponseDTO responseDTO = otpVerificationService.verifyOtp("9876543210", "123456", otpId);

	        assertNotNull(responseDTO);
	        assertFalse(responseDTO.getVeried());
	        assertEquals("OTP verification failed. Status: pending",responseDTO.getMessage());
	        assertFalse(entity.getVerfied());

	        verify(otpVerificationRepository, times(1)).findById(otpId);
	        verify(twilioService, times(1)).verifyOtp("9876543210", "123456");
	        verify(otpVerificationRepository, never()).save(any(OtpVerificationEntity.class));
	    }
	    
	    @Test
	    void verifyOtp_OtpRecordNotFound() {

	        Long otpId = 1L;

	        when(otpVerificationRepository.findById(otpId)).thenReturn(Optional.empty());
	        assertThrows(RuntimeException.class,() -> otpVerificationService.verifyOtp("9876543210", "123456", otpId));

	        verify(otpVerificationRepository, times(1)).findById(otpId);
	        verify(twilioService, never()).verifyOtp(anyString(), anyString());
	        verify(otpVerificationRepository, never()).save(any(OtpVerificationEntity.class));
	    }
}
