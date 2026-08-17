package com.foodordering.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodordering.entity.Order;
import com.foodordering.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Integer> {

	List<Order> findByCustomerId(Integer customerId);

	List<Order> findByRestaurantId(Integer restaurantId);

	List<Order> findByStatus(OrderStatus status);

	List<Order> findByOrderDateBetween(
			LocalDateTime startDate,
			LocalDateTime endDate);

	List<Order> findByCustomerIdAndStatus(
			Integer customerId,
			OrderStatus status);

	List<Order> findByRestaurantIdAndStatus(
			Integer restaurantId,
			OrderStatus status);

	boolean existsByCustomerIdAndStatus(
			Integer customerId,
			OrderStatus status);

	boolean existsByRestaurantId(Integer restaurantId);

	boolean existsByCustomerIdAndStatusIn(
			Integer customerId,
			List<OrderStatus> statuses);
}