package com.foodordering.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodordering.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

	List<OrderItem> findByOrderId(Integer orderId);

	List<OrderItem> findByMenuItemId(Integer menuItemId);

	Optional<OrderItem> findByIdAndOrderId(
			Integer id,
			Integer orderId);

	boolean existsByOrderIdAndMenuItemId(
			Integer orderId,
			Integer menuItemId);

	long countByOrderId(Integer orderId);
}