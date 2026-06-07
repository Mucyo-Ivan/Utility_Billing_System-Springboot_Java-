package com.example.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// A monthly meter reading (previous, current and the consumption between them).
@Entity
@Table(name = "meter_readings",
		// Business rule: only one reading per meter per Month/Year.
		uniqueConstraints = @UniqueConstraint(name = "uq_reading_meter_period",
				columnNames = {"meter_id", "billing_month", "billing_year"}),
		indexes = @Index(name = "idx_reading_meter", columnList = "meter_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeterReading extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "meter_id", nullable = false)
	private Meter meter;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal previousReading;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal currentReading;

	/** currentReading - previousReading, persisted for billing convenience. */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal consumption;

	@Column(nullable = false)
	private LocalDate readingDate;

	@Column(name = "billing_month", nullable = false)
	private int billingMonth;

	@Column(name = "billing_year", nullable = false)
	private int billingYear;
}
