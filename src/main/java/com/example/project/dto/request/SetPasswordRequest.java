package com.example.project.dto.request;

import com.example.project.validation.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Used by an admin-created user to verify the emailed code and set their own password.
@Getter
@Setter
public class SetPasswordRequest {

	@NotBlank(message = "Email must not be blank")
	@Pattern(regexp = ValidationPatterns.EMAIL, message = "Email " + ValidationPatterns.EMAIL_MESSAGE)
	private String email;

	@Schema(example = "048213")
	@NotBlank(message = "Verification code must not be blank")
	@Pattern(regexp = "^\\d{4,10}$", message = "Verification code must be 4-10 digits")
	private String otp;

	@Schema(example = "StrongPass123")
	@NotBlank(message = "Password must not be blank")
	@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
	private String password;
}
