package com.example.project.dto.request;

import com.example.project.entity.enums.Status;
import com.example.project.validation.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Request body to create or update a customer.
@Getter
@Setter
public class CustomerRequest {

	@NotBlank(message = "Full name must not be blank")
	@Size(max = 100, message = "Full name must not exceed 100 characters")
	@Pattern(regexp = ValidationPatterns.NAME, message = "Full name " + ValidationPatterns.NAME_MESSAGE)
	private String fullName;

	@Schema(example = "1199870012345678")
	@NotBlank(message = "National ID must not be blank")
	@Pattern(regexp = ValidationPatterns.NATIONAL_ID, message = "National ID " + ValidationPatterns.NATIONAL_ID_MESSAGE)
	private String nationalId;

	@NotBlank(message = "Email must not be blank")
	@Pattern(regexp = ValidationPatterns.EMAIL, message = "Email " + ValidationPatterns.EMAIL_MESSAGE)
	private String email;

	@Schema(example = "0788123456")
	@NotBlank(message = "Phone must not be blank")
	@Pattern(regexp = ValidationPatterns.PHONE, message = "Phone " + ValidationPatterns.PHONE_MESSAGE)
	private String phone;

	@NotBlank(message = "Address must not be blank")
	@Size(max = 200, message = "Address must not exceed 200 characters")
	private String address;

	@Schema(description = "Defaults to ACTIVE if omitted.", example = "ACTIVE")
	private Status status;

	@Schema(description = "Optional id of the login account (ROLE_CUSTOMER) to link to this customer.")
	private Long userId;
}
