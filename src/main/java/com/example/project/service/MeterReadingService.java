package com.example.project.service;

import com.example.project.dto.request.MeterReadingRequest;
import com.example.project.dto.response.MeterReadingResponse;
import com.example.project.entity.Customer;
import com.example.project.entity.Meter;
import com.example.project.entity.MeterReading;
import com.example.project.entity.Notification;
import com.example.project.entity.enums.Status;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.MeterReadingRepository;
import com.example.project.repository.NotificationRepository;
import com.example.project.response.PagedResponse;
import com.example.project.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

// Captures meter readings while enforcing the Task 3 business rules.
@Service
@RequiredArgsConstructor
public class MeterReadingService {

	private final MeterReadingRepository readingRepository;
	private final MeterService meterService;
	private final NotificationRepository notificationRepository;
	private final EmailService emailService;

	@Transactional
	public MeterReadingResponse capture(MeterReadingRequest request) {
		Meter meter = meterService.getMeter(request.getMeterId());

		// Rule: meter must be active.
		if (meter.getStatus() != Status.ACTIVE) {
			throw new BadRequestException("Cannot capture a reading: meter " + meter.getMeterNumber() + " is inactive");
		}

		int month = request.getReadingDate().getMonthValue();
		int year = request.getReadingDate().getYear();

		// Rule: only one reading per meter per Month/Year.
		if (readingRepository.existsByMeterIdAndBillingMonthAndBillingYear(meter.getId(), month, year)) {
			throw new BadRequestException("A reading for this meter already exists for "
					+ String.format("%02d/%d", month, year));
		}

		// Previous reading: use supplied value, else the meter's last recorded reading, else 0.
		BigDecimal previous = request.getPreviousReading();
		if (previous == null) {
			previous = readingRepository.findTopByMeterIdOrderByBillingYearDescBillingMonthDesc(meter.getId())
					.map(MeterReading::getCurrentReading)
					.orElse(BigDecimal.ZERO);
		}

		// Rule: current reading must be greater than previous reading.
		if (request.getCurrentReading().compareTo(previous) <= 0) {
			throw new BadRequestException("Current reading (" + request.getCurrentReading()
					+ ") must be greater than previous reading (" + previous + ")");
		}

		BigDecimal consumption = request.getCurrentReading().subtract(previous);
		MeterReading reading = MeterReading.builder()
				.meter(meter)
				.previousReading(previous)
				.currentReading(request.getCurrentReading())
				.consumption(consumption)
				.readingDate(request.getReadingDate())
				.billingMonth(month)
				.billingYear(year)
				.build();
		reading = readingRepository.save(reading);
		notifyCustomer(meter, reading);
		return toResponse(reading);
	}

	/** Persists a notification and emails the customer the captured reading (best-effort email). */
	private void notifyCustomer(Meter meter, MeterReading reading) {
		Customer customer = meter.getCustomer();
		String message = String.format(
				"Meter reading recorded for meter %s (%02d/%d): previous %s, current %s, consumption %s units on %s.",
				meter.getMeterNumber(), reading.getBillingMonth(), reading.getBillingYear(),
				reading.getPreviousReading().toPlainString(), reading.getCurrentReading().toPlainString(),
				reading.getConsumption().toPlainString(), reading.getReadingDate());
		notificationRepository.save(Notification.builder()
				.customer(customer)
				.message("Dear " + customer.getFullName() + ", " + message)
				.notificationType("METER_READING")
				.readFlag(false)
				.build());
		emailService.sendNotification(customer.getEmail(), "Your WASAC/REG meter reading was recorded",
				customer.getFullName(), message);
	}

	@Transactional(readOnly = true)
	public MeterReadingResponse findById(Long id) {
		return toResponse(getReading(id));
	}

	@Transactional(readOnly = true)
	public PagedResponse<MeterReadingResponse> findByMeter(Long meterId, Pageable pageable) {
		meterService.getMeter(meterId);
		return PagedResponse.from(readingRepository.findByMeterId(meterId, pageable), this::toResponse);
	}

	@Transactional(readOnly = true)
	public PagedResponse<MeterReadingResponse> findAll(Pageable pageable) {
		return PagedResponse.from(readingRepository.findAll(pageable), this::toResponse);
	}

	public MeterReading getReading(Long id) {
		return readingRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Meter reading not found with id: " + id));
	}

	public MeterReadingResponse toResponse(MeterReading r) {
		return MeterReadingResponse.builder()
				.id(r.getId())
				.meterId(r.getMeter().getId())
				.meterNumber(r.getMeter().getMeterNumber())
				.previousReading(r.getPreviousReading())
				.currentReading(r.getCurrentReading())
				.consumption(r.getConsumption())
				.readingDate(r.getReadingDate())
				.billingMonth(r.getBillingMonth())
				.billingYear(r.getBillingYear())
				.createdAt(r.getCreatedAt())
				.build();
	}
}
