package com.example.project.entity;

import com.example.project.entity.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

// A login account: full name, email, phone, password, status and roles.
@Entity
@Table(name = "users", indexes = {
		@Index(name = "idx_users_email", columnList = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

	@Column(nullable = false)
	private String fullName;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false, length = 10)
	private String phone;

	@Column(nullable = false)
	private String password;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private Status status = Status.ACTIVE;

	/** Whether the account has been verified via the emailed OTP. Login is blocked until true. */
	@Column(nullable = false, columnDefinition = "boolean default false")
	@Builder.Default
	private boolean emailVerified = false;

	/** Number of consecutive failed login attempts; reset to 0 on successful login. */
	@Column(nullable = false, columnDefinition = "integer default 0")
	@Builder.Default
	private int failedLoginAttempts = 0;

	/** When set and in the future, login is blocked until this time (account lockout). */
	private LocalDateTime lockedUntil;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(
			name = "user_roles",
			joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "role_id"))
	@BatchSize(size = 50)
	@Builder.Default
	private Set<Role> roles = new HashSet<>();
}
