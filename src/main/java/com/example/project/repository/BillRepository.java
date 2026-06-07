package com.example.project.repository;

import com.example.project.entity.Bill;
import com.example.project.entity.enums.BillStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Database access for bills.
@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

	Optional<Bill> findByBillReference(String billReference);

	boolean existsByMeterIdAndBillingMonthAndBillingYear(Long meterId, int billingMonth, int billingYear);

	Page<Bill> findByCustomerId(Long customerId, Pageable pageable);

	Page<Bill> findByCustomerUserEmail(String email, Pageable pageable);

	Page<Bill> findByStatus(BillStatus status, Pageable pageable);

	/** Open bills past their due date — used to apply late penalties. */
	List<Bill> findByStatusInAndDueDateBefore(List<BillStatus> statuses, LocalDate date);
}
