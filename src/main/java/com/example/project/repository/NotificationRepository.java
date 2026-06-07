package com.example.project.repository;

import com.example.project.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Database access for notifications.
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

	Page<Notification> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);

	Page<Notification> findByCustomerUserEmailOrderByCreatedAtDesc(String email, Pageable pageable);
}
