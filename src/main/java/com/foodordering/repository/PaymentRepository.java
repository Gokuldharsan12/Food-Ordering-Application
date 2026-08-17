package com.foodordering.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodordering.entity.Payment;
import com.foodordering.entity.PaymentMethod;
import com.foodordering.entity.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

	Optional<Payment> findByOrderId(Integer orderId);

	List<Payment> findByStatus(PaymentStatus status);

	List<Payment> findByMethod(PaymentMethod method);

	boolean existsByOrderId(Integer orderId);
}