package com.example.project.entity.enums;

/** Lifecycle of a postpaid bill. */
public enum BillStatus {
	PENDING,        // generated, awaiting approval
	APPROVED,       // approved by admin/finance, payable
	PARTIALLY_PAID, // some payment received, balance remaining
	PAID,           // fully settled
	OVERDUE         // past due date with outstanding balance
}
