package com.example.project.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// Request body carrying a refresh token to obtain a new access token.
@Getter
@Setter
public class RefreshTokenRequest {

	@NotBlank
	private String refreshToken;
}
