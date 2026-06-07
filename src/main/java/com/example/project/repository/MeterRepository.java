package com.example.project.repository;

import com.example.project.entity.Meter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Database access for meters.
@Repository
public interface MeterRepository extends JpaRepository<Meter, Long> {

	Optional<Meter> findByMeterNumber(String meterNumber);

	boolean existsByMeterNumber(String meterNumber);

	List<Meter> findByCustomerId(Long customerId);

	Page<Meter> findByCustomerId(Long customerId, Pageable pageable);
}
