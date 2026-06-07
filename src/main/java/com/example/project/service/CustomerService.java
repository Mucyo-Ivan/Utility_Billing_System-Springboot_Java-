package com.example.project.service;

import com.example.project.dto.request.CustomerRequest;
import com.example.project.dto.request.ProfileUpdateRequest;
import com.example.project.dto.response.CustomerResponse;
import com.example.project.entity.Customer;
import com.example.project.entity.User;
import com.example.project.entity.enums.Status;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.CustomerRepository;
import com.example.project.repository.UserRepository;
import com.example.project.response.PagedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

// Customer management plus the customer's own profile self-service.
@Service
@RequiredArgsConstructor
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final UserRepository userRepository;

	@Transactional
	public CustomerResponse create(CustomerRequest request) {
		if (customerRepository.existsByNationalId(request.getNationalId())) {
			throw new DuplicateResourceException("A customer with this National ID already exists");
		}
		if (customerRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateResourceException("A customer with this email already exists");
		}
		Customer customer = Customer.builder()
				.fullName(request.getFullName())
				.nationalId(request.getNationalId())
				.email(request.getEmail())
				.phone(request.getPhone())
				.address(request.getAddress())
				.status(request.getStatus() != null ? request.getStatus() : Status.ACTIVE)
				.user(resolveUser(request.getUserId()))
				.build();
		return toResponse(customerRepository.save(customer));
	}

	@Transactional
	public CustomerResponse update(Long id, CustomerRequest request) {
		Customer customer = getCustomer(id);
		if (!customer.getNationalId().equals(request.getNationalId())
				&& customerRepository.existsByNationalId(request.getNationalId())) {
			throw new DuplicateResourceException("A customer with this National ID already exists");
		}
		customer.setFullName(request.getFullName());
		customer.setNationalId(request.getNationalId());
		customer.setEmail(request.getEmail());
		customer.setPhone(request.getPhone());
		customer.setAddress(request.getAddress());
		if (request.getStatus() != null) {
			customer.setStatus(request.getStatus());
		}
		if (request.getUserId() != null) {
			customer.setUser(resolveUser(request.getUserId()));
		}
		return toResponse(customerRepository.save(customer));
	}

	@Transactional(readOnly = true)
	public CustomerResponse findById(Long id) {
		return toResponse(getCustomer(id));
	}

	/** Returns the customer profile linked to the logged-in user's account. */
	@Transactional(readOnly = true)
	public CustomerResponse getMyProfile(String email) {
		return toResponse(getMyCustomer(email));
	}

	/** Lets the logged-in customer update their own name/phone/address. */
	@Transactional
	public CustomerResponse updateMyProfile(String email, ProfileUpdateRequest request) {
		Customer customer = getMyCustomer(email);
		if (request.getFullName() != null) {
			customer.setFullName(request.getFullName());
		}
		if (request.getPhone() != null) {
			customer.setPhone(request.getPhone());
		}
		if (request.getAddress() != null) {
			customer.setAddress(request.getAddress());
		}
		return toResponse(customerRepository.save(customer));
	}

	private Customer getMyCustomer(String email) {
		return customerRepository.findByUserEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException(
						"No customer profile is linked to your account yet. Please contact support."));
	}

	@Transactional(readOnly = true)
	public PagedResponse<CustomerResponse> findAll(Pageable pageable, String search) {
		if (StringUtils.hasText(search)) {
			return PagedResponse.from(
					customerRepository.findByFullNameContainingIgnoreCaseOrNationalIdContainingIgnoreCase(
							search, search, pageable), this::toResponse);
		}
		return PagedResponse.from(customerRepository.findAll(pageable), this::toResponse);
	}

	@Transactional
	public void delete(Long id) {
		customerRepository.delete(getCustomer(id));
	}

	/** Shared lookup used by other services; ensures the customer exists. */
	public Customer getCustomer(Long id) {
		return customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
	}

	private User resolveUser(Long userId) {
		if (userId == null) {
			return null;
		}
		return userRepository.findById(userId)
				.orElseThrow(() -> new BadRequestException("Linked user not found with id: " + userId));
	}

	public CustomerResponse toResponse(Customer c) {
		return CustomerResponse.builder()
				.id(c.getId())
				.fullName(c.getFullName())
				.nationalId(c.getNationalId())
				.email(c.getEmail())
				.phone(c.getPhone())
				.address(c.getAddress())
				.status(c.getStatus())
				.userId(c.getUser() != null ? c.getUser().getId() : null)
				.createdAt(c.getCreatedAt())
				.updatedAt(c.getUpdatedAt())
				.build();
	}
}
