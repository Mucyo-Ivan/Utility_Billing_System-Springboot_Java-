package com.example.project.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

// One consumption band inside a tiered-tariff request.
@Getter
@Setter
public class TariffTierRequest {

	@NotNull(message = "Tier 'fromUnit' is required")
	@DecimalMin(value = "0.0", message = "fromUnit cannot be negative")
	private BigDecimal fromUnit;

	/** Null means open-ended top tier ("and above"). */
	private BigDecimal toUnit;

	@NotNull(message = "Tier 'ratePerUnit' is required")
	@DecimalMin(value = "0.0", inclusive = false, message = "ratePerUnit must be greater than zero")
	private BigDecimal ratePerUnit;
}
