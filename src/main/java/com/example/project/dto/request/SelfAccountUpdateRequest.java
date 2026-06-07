package com.example.project.dto.request;

import com.example.project.validation.ValidationPatterns;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Fields a logged-in user may change on their own login account.
 * Deliberately excludes email, roles and status so a user cannot escalate their own privileges.
 */
@Getter
@Setter
public class SelfAccountUpdateRequest {

	@Size(max = 100, message = "Full name must not exceed 100 characters")
	@Pattern(regexp = ValidationPatterns.NAME, message = "Full name " + ValidationPatterns.NAME_MESSAGE)
	private String fullName;

	@Pattern(regexp = ValidationPatterns.PHONE, message = "Phone " + ValidationPatterns.PHONE_MESSAGE)
	private String phone;
}
