package com.example.project.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** Generate a postpaid bill from the meter reading captured for the given period. */
@Getter
@Setter
public class BillGenerateRequest {

	@NotNull(message = "Meter id is required")
	private Long meterId;

	@NotNull(message = "Billing month is required")
	@Min(value = 1, message = "Billing month must be between 1 and 12")
	@Max(value = 12, message = "Billing month must be between 1 and 12")
	private Integer billingMonth;

	@NotNull(message = "Billing year is required")
	@Min(value = 2000, message = "Billing year must be a valid year")
	@Max(value = 2100, message = "Billing year must be a valid year")
	private Integer billingYear;

	@Schema(description = "Optional payment due date. Defaults to 15 days from generation.", example = "2026-07-15")
	private LocalDate dueDate;
}
