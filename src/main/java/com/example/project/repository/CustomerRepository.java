package com.example.project.repository;

import com.example.project.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Database access for customers.
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

	Optional<Customer> findByNationalId(String nationalId);

	boolean existsByNationalId(String nationalId);

	boolean existsByEmail(String email);

	Optional<Customer> findByUserEmail(String email);

	Page<Customer> findByFullNameContainingIgnoreCaseOrNationalIdContainingIgnoreCase(
			String fullName, String nationalId, Pageable pageable);
}
