package com.example.project.repository;

import com.example.project.entity.Tax;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Database access for taxes.
@Repository
public interface TaxRepository extends JpaRepository<Tax, Long> {

	boolean existsByName(String name);

	List<Tax> findByActiveTrue();

	/** Currently-applicable tax (most recently effective active tax). */
	Optional<Tax> findFirstByActiveTrueOrderByEffectiveDateDesc();
}
