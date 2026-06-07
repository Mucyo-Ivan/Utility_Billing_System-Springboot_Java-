package com.example.project.service;

import com.example.project.dto.request.TariffRequest;
import com.example.project.dto.request.TariffTierRequest;
import com.example.project.dto.response.TariffResponse;
import com.example.project.entity.Tariff;
import com.example.project.entity.TariffTier;
import com.example.project.entity.enums.TariffType;
import com.example.project.entity.enums.UtilityType;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.TariffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Tariff configuration with versioning and the applicable-tariff lookup.
@Service
@RequiredArgsConstructor
public class TariffService {

	private final TariffRepository tariffRepository;

	@Transactional
	public TariffResponse create(TariffRequest request) {
		// Rule: new tariffs apply only to FUTURE billing cycles.
		if (request.getEffectiveDate().isBefore(LocalDate.now())) {
			throw new BadRequestException("Effective date cannot be in the past — tariffs apply to future cycles only");
		}
		validateShape(request);

		// Rule: tariffs are versioned (auto-incrementing per utility type).
		int nextVersion = tariffRepository.findMaxVersion(request.getUtilityType()) + 1;

		Tariff tariff = Tariff.builder()
				.utilityType(request.getUtilityType())
				.tariffType(request.getTariffType())
				.ratePerUnit(request.getTariffType() == TariffType.FLAT ? request.getRatePerUnit() : null)
				.fixedServiceCharge(request.getFixedServiceCharge() != null
						? request.getFixedServiceCharge() : BigDecimal.ZERO)
				.tariffVersion(nextVersion)
				.effectiveDate(request.getEffectiveDate())
				.active(true)
				.build();

		if (request.getTariffType() == TariffType.TIERED) {
			for (TariffTierRequest t : request.getTiers()) {
				tariff.getTiers().add(TariffTier.builder()
						.tariff(tariff)
						.fromUnit(t.getFromUnit())
						.toUnit(t.getToUnit())
						.ratePerUnit(t.getRatePerUnit())
						.build());
			}
		}
		return toResponse(tariffRepository.save(tariff));
	}

	@Transactional
	public TariffResponse setActive(Long id, boolean active) {
		Tariff tariff = getTariff(id);
		tariff.setActive(active);
		return toResponse(tariffRepository.save(tariff));
	}

	@Transactional(readOnly = true)
	public List<TariffResponse> findAll() {
		return tariffRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public TariffResponse findById(Long id) {
		return toResponse(getTariff(id));
	}

	/** The tariff in force for a utility on a date — used by bill generation. */
	@Transactional(readOnly = true)
	public Tariff getApplicableTariff(UtilityType type, LocalDate onDate) {
		List<Tariff> applicable = tariffRepository.findApplicable(type, onDate);
		if (applicable.isEmpty()) {
			throw new BadRequestException("No active tariff configured for " + type
					+ " effective on or before " + onDate);
		}
		return applicable.get(0);
	}

	public Tariff getTariff(Long id) {
		return tariffRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Tariff not found with id: " + id));
	}

	private void validateShape(TariffRequest request) {
		if (request.getTariffType() == TariffType.FLAT) {
			if (request.getRatePerUnit() == null) {
				throw new BadRequestException("ratePerUnit is required for FLAT tariffs");
			}
		} else {
			if (request.getTiers() == null || request.getTiers().isEmpty()) {
				throw new BadRequestException("At least one tier is required for TIERED tariffs");
			}
		}
	}

	public TariffResponse toResponse(Tariff t) {
		List<TariffResponse.Tier> tiers = t.getTiers().stream()
				.map(x -> TariffResponse.Tier.builder()
						.fromUnit(x.getFromUnit())
						.toUnit(x.getToUnit())
						.ratePerUnit(x.getRatePerUnit())
						.build())
				.toList();
		return TariffResponse.builder()
				.id(t.getId())
				.utilityType(t.getUtilityType())
				.tariffType(t.getTariffType())
				.ratePerUnit(t.getRatePerUnit())
				.fixedServiceCharge(t.getFixedServiceCharge())
				.version(t.getTariffVersion())
				.effectiveDate(t.getEffectiveDate())
				.active(t.isActive())
				.tiers(tiers)
				.build();
	}
}
