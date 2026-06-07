package com.example.project.dto.response;

import com.example.project.entity.enums.TariffType;
import com.example.project.entity.enums.UtilityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Tariff details (including its tiers) returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TariffResponse {

	private Long id;
	private UtilityType utilityType;
	private TariffType tariffType;
	private BigDecimal ratePerUnit;
	private BigDecimal fixedServiceCharge;
	private int version;
	private LocalDate effectiveDate;
	private boolean active;
	private List<Tier> tiers;

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Tier {
		private BigDecimal fromUnit;
		private BigDecimal toUnit;
		private BigDecimal ratePerUnit;
	}
}
