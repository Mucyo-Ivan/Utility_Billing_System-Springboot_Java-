package com.example.project.repository;

import com.example.project.entity.Penalty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Database access for penalties.
@Repository
public interface PenaltyRepository extends JpaRepository<Penalty, Long> {

	boolean existsByName(String name);

	List<Penalty> findByActiveTrue();

	Optional<Penalty> findFirstByActiveTrueOrderByCreatedAtDesc();
}
