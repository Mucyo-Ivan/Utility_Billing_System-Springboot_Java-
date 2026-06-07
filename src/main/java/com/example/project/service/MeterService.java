package com.example.project.service;

import com.example.project.dto.request.MeterRequest;
import com.example.project.dto.response.MeterResponse;
import com.example.project.entity.Customer;
import com.example.project.entity.Meter;
import com.example.project.entity.enums.BillingType;
import com.example.project.entity.enums.Status;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.MeterRepository;
import com.example.project.response.PagedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Meter management.
@Service
@RequiredArgsConstructor
public class MeterService {

	private final MeterRepository meterRepository;
	private final CustomerService customerService;

	@Transactional
	public MeterResponse create(MeterRequest request) {
		if (meterRepository.existsByMeterNumber(request.getMeterNumber())) {
			throw new DuplicateResourceException("A meter with this number already exists");
		}
		Customer customer = customerService.getCustomer(request.getCustomerId());
		Meter meter = Meter.builder()
				.meterNumber(request.getMeterNumber())
				.meterType(request.getMeterType())
				.billingType(request.getBillingType() != null ? request.getBillingType() : BillingType.POSTPAID)
				.installationDate(request.getInstallationDate())
				.status(request.getStatus() != null ? request.getStatus() : Status.ACTIVE)
				.customer(customer)
				.build();
		return toResponse(meterRepository.save(meter));
	}

	@Transactional
	public MeterResponse update(Long id, MeterRequest request) {
		Meter meter = getMeter(id);
		if (!meter.getMeterNumber().equals(request.getMeterNumber())
				&& meterRepository.existsByMeterNumber(request.getMeterNumber())) {
			throw new DuplicateResourceException("A meter with this number already exists");
		}
		meter.setMeterNumber(request.getMeterNumber());
		meter.setMeterType(request.getMeterType());
		if (request.getBillingType() != null) {
			meter.setBillingType(request.getBillingType());
		}
		meter.setInstallationDate(request.getInstallationDate());
		if (request.getStatus() != null) {
			meter.setStatus(request.getStatus());
		}
		if (request.getCustomerId() != null) {
			meter.setCustomer(customerService.getCustomer(request.getCustomerId()));
		}
		return toResponse(meterRepository.save(meter));
	}

	@Transactional(readOnly = true)
	public MeterResponse findById(Long id) {
		return toResponse(getMeter(id));
	}

	@Transactional(readOnly = true)
	public PagedResponse<MeterResponse> findAll(Pageable pageable) {
		return PagedResponse.from(meterRepository.findAll(pageable), this::toResponse);
	}

	@Transactional(readOnly = true)
	public PagedResponse<MeterResponse> findByCustomer(Long customerId, Pageable pageable) {
		customerService.getCustomer(customerId); // validates existence
		return PagedResponse.from(meterRepository.findByCustomerId(customerId, pageable), this::toResponse);
	}

	@Transactional
	public void delete(Long id) {
		meterRepository.delete(getMeter(id));
	}

	public Meter getMeter(Long id) {
		return meterRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Meter not found with id: " + id));
	}

	public MeterResponse toResponse(Meter m) {
		return MeterResponse.builder()
				.id(m.getId())
				.meterNumber(m.getMeterNumber())
				.meterType(m.getMeterType())
				.billingType(m.getBillingType())
				.installationDate(m.getInstallationDate())
				.status(m.getStatus())
				.customerId(m.getCustomer().getId())
				.customerName(m.getCustomer().getFullName())
				.createdAt(m.getCreatedAt())
				.updatedAt(m.getUpdatedAt())
				.build();
	}
}
