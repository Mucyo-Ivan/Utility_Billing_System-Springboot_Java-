package com.example.project.config;

import com.example.project.entity.Role;
import com.example.project.entity.Role.RoleName;
import com.example.project.entity.User;
import com.example.project.entity.enums.Status;
import com.example.project.repository.RoleRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Bootstraps reference data and the Task 6 database routines on startup:
 * seeds the four roles, a default ADMIN account, and the PostgreSQL trigger
 * functions that emit customer notifications on bill generation and full payment.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	// The single official system administrator that the application seeds on first start.
	private static final String ADMIN_NAME = "SYSTEM ADMIN";
	private static final String ADMIN_EMAIL = "mucyoivan25@gmail.com";
	private static final String ADMIN_PASSWORD = "ivan.2008";

	private final RoleRepository roleRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JdbcTemplate jdbcTemplate;

	@Override
	public void run(String... args) {
		seedRoles();
		seedAdmin();
		createDatabaseRoutines();
	}

	private void seedRoles() {
		for (RoleName roleName : RoleName.values()) {
			roleRepository.findByName(roleName).orElseGet(() -> {
				log.info("Seeding role: {}", roleName);
				return roleRepository.save(Role.builder().name(roleName).build());
			});
		}
	}

	private void seedAdmin() {
		if (userRepository.existsByEmail(ADMIN_EMAIL)) {
			return;
		}
		Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
				.orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not seeded"));
		// The official admin is created already verified so it can log in straight away.
		User admin = User.builder()
				.fullName(ADMIN_NAME)
				.email(ADMIN_EMAIL)
				.phone("0780000000")
				.password(passwordEncoder.encode(ADMIN_PASSWORD))
				.status(Status.ACTIVE)
				.emailVerified(true)
				.roles(Set.of(adminRole))
				.build();
		userRepository.save(admin);
		log.info("Seeded official ADMIN account: {}", ADMIN_EMAIL);
	}

	/**
	 * Task 6 — database-level routines (PL/pgSQL):
	 * <ul>
	 *   <li>{@code fn_apply_payment} — stored procedure that updates a bill's amount paid,
	 *       outstanding balance and status (PAID / PARTIALLY_PAID) on payment.</li>
	 *   <li>{@code fn_notify_bill_generated} — AFTER INSERT trigger on bills → inserts a notification.</li>
	 *   <li>{@code fn_notify_bill_paid} — AFTER UPDATE trigger on bills → notifies when status becomes PAID.</li>
	 * </ul>
	 */
	private void createDatabaseRoutines() {
		try {
			// Stored procedure: applies a payment to a bill entirely at the database level.
			jdbcTemplate.execute("""
					CREATE OR REPLACE FUNCTION fn_apply_payment(p_bill_id bigint, p_amount numeric)
					RETURNS varchar AS $$
					DECLARE
					  v_total numeric; v_paid numeric; v_new_paid numeric; v_outstanding numeric; v_status varchar;
					BEGIN
					  SELECT total_amount, amount_paid INTO v_total, v_paid FROM bills WHERE id = p_bill_id FOR UPDATE;
					  v_new_paid := v_paid + p_amount;
					  v_outstanding := v_total - v_new_paid;
					  IF v_outstanding <= 0 THEN
					    v_outstanding := 0; v_status := 'PAID';
					  ELSE
					    v_status := 'PARTIALLY_PAID';
					  END IF;
					  UPDATE bills SET amount_paid = v_new_paid, outstanding_balance = v_outstanding,
					    status = v_status, updated_at = now(), version = version + 1
					  WHERE id = p_bill_id;
					  RETURN v_status;
					END;
					$$ LANGUAGE plpgsql;
					""");
			jdbcTemplate.execute("""
					CREATE OR REPLACE FUNCTION fn_notify_bill_generated() RETURNS trigger AS $$
					DECLARE cname text;
					BEGIN
					  SELECT full_name INTO cname FROM customers WHERE id = NEW.customer_id;
					  INSERT INTO notifications(created_at, updated_at, version, customer_id, bill_id, message, notification_type, read_flag)
					  VALUES (now(), now(), 0, NEW.customer_id, NEW.id,
					    'Dear ' || cname || ', Your ' || to_char(NEW.billing_month, 'FM00') || '/' || NEW.billing_year ||
					    ' utility bill of ' || trim(to_char(NEW.total_amount, 'FM999999990.00')) ||
					    ' FRW has been successfully processed.',
					    'BILL_GENERATED', false);
					  RETURN NEW;
					END;
					$$ LANGUAGE plpgsql;
					""");
			jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_bill_generated ON bills");
			jdbcTemplate.execute("""
					CREATE TRIGGER trg_bill_generated AFTER INSERT ON bills
					FOR EACH ROW EXECUTE FUNCTION fn_notify_bill_generated();
					""");

			jdbcTemplate.execute("""
					CREATE OR REPLACE FUNCTION fn_notify_bill_paid() RETURNS trigger AS $$
					DECLARE cname text;
					BEGIN
					  IF NEW.status = 'PAID' AND (OLD.status IS DISTINCT FROM 'PAID') THEN
					    SELECT full_name INTO cname FROM customers WHERE id = NEW.customer_id;
					    INSERT INTO notifications(created_at, updated_at, version, customer_id, bill_id, message, notification_type, read_flag)
					    VALUES (now(), now(), 0, NEW.customer_id, NEW.id,
					      'Dear ' || cname || ', Your ' || to_char(NEW.billing_month, 'FM00') || '/' || NEW.billing_year ||
					      ' utility bill of ' || trim(to_char(NEW.total_amount, 'FM999999990.00')) ||
					      ' FRW has been fully paid. Thank you.',
					      'BILL_PAID', false);
					  END IF;
					  RETURN NEW;
					END;
					$$ LANGUAGE plpgsql;
					""");
			jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_bill_paid ON bills");
			jdbcTemplate.execute("""
					CREATE TRIGGER trg_bill_paid AFTER UPDATE ON bills
					FOR EACH ROW EXECUTE FUNCTION fn_notify_bill_paid();
					""");
			log.info("Database notification triggers installed (bill generated / bill paid)");
		} catch (Exception ex) {
			log.warn("Could not install notification triggers: {}", ex.getMessage());
		}
	}
}
