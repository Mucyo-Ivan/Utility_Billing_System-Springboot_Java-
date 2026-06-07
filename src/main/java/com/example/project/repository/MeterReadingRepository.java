package com.example.project.repository;

import com.example.project.entity.MeterReading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Database access for meter readings.
@Repository
public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {

	boolean existsByMeterIdAndBillingMonthAndBillingYear(Long meterId, int billingMonth, int billingYear);

	Optional<MeterReading> findByMeterIdAndBillingMonthAndBillingYear(Long meterId, int billingMonth, int billingYear);

	/** Most recent reading for a meter — used to seed the next reading's previous value. */
	Optional<MeterReading> findTopByMeterIdOrderByBillingYearDescBillingMonthDesc(Long meterId);

	Page<MeterReading> findByMeterId(Long meterId, Pageable pageable);
}
