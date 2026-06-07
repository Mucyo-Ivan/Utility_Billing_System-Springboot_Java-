package com.example.project.entity;

import com.example.project.entity.enums.BillStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// A monthly postpaid bill with its amounts, running balance and status.
@Entity
@Table(name = "bills",
		// One bill per meter per billing period.
		uniqueConstraints = @UniqueConstraint(name = "uq_bill_meter_period",
				columnNames = {"meter_id", "billing_month", "billing_year"}),
		indexes = {
				@Index(name = "idx_bills_reference", columnList = "billReference"),
				@Index(name = "idx_bills_customer", columnList = "customer_id"),
				@Index(name = "idx_bills_status", columnList = "status")
		})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bill extends BaseEntity {

	@Column(nullable = false, unique = true, length = 30)
	private String billReference;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "meter_id", nullable = false)
	private Meter meter;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reading_id")
	private MeterReading reading;

	@Column(name = "billing_month", nullable = false)
	private int billingMonth;

	@Column(name = "billing_year", nullable = false)
	private int billingYear;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal consumption;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal tariffAmount;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal serviceCharge;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal taxAmount;

	@Column(nullable = false, precision = 12, scale = 2)
	@Builder.Default
	private BigDecimal penaltyAmount = BigDecimal.ZERO;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal totalAmount;

	@Column(nullable = false, precision = 14, scale = 2)
	@Builder.Default
	private BigDecimal amountPaid = BigDecimal.ZERO;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal outstandingBalance;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private BillStatus status = BillStatus.PENDING;

	@Column(nullable = false)
	private LocalDate dueDate;

	private String approvedBy;
}
