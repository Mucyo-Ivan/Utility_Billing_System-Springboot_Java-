package com.example.project.dto.response;

import com.example.project.entity.enums.BillStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Bill details with the full amount breakdown returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillResponse {

	private Long id;
	private String billReference;
	private Long customerId;
	private String customerName;
	private Long meterId;
	private String meterNumber;
	private int billingMonth;
	private int billingYear;
	private BigDecimal consumption;
	private BigDecimal tariffAmount;
	private BigDecimal serviceCharge;
	private BigDecimal taxAmount;
	private BigDecimal penaltyAmount;
	private BigDecimal totalAmount;
	private BigDecimal amountPaid;
	private BigDecimal outstandingBalance;
	private BillStatus status;
	private LocalDate dueDate;
	private String approvedBy;
	private LocalDateTime createdAt;
}
