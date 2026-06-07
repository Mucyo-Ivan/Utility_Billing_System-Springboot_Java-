package com.example.project.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// Request body to configure a tax such as VAT.
@Getter
@Setter
public class TaxRequest {

	@Schema(example = "VAT")
	@NotBlank(message = "Tax name must not be blank")
	private String name;

	@Schema(example = "18.00")
	@NotNull(message = "Rate percentage is required")
	@DecimalMin(value = "0.0", message = "Rate percentage cannot be negative")
	@DecimalMax(value = "100.0", message = "Rate percentage cannot exceed 100")
	private BigDecimal ratePercentage;

	@NotNull(message = "Effective date is required")
	private LocalDate effectiveDate;
}
