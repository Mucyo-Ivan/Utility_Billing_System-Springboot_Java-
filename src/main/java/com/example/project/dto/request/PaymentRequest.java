package com.example.project.dto.request;

import com.example.project.entity.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// Request body to record a payment against a bill.
@Getter
@Setter
public class PaymentRequest {

	@Schema(example = "BILL-2026-000123")
	@NotBlank(message = "Bill reference is required")
	private String billReference;

	@NotNull(message = "Amount paid is required")
	@DecimalMin(value = "0.0", inclusive = false, message = "Amount paid must be greater than zero")
	private BigDecimal amountPaid;

	@NotNull(message = "Payment method is required")
	private PaymentMethod paymentMethod;

	@NotNull(message = "Payment date is required")
	@PastOrPresent(message = "Payment date cannot be in the future")
	private LocalDate paymentDate;
}
