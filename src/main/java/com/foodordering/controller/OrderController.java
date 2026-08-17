package com.foodordering.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodordering.entity.Order;
import com.foodordering.entity.OrderStatus;
import com.foodordering.response.ResponseStructure;
import com.foodordering.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@SuppressWarnings("unused")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<ResponseStructure<Order>> placeOrder(
			@Valid @RequestBody Order order) {

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(orderService.placeOrder(order));
	}

	@GetMapping
	public ResponseEntity<ResponseStructure<List<Order>>> getAllOrders() {

		return ResponseEntity.ok(orderService.getAllOrders());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ResponseStructure<Order>> getOrderById(
			@PathVariable Integer id) {

		return ResponseEntity.ok(orderService.getOrderById(id));
	}

	@GetMapping("/customer/{customerId}")
	public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByCustomer(
			@PathVariable Integer customerId) {

		return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
	}

	@GetMapping("/restaurant/{restaurantId}")
	public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByRestaurant(
			@PathVariable Integer restaurantId) {

		return ResponseEntity.ok(orderService.getOrdersByRestaurant(restaurantId));
	}

	@GetMapping("/status/{status}")
	public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByStatus(
			@PathVariable OrderStatus status) {

		return ResponseEntity.ok(orderService.getOrdersByStatus(status));
	}

	@GetMapping("/date/{date}")
	public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByDate(
			@PathVariable LocalDate date) {

		return ResponseEntity.ok(orderService.getOrdersByDate(date));
	}

	@PutMapping("/{id}/status")
	public ResponseEntity<ResponseStructure<Order>> updateOrderStatus(
			@PathVariable Integer id,
			@RequestBody Order order) {

		return ResponseEntity.ok(
				orderService.updateOrderStatus(id, order.getStatus()));
	}

	@PutMapping("/{id}/cancel")
	public ResponseEntity<ResponseStructure<Order>> cancelOrder(
			@PathVariable Integer id) {

		return ResponseEntity.ok(orderService.cancelOrder(id));
	}
}