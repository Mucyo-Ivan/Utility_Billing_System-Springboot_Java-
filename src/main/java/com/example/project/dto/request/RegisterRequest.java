package com.example.project.dto.request;

import com.example.project.entity.enums.Status;
import com.example.project.validation.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Public customer self-signup. The account is created with ROLE_CUSTOMER and must verify an OTP before login. */
@Getter
@Setter
public class RegisterRequest {

	@Schema(example = "Mucyo Ivan")
	@NotBlank(message = "Full name must not be blank")
	@Size(max = 100, message = "Full name must not exceed 100 characters")
	@Pattern(regexp = ValidationPatterns.NAME, message = "Full name " + ValidationPatterns.NAME_MESSAGE)
	private String fullName;

	@Schema(example = "ivan@example.com")
	@NotBlank(message = "Email must not be blank")
	@Pattern(regexp = ValidationPatterns.EMAIL, message = "Email " + ValidationPatterns.EMAIL_MESSAGE)
	private String email;

	@Schema(example = "0788123456")
	@NotBlank(message = "Phone must not be blank")
	@Pattern(regexp = ValidationPatterns.PHONE, message = "Phone " + ValidationPatterns.PHONE_MESSAGE)
	private String phone;

	@Schema(example = "StrongPass123")
	@NotBlank(message = "Password must not be blank")
	@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
	private String password;

	@Schema(description = "Account status. Defaults to ACTIVE if omitted (login still requires OTP verification).",
			example = "ACTIVE")
	private Status status;
}
