package com.example.project.service;

import com.example.project.dto.request.BillGenerateRequest;
import com.example.project.dto.response.BillResponse;
import com.example.project.entity.Bill;
import com.example.project.entity.Customer;
import com.example.project.entity.Meter;
import com.example.project.entity.MeterReading;
import com.example.project.entity.Penalty;
import com.example.project.entity.Tariff;
import com.example.project.entity.Tax;
import com.example.project.entity.enums.BillStatus;
import com.example.project.entity.enums.PenaltyType;
import com.example.project.entity.enums.Status;
import com.example.project.entity.enums.TariffType;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.BillRepository;
import com.example.project.repository.MeterReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

// Generates and approves bills and applies late penalties.
@Service
@RequiredArgsConstructor
public class BillService {

	private final BillRepository billRepository;
	private final MeterReadingRepository readingRepository;
	private final MeterService meterService;
	private final TariffService tariffService;
	private final TaxService taxService;
	private final PenaltyService penaltyService;
	private final EmailService emailService;

	@Transactional
	public BillResponse generate(BillGenerateRequest request, String generatedBy) {
		Meter meter = meterService.getMeter(request.getMeterId());
		Customer customer = meter.getCustomer();

		// Rule: inactive customers cannot receive bills.
		if (customer.getStatus() != Status.ACTIVE) {
			throw new BadRequestException("Customer is inactive and cannot be billed");
		}
		if (meter.getStatus() != Status.ACTIVE) {
			throw new BadRequestException("Meter is inactive and cannot be billed");
		}
		if (billRepository.existsByMeterIdAndBillingMonthAndBillingYear(
				meter.getId(), request.getBillingMonth(), request.getBillingYear())) {
			throw new BadRequestException("A bill already exists for this meter for "
					+ String.format("%02d/%d", request.getBillingMonth(), request.getBillingYear()));
		}

		MeterReading reading = readingRepository.findByMeterIdAndBillingMonthAndBillingYear(
						meter.getId(), request.getBillingMonth(), request.getBillingYear())
				.orElseThrow(() -> new BadRequestException("No meter reading captured for "
						+ String.format("%02d/%d", request.getBillingMonth(), request.getBillingYear())
						+ ". Capture a reading first."));

		// Use the tariff in force at generation time. A tariff with a future effectiveDate is
		// not yet applicable (enforcing "new tariffs apply only to future billing cycles"),
		// while already-effective tariffs are used for the bills generated under them.
		Tariff tariff = tariffService.getApplicableTariff(meter.getMeterType(), LocalDate.now());

		BigDecimal consumption = reading.getConsumption();
		BigDecimal tariffAmount = computeTariffAmount(tariff, consumption);
		BigDecimal serviceCharge = scale(tariff.getFixedServiceCharge());
		BigDecimal taxableBase = tariffAmount.add(serviceCharge);
		BigDecimal taxAmount = taxService.getApplicableTax()
				.map(Tax::getRatePercentage)
				.map(rate -> taxableBase.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
				.orElse(BigDecimal.ZERO);
		BigDecimal total = scale(tariffAmount.add(serviceCharge).add(taxAmount));

		// A bill must be settled within 15 days of being issued before a late penalty may apply.
		LocalDate dueDate = request.getDueDate() != null ? request.getDueDate() : LocalDate.now().plusDays(15);

		Bill bill = Bill.builder()
				.billReference(buildReference(meter.getMeterNumber(), request.getBillingYear(), request.getBillingMonth()))
				.customer(customer)
				.meter(meter)
				.reading(reading)
				.billingMonth(request.getBillingMonth())
				.billingYear(request.getBillingYear())
				.consumption(consumption)
				.tariffAmount(tariffAmount)
				.serviceCharge(serviceCharge)
				.taxAmount(taxAmount)
				.penaltyAmount(BigDecimal.ZERO)
				.totalAmount(total)
				.amountPaid(BigDecimal.ZERO)
				.outstandingBalance(total)
				.status(BillStatus.PENDING)
				.dueDate(dueDate)
				.build();
		bill = billRepository.save(bill);

		// Task 6: the DB trigger inserts the in-app notification; we additionally email the customer (best-effort).
		emailService.sendNotification(customer.getEmail(), "Your WASAC/REG bill has been processed",
				customer.getFullName(), billProcessedMessage(bill));

		return toResponse(bill);
	}

	@Transactional
	public BillResponse approve(Long id, String approvedBy) {
		Bill bill = getBill(id);
		if (bill.getStatus() != BillStatus.PENDING) {
			throw new BadRequestException("Only PENDING bills can be approved (current status: " + bill.getStatus() + ")");
		}
		bill.setStatus(BillStatus.APPROVED);
		bill.setApprovedBy(approvedBy);
		return toResponse(billRepository.save(bill));
	}

	/** Applies late-payment penalties to approved/partially-paid bills past their due date + grace period. */
	@Transactional
	public int applyLatePenalties() {
		Penalty penalty = penaltyService.getApplicablePenalty()
				.orElseThrow(() -> new BadRequestException("No active penalty configured"));
		List<Bill> overdue = billRepository.findByStatusInAndDueDateBefore(
				List.of(BillStatus.APPROVED, BillStatus.PARTIALLY_PAID),
				LocalDate.now().minusDays(penalty.getGracePeriodDays()));
		int affected = 0;
		for (Bill bill : overdue) {
			if (bill.getPenaltyAmount().compareTo(BigDecimal.ZERO) > 0) {
				continue; // penalty already applied
			}
			BigDecimal penaltyAmount = penalty.getPenaltyType() == PenaltyType.PERCENTAGE
					? bill.getOutstandingBalance().multiply(penalty.getValue())
							.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
					: scale(penalty.getValue());
			bill.setPenaltyAmount(penaltyAmount);
			bill.setTotalAmount(scale(bill.getTotalAmount().add(penaltyAmount)));
			bill.setOutstandingBalance(scale(bill.getOutstandingBalance().add(penaltyAmount)));
			bill.setStatus(BillStatus.OVERDUE);
			billRepository.save(bill);
			affected++;
		}
		return affected;
	}

	@Transactional(readOnly = true)
	public BillResponse findById(Long id) {
		return toResponse(getBill(id));
	}

	@Transactional(readOnly = true)
	public com.example.project.response.PagedResponse<BillResponse> findAll(Pageable pageable) {
		return com.example.project.response.PagedResponse.from(billRepository.findAll(pageable), this::toResponse);
	}

	@Transactional(readOnly = true)
	public com.example.project.response.PagedResponse<BillResponse> findByStatus(BillStatus status, Pageable pageable) {
		return com.example.project.response.PagedResponse.from(
				billRepository.findByStatus(status, pageable), this::toResponse);
	}

	@Transactional(readOnly = true)
	public com.example.project.response.PagedResponse<BillResponse> findByCustomer(Long customerId, Pageable pageable) {
		return com.example.project.response.PagedResponse.from(
				billRepository.findByCustomerId(customerId, pageable), this::toResponse);
	}

	@Transactional(readOnly = true)
	public com.example.project.response.PagedResponse<BillResponse> findMine(String email, Pageable pageable) {
		return com.example.project.response.PagedResponse.from(
				billRepository.findByCustomerUserEmail(email, pageable), this::toResponse);
	}

	public Bill getBill(Long id) {
		return billRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
	}

	private BigDecimal computeTariffAmount(Tariff tariff, BigDecimal consumption) {
		if (tariff.getTariffType() == TariffType.FLAT) {
			return scale(consumption.multiply(tariff.getRatePerUnit()));
		}
		BigDecimal amount = BigDecimal.ZERO;
		for (com.example.project.entity.TariffTier tier : tariff.getTiers()) {
			BigDecimal from = tier.getFromUnit();
			if (consumption.compareTo(from) <= 0) {
				continue;
			}
			BigDecimal upper = tier.getToUnit() != null ? consumption.min(tier.getToUnit()) : consumption;
			BigDecimal unitsInTier = upper.subtract(from);
			if (unitsInTier.compareTo(BigDecimal.ZERO) > 0) {
				amount = amount.add(unitsInTier.multiply(tier.getRatePerUnit()));
			}
		}
		return scale(amount);
	}

	private String buildReference(String meterNumber, int year, int month) {
		return String.format("BILL-%d%02d-%s", year, month, meterNumber);
	}

	private String billProcessedMessage(Bill bill) {
		return String.format(
				"Your %02d/%d utility bill has been successfully processed.%n"
				+ "Reference: %s%n"
				+ "Consumption: %s units%n"
				+ "Tariff: %s FRW | Service charge: %s FRW | Tax: %s FRW%n"
				+ "Total due: %s FRW | Due date: %s",
				bill.getBillingMonth(), bill.getBillingYear(), bill.getBillReference(),
				bill.getConsumption().toPlainString(), bill.getTariffAmount().toPlainString(),
				bill.getServiceCharge().toPlainString(), bill.getTaxAmount().toPlainString(),
				bill.getTotalAmount().toPlainString(), bill.getDueDate());
	}

	private BigDecimal scale(BigDecimal value) {
		return value.setScale(2, RoundingMode.HALF_UP);
	}

	public BillResponse toResponse(Bill b) {
		return BillResponse.builder()
				.id(b.getId())
				.billReference(b.getBillReference())
				.customerId(b.getCustomer().getId())
				.customerName(b.getCustomer().getFullName())
				.meterId(b.getMeter().getId())
				.meterNumber(b.getMeter().getMeterNumber())
				.billingMonth(b.getBillingMonth())
				.billingYear(b.getBillingYear())
				.consumption(b.getConsumption())
				.tariffAmount(b.getTariffAmount())
				.serviceCharge(b.getServiceCharge())
				.taxAmount(b.getTaxAmount())
				.penaltyAmount(b.getPenaltyAmount())
				.totalAmount(b.getTotalAmount())
				.amountPaid(b.getAmountPaid())
				.outstandingBalance(b.getOutstandingBalance())
				.status(b.getStatus())
				.dueDate(b.getDueDate())
				.approvedBy(b.getApprovedBy())
				.createdAt(b.getCreatedAt())
				.build();
	}
}
