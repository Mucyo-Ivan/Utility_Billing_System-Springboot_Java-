package com.example.project.dto.request;

import com.example.project.validation.ValidationPatterns;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Fields a customer may change on their own customer profile.
 * National ID, email and status are not editable by the customer themselves.
 */
@Getter
@Setter
public class ProfileUpdateRequest {

	@Size(max = 100, message = "Full name must not exceed 100 characters")
	@Pattern(regexp = ValidationPatterns.NAME, message = "Full name " + ValidationPatterns.NAME_MESSAGE)
	private String fullName;

	@Pattern(regexp = ValidationPatterns.PHONE, message = "Phone " + ValidationPatterns.PHONE_MESSAGE)
	private String phone;

	@Size(max = 200, message = "Address must not exceed 200 characters")
	private String address;
}
