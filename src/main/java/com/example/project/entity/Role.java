package com.example.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// A system role (ADMIN, OPERATOR, FINANCE, CUSTOMER) that can be granted to users.
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseEntity {

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, unique = true, length = 50)
	private RoleName name;

	public enum RoleName {
		ROLE_ADMIN,     // configure tariffs/taxes/penalties, approve bills, manage users
		ROLE_OPERATOR,  // capture meter readings
		ROLE_FINANCE,   // approve bills and record payments
		ROLE_CUSTOMER   // view own bills and payment history
	}
}
