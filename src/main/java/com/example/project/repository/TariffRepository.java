package com.example.project.repository;

import com.example.project.entity.Tariff;
import com.example.project.entity.enums.UtilityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

// Database access for tariffs, including the 'tariff in force' lookup.
@Repository
public interface TariffRepository extends JpaRepository<Tariff, Long> {

	/**
	 * The tariff in force for a utility on a given date: active, already effective,
	 * highest version. Enforces "new tariffs apply only to future billing cycles".
	 */
	@Query("SELECT t FROM Tariff t WHERE t.utilityType = :type AND t.active = true "
			+ "AND t.effectiveDate <= :onDate ORDER BY t.effectiveDate DESC, t.tariffVersion DESC")
	java.util.List<Tariff> findApplicable(@Param("type") UtilityType type, @Param("onDate") LocalDate onDate);

	@Query("SELECT COALESCE(MAX(t.tariffVersion), 0) FROM Tariff t WHERE t.utilityType = :type")
	int findMaxVersion(@Param("type") UtilityType type);

	Optional<Tariff> findFirstByUtilityTypeAndActiveTrueOrderByTariffVersionDesc(UtilityType utilityType);
}
