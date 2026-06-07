package com.example.project.service;

import com.example.project.dto.request.TaxRequest;
import com.example.project.dto.response.TaxResponse;
import com.example.project.entity.Tax;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.TaxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// Tax (VAT) configuration.
@Service
@RequiredArgsConstructor
public class TaxService {

	private final TaxRepository taxRepository;

	@Transactional
	public TaxResponse create(TaxRequest request) {
		if (taxRepository.existsByName(request.getName())) {
			throw new DuplicateResourceException("A tax with this name already exists");
		}
		Tax tax = Tax.builder()
				.name(request.getName())
				.ratePercentage(request.getRatePercentage())
				.effectiveDate(request.getEffectiveDate())
				.active(true)
				.build();
		return toResponse(taxRepository.save(tax));
	}

	@Transactional
	public TaxResponse setActive(Long id, boolean active) {
		Tax tax = getTax(id);
		tax.setActive(active);
		return toResponse(taxRepository.save(tax));
	}

	@Transactional(readOnly = true)
	public List<TaxResponse> findAll() {
		return taxRepository.findAll().stream().map(this::toResponse).toList();
	}

	/** Currently applicable tax (most recently effective active tax), or empty if none configured. */
	@Transactional(readOnly = true)
	public Optional<Tax> getApplicableTax() {
		return taxRepository.findFirstByActiveTrueOrderByEffectiveDateDesc();
	}

	public Tax getTax(Long id) {
		return taxRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Tax not found with id: " + id));
	}

	public TaxResponse toResponse(Tax t) {
		return TaxResponse.builder()
				.id(t.getId())
				.name(t.getName())
				.ratePercentage(t.getRatePercentage())
				.effectiveDate(t.getEffectiveDate())
				.active(t.isActive())
				.build();
	}
}
