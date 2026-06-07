package com.example.project.service;

import com.example.project.dto.PaymentReceipt;
import com.example.project.dto.request.PaymentRequest;
import com.example.project.dto.response.PaymentResponse;
import com.example.project.entity.Bill;
import com.example.project.entity.Payment;
import com.example.project.entity.enums.BillStatus;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ForbiddenException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.BillRepository;
import com.example.project.repository.PaymentRepository;
import com.example.project.response.PagedResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Set;

// Records payments (the bill update runs in a database stored procedure).
@Service
@RequiredArgsConstructor
public class PaymentService {

	private static final Set<BillStatus> PAYABLE =
			EnumSet.of(BillStatus.APPROVED, BillStatus.PARTIALLY_PAID, BillStatus.OVERDUE);

	private final PaymentRepository paymentRepository;
	private final BillRepository billRepository;
	private final EmailService emailService;
	private final JdbcTemplate jdbcTemplate;

	@PersistenceContext
	private EntityManager entityManager;

	/** Finance/admin records a payment against any bill. */
	@Transactional
	public PaymentResponse record(PaymentRequest request, String recordedBy) {
		Bill bill = billRepository.findByBillReference(request.getBillReference())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Bill not found with reference: " + request.getBillReference()));
		return process(bill, request, recordedBy);
	}

	/** A customer pays one of their own bills (ownership is enforced). */
	@Transactional
	public PaymentResponse recordOwnPayment(PaymentRequest request, String customerEmail) {
		Bill bill = billRepository.findByBillReference(request.getBillReference())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Bill not found with reference: " + request.getBillReference()));
		boolean ownsBill = bill.getCustomer().getUser() != null
				&& customerEmail.equals(bill.getCustomer().getUser().getEmail());
		if (!ownsBill) {
			throw new ForbiddenException("You can only pay your own bills.");
		}
		return process(bill, request, customerEmail);
	}

	private PaymentResponse process(Bill bill, PaymentRequest request, String recordedBy) {
		if (bill.getStatus() == BillStatus.PAID) {
			throw new BadRequestException("This bill is already fully paid");
		}
		if (bill.getStatus() == BillStatus.PENDING) {
			throw new BadRequestException("This bill must be approved before payments can be recorded");
		}
		if (!PAYABLE.contains(bill.getStatus())) {
			throw new BadRequestException("This bill cannot accept payments (status: " + bill.getStatus() + ")");
		}

		BigDecimal amount = scale(request.getAmountPaid());
		if (amount.compareTo(bill.getOutstandingBalance()) > 0) {
			throw new BadRequestException("Amount paid (" + amount + ") exceeds the outstanding balance of "
					+ bill.getOutstandingBalance());
		}

		// Record the payment.
		long seq = paymentRepository.countByBillId(bill.getId()) + 1;
		Payment payment = Payment.builder()
				.paymentReference(String.format("PAY-%d-%d", bill.getId(), seq))
				.bill(bill)
				.amountPaid(amount)
				.paymentMethod(request.getPaymentMethod())
				.paymentDate(request.getPaymentDate())
				.recordedBy(recordedBy)
				.build();
		payment = paymentRepository.save(payment);
		entityManager.flush(); // ensure the payment row is persisted before the DB routine runs

		// Task 6: the database stored procedure updates amount paid, outstanding balance and status.
		// Updating the bill to PAID also fires the AFTER-UPDATE trigger that notifies the customer.
		jdbcTemplate.queryForObject("SELECT fn_apply_payment(?, ?)", String.class, bill.getId(), amount);

		// Reload the bill so the in-memory entity reflects the values written by the DB routine.
		entityManager.refresh(bill);

		// Email the customer a detailed receipt for every payment (partial or full),
		// including how many days remain before a late penalty may apply.
		boolean fullyPaid = bill.getStatus() == BillStatus.PAID;
		long daysToPenalty = ChronoUnit.DAYS.between(LocalDate.now(), bill.getDueDate());
		PaymentReceipt receipt = new PaymentReceipt(
				bill.getCustomer().getFullName(),
				bill.getBillReference(),
				String.format("%02d/%d", bill.getBillingMonth(), bill.getBillingYear()),
				amount,
				bill.getTotalAmount(),
				bill.getAmountPaid(),
				bill.getOutstandingBalance(),
				fullyPaid,
				bill.getDueDate(),
				daysToPenalty);
		emailService.sendPaymentReceipt(bill.getCustomer().getEmail(), receipt);

		return toResponse(payment, bill);
	}

	@Transactional(readOnly = true)
	public PagedResponse<PaymentResponse> findByCustomer(Long customerId, Pageable pageable) {
		return PagedResponse.from(paymentRepository.findByBillCustomerId(customerId, pageable),
				p -> toResponse(p, p.getBill()));
	}

	@Transactional(readOnly = true)
	public PagedResponse<PaymentResponse> findMine(String email, Pageable pageable) {
		return PagedResponse.from(paymentRepository.findByBillCustomerUserEmail(email, pageable),
				p -> toResponse(p, p.getBill()));
	}

	@Transactional(readOnly = true)
	public PagedResponse<PaymentResponse> findAll(Pageable pageable) {
		return PagedResponse.from(paymentRepository.findAll(pageable), p -> toResponse(p, p.getBill()));
	}

	private BigDecimal scale(BigDecimal value) {
		return value.setScale(2, RoundingMode.HALF_UP);
	}

	private PaymentResponse toResponse(Payment p, Bill bill) {
		return PaymentResponse.builder()
				.id(p.getId())
				.paymentReference(p.getPaymentReference())
				.billReference(bill.getBillReference())
				.amountPaid(p.getAmountPaid())
				.paymentMethod(p.getPaymentMethod())
				.paymentDate(p.getPaymentDate())
				.billOutstandingBalance(bill.getOutstandingBalance())
				.billStatus(bill.getStatus())
				.recordedBy(p.getRecordedBy())
				.build();
	}
}
