package com.example.project.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// Request body an operator submits to capture a meter reading.
@Getter
@Setter
public class MeterReadingRequest {

	@NotNull(message = "Meter id is required")
	private Long meterId;

	@Schema(description = "Optional. If omitted, the previous reading is taken from the meter's last recorded reading.",
			example = "120.00")
	@DecimalMin(value = "0.0", message = "Previous reading cannot be negative")
	private BigDecimal previousReading;

	@NotNull(message = "Current reading is required")
	@DecimalMin(value = "0.0", inclusive = false, message = "Current reading must be greater than zero")
	private BigDecimal currentReading;

	@NotNull(message = "Reading date is required")
	@PastOrPresent(message = "Reading date cannot be in the future")
	private LocalDate readingDate;
}
