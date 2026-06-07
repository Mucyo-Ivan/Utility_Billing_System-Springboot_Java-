package com.example.project.dto.request;

import com.example.project.entity.enums.Status;
import com.example.project.validation.ValidationPatterns;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/** Partial admin update — any null field is left unchanged. */
@Getter
@Setter
public class UserUpdateRequest {

	@Size(max = 100, message = "Full name must not exceed 100 characters")
	@Pattern(regexp = ValidationPatterns.NAME, message = "Full name " + ValidationPatterns.NAME_MESSAGE)
	private String fullName;

	@Pattern(regexp = ValidationPatterns.PHONE, message = "Phone " + ValidationPatterns.PHONE_MESSAGE)
	private String phone;

	private Status status;

	private Set<String> roles;
}
