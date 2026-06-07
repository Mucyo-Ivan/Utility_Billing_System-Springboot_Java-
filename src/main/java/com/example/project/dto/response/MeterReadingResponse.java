package com.example.project.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Meter reading details returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeterReadingResponse {

	private Long id;
	private Long meterId;
	private String meterNumber;
	private BigDecimal previousReading;
	private BigDecimal currentReading;
	private BigDecimal consumption;
	private LocalDate readingDate;
	private int billingMonth;
	private int billingYear;
	private LocalDateTime createdAt;
}
