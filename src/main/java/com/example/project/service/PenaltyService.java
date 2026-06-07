package com.example.project.service;

import com.example.project.dto.request.PenaltyRequest;
import com.example.project.dto.response.PenaltyResponse;
import com.example.project.entity.Penalty;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.PenaltyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// Late-payment penalty configuration.
@Service
@RequiredArgsConstructor
public class PenaltyService {

	private final PenaltyRepository penaltyRepository;

	@Transactional
	public PenaltyResponse create(PenaltyRequest request) {
		if (penaltyRepository.existsByName(request.getName())) {
			throw new DuplicateResourceException("A penalty with this name already exists");
		}
		Penalty penalty = Penalty.builder()
				.name(request.getName())
				.penaltyType(request.getPenaltyType())
				.value(request.getValue())
				.gracePeriodDays(request.getGracePeriodDays())
				.active(true)
				.build();
		return toResponse(penaltyRepository.save(penalty));
	}

	@Transactional
	public PenaltyResponse setActive(Long id, boolean active) {
		Penalty penalty = getPenalty(id);
		penalty.setActive(active);
		return toResponse(penaltyRepository.save(penalty));
	}

	@Transactional(readOnly = true)
	public List<PenaltyResponse> findAll() {
		return penaltyRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public Optional<Penalty> getApplicablePenalty() {
		return penaltyRepository.findFirstByActiveTrueOrderByCreatedAtDesc();
	}

	public Penalty getPenalty(Long id) {
		return penaltyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Penalty not found with id: " + id));
	}

	public PenaltyResponse toResponse(Penalty p) {
		return PenaltyResponse.builder()
				.id(p.getId())
				.name(p.getName())
				.penaltyType(p.getPenaltyType())
				.value(p.getValue())
				.gracePeriodDays(p.getGracePeriodDays())
				.active(p.isActive())
				.build();
	}
}
