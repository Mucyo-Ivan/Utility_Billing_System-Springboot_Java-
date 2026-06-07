package com.example.project.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

// Tax details returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxResponse {

	private Long id;
	private String name;
	private BigDecimal ratePercentage;
	private LocalDate effectiveDate;
	private boolean active;
}
