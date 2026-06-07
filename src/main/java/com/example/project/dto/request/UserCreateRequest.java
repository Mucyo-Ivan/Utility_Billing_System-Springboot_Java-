package com.example.project.dto.request;

import com.example.project.entity.enums.Status;
import com.example.project.validation.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

// Admin-driven user creation. The admin does NOT set a password — the new user receives
// a verification code by email and sets their own password before logging in.
@Getter
@Setter
public class UserCreateRequest {

	@NotBlank(message = "Full name must not be blank")
	@Size(max = 100, message = "Full name must not exceed 100 characters")
	@Pattern(regexp = ValidationPatterns.NAME, message = "Full name " + ValidationPatterns.NAME_MESSAGE)
	private String fullName;

	@NotBlank(message = "Email must not be blank")
	@Pattern(regexp = ValidationPatterns.EMAIL, message = "Email " + ValidationPatterns.EMAIL_MESSAGE)
	private String email;

	@NotBlank(message = "Phone must not be blank")
	@Pattern(regexp = ValidationPatterns.PHONE, message = "Phone " + ValidationPatterns.PHONE_MESSAGE)
	private String phone;

	@Schema(description = "Roles to assign, e.g. [\"ROLE_OPERATOR\"]. Defaults to ROLE_CUSTOMER.",
			example = "[\"ROLE_OPERATOR\"]")
	private Set<String> roles;

	@Schema(description = "Account status. Defaults to ACTIVE.", example = "ACTIVE")
	private Status status;
}
