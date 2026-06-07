package com.example.project.dto.response;

import com.example.project.entity.enums.PenaltyType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// Penalty details returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PenaltyResponse {

	private Long id;
	private String name;
	private PenaltyType penaltyType;
	private BigDecimal value;
	private int gracePeriodDays;
	private boolean active;
}
