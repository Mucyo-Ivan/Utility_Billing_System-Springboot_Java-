package com.example.project.dto.response;

import com.example.project.entity.enums.BillStatus;
import com.example.project.entity.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

// Payment result including the bill's updated balance and status.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

	private Long id;
	private String paymentReference;
	private String billReference;
	private BigDecimal amountPaid;
	private PaymentMethod paymentMethod;
	private LocalDate paymentDate;
	private BigDecimal billOutstandingBalance;
	private BillStatus billStatus;
	private String recordedBy;
}
