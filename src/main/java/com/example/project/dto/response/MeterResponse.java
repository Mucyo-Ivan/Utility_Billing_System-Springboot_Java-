package com.example.project.dto.response;

import com.example.project.entity.enums.BillingType;
import com.example.project.entity.enums.Status;
import com.example.project.entity.enums.UtilityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Meter details returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeterResponse {

	private Long id;
	private String meterNumber;
	private UtilityType meterType;
	private BillingType billingType;
	private LocalDate installationDate;
	private Status status;
	private Long customerId;
	private String customerName;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
