package com.example.project.dto.request;

import com.example.project.entity.enums.BillingType;
import com.example.project.entity.enums.Status;
import com.example.project.entity.enums.UtilityType;
import com.example.project.validation.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// Request body to create or update a meter.
@Getter
@Setter
public class MeterRequest {

	@Schema(example = "MTR-000123")
	@NotBlank(message = "Meter number must not be blank")
	@Pattern(regexp = ValidationPatterns.METER_NUMBER, message = "Meter number " + ValidationPatterns.METER_NUMBER_MESSAGE)
	private String meterNumber;

	@NotNull(message = "Meter type is required (WATER or ELECTRICITY)")
	private UtilityType meterType;

	@Schema(description = "Defaults to POSTPAID.", example = "POSTPAID")
	private BillingType billingType;

	@NotNull(message = "Installation date is required")
	@PastOrPresent(message = "Installation date cannot be in the future")
	private LocalDate installationDate;

	@Schema(description = "Defaults to ACTIVE.", example = "ACTIVE")
	private Status status;

	@NotNull(message = "Customer id is required")
	private Long customerId;
}
