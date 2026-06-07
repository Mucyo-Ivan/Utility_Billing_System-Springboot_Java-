package com.example.project.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Data shown on the payment receipt email (per-payment figures plus the penalty countdown).
public record PaymentReceipt(
		String customerName,
		String billReference,
		String period,          // e.g. "05/2026"
		BigDecimal amountPaid,  // this payment
		BigDecimal totalAmount, // total bill amount
		BigDecimal paidSoFar,   // running total paid
		BigDecimal outstanding, // remaining balance
		boolean fullyPaid,
		LocalDate dueDate,
		long daysToPenalty) {   // days left before a late penalty may apply (negative = overdue)
}
