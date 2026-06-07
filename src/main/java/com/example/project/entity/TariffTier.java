package com.example.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A single consumption band of a TIERED tariff, e.g. 0-10 units @ 340 FRW. */
@Entity
@Table(name = "tariff_tiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TariffTier extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "tariff_id", nullable = false)
	private Tariff tariff;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal fromUnit;

	/** Upper bound of the band (inclusive). Null means "and above" (open-ended top tier). */
	@Column(precision = 14, scale = 2)
	private BigDecimal toUnit;

	@Column(nullable = false, precision = 12, scale = 4)
	private BigDecimal ratePerUnit;
}
