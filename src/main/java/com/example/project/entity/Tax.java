package com.example.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A configurable tax (e.g. VAT) applied as a percentage of the taxable bill amount. */
@Entity
@Table(name = "taxes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tax extends BaseEntity {

	@Column(nullable = false, unique = true, length = 50)
	private String name;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal ratePercentage;

	@Column(nullable = false)
	private LocalDate effectiveDate;

	@Column(nullable = false)
	@Builder.Default
	private boolean active = true;
}
