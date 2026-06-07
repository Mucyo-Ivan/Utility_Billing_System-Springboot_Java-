package com.example.project.entity;

import com.example.project.entity.enums.PenaltyType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Late-payment penalty configuration. Applied to bills past their due date. */
@Entity
@Table(name = "penalties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Penalty extends BaseEntity {

	@Column(nullable = false, unique = true, length = 50)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PenaltyType penaltyType;

	/** Percentage of the outstanding balance (PERCENTAGE) or a flat FRW amount (FIXED). */
	@Column(name = "penalty_value", nullable = false, precision = 12, scale = 2)
	private BigDecimal value;

	/** Days after the due date before the penalty applies. */
	@Column(nullable = false)
	@Builder.Default
	private int gracePeriodDays = 0;

	@Column(nullable = false)
	@Builder.Default
	private boolean active = true;
}
