package com.example.project.entity;

import com.example.project.entity.enums.BillingType;
import com.example.project.entity.enums.Status;
import com.example.project.entity.enums.UtilityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// A water or electricity meter that belongs to a customer.
@Entity
@Table(name = "meters", indexes = {
		@Index(name = "idx_meters_number", columnList = "meterNumber"),
		@Index(name = "idx_meters_customer", columnList = "customer_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Meter extends BaseEntity {

	@Column(nullable = false, unique = true, length = 30)
	private String meterNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UtilityType meterType;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private BillingType billingType = BillingType.POSTPAID;

	@Column(nullable = false)
	private LocalDate installationDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private Status status = Status.ACTIVE;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;
}
