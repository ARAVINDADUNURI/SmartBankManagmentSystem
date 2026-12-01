
package com.banking.serviceImpl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.twilio.rest.verify.v2.service.Verification;
import com.twilio.rest.verify.v2.service.VerificationCheck;

@Service
public class TwilioServiceImpl {

    @Value("${twilio.verify.service.sid}")
    private String serviceSid;

    // Send OTP
    public String sendOtp(String mobileNumber) {
    	
    	 String formattedNumber = "+91" + mobileNumber;
    	 Verification verification = Verification.creator(
    		        serviceSid,
    		        formattedNumber,
    		        "sms"
    		).create();
      
        return verification.getStatus();
    }

    // Verify OTP

public String verifyOtp(String mobileNumber, String otp) {

	 String formattedNumber = mobileNumber.startsWith("+")? mobileNumber
			 :"+91" + mobileNumber;
    VerificationCheck verificationCheck =
            VerificationCheck.creator(serviceSid)
                    .setTo(formattedNumber)
                    .setCode(otp)
                    .create();

    return verificationCheck.getStatus();
}
}

