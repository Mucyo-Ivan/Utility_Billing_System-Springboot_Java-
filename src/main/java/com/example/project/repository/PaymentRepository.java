package com.example.project.repository;

import com.example.project.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Database access for payments.
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

	List<Payment> findByBillId(Long billId);

	Page<Payment> findByBillCustomerId(Long customerId, Pageable pageable);

	Page<Payment> findByBillCustomerUserEmail(String email, Pageable pageable);

	long countByBillId(Long billId);
}
