package com.example.project.entity;

import com.example.project.entity.enums.TariffType;
import com.example.project.entity.enums.UtilityType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A versioned tariff. New versions apply only to future billing cycles (effectiveDate),
 * so historical bills keep referencing the rates that were active when they were generated.
 */
@Entity
@Table(name = "tariffs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tariff extends BaseEntity {

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UtilityType utilityType;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private TariffType tariffType;

	/** Rate per unit for FLAT tariffs (null for TIERED, where tiers carry the rates). */
	@Column(precision = 12, scale = 4)
	private BigDecimal ratePerUnit;

	@Column(nullable = false, precision = 12, scale = 2)
	@Builder.Default
	private BigDecimal fixedServiceCharge = BigDecimal.ZERO;

	@Column(name = "tariff_version", nullable = false)
	private int tariffVersion;

	@Column(nullable = false)
	private LocalDate effectiveDate;

	@Column(nullable = false)
	@Builder.Default
	private boolean active = true;

	@OneToMany(mappedBy = "tariff", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("fromUnit ASC")
	@Builder.Default
	private List<TariffTier> tiers = new ArrayList<>();
}
