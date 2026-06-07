package com.example.project.dto.request;

import com.example.project.entity.enums.PenaltyType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

// Request body to configure a late-payment penalty.
@Getter
@Setter
public class PenaltyRequest {

	@Schema(example = "Late Payment Penalty")
	@NotBlank(message = "Penalty name must not be blank")
	private String name;

	@NotNull(message = "Penalty type is required (PERCENTAGE or FIXED)")
	private PenaltyType penaltyType;

	@Schema(description = "Percentage of outstanding balance (PERCENTAGE) or flat FRW amount (FIXED).", example = "5.00")
	@NotNull(message = "Penalty value is required")
	@DecimalMin(value = "0.0", inclusive = false, message = "Penalty value must be greater than zero")
	private BigDecimal value;

	@Schema(example = "5")
	@Min(value = 0, message = "Grace period days cannot be negative")
	private int gracePeriodDays;
}
