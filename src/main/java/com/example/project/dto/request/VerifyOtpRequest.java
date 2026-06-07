package com.example.project.dto.request;

import com.example.project.validation.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

// Request body with the email and OTP used to verify an account.
@Getter
@Setter
public class VerifyOtpRequest {

	@NotBlank(message = "Email must not be blank")
	@Pattern(regexp = ValidationPatterns.EMAIL, message = "Email " + ValidationPatterns.EMAIL_MESSAGE)
	private String email;

	@Schema(example = "048213")
	@NotBlank(message = "OTP must not be blank")
	@Pattern(regexp = "^\\d{4,10}$", message = "OTP must be 4-10 digits")
	private String otp;
}
