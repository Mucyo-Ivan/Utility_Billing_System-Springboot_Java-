package com.example.project.dto.request;

import com.example.project.entity.enums.TariffType;
import com.example.project.entity.enums.UtilityType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Request body to configure a new versioned tariff (flat or tiered).
@Getter
@Setter
public class TariffRequest {

	@NotNull(message = "Utility type is required (WATER or ELECTRICITY)")
	private UtilityType utilityType;

	@NotNull(message = "Tariff type is required (FLAT or TIERED)")
	private TariffType tariffType;

	@Schema(description = "Required for FLAT tariffs; ignored for TIERED.", example = "340.00")
	@DecimalMin(value = "0.0", inclusive = false, message = "ratePerUnit must be greater than zero")
	private BigDecimal ratePerUnit;

	@Schema(example = "1000.00")
	@DecimalMin(value = "0.0", message = "Fixed service charge cannot be negative")
	private BigDecimal fixedServiceCharge;

	@Schema(description = "Date this tariff becomes effective. Must not be in the past.", example = "2026-07-01")
	@NotNull(message = "Effective date is required")
	private LocalDate effectiveDate;

	@Schema(description = "Required for TIERED tariffs.")
	@Valid
	private List<TariffTierRequest> tiers;
}
