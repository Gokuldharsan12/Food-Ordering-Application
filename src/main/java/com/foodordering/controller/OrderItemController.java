package com.foodordering.controller;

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

import com.foodordering.entity.OrderItem;
import com.foodordering.response.ResponseStructure;
import com.foodordering.service.OrderItemService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders/{orderId}/items")
@RequiredArgsConstructor
public class OrderItemController {

	private final OrderItemService orderItemService;

	@PostMapping
	public ResponseEntity<ResponseStructure<OrderItem>> addItemToOrder(
			@PathVariable Integer orderId,
			@Valid @RequestBody OrderItem orderItem) {

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(orderItemService.addItemToOrder(orderId, orderItem));
	}

	@GetMapping
	public ResponseEntity<ResponseStructure<List<OrderItem>>> getOrderItems(
			@PathVariable Integer orderId) {

		return ResponseEntity.ok(orderItemService.getOrderItems(orderId));
	}

	@PutMapping("/{itemId}")
	public ResponseEntity<ResponseStructure<OrderItem>> updateQuantity(
			@PathVariable Integer orderId,
			@PathVariable Integer itemId,
			@Valid @RequestBody OrderItem orderItem) {

		return ResponseEntity.ok(
				orderItemService.updateQuantity(
						orderId,
						itemId,
						orderItem.getQuantity()));
	}

	@DeleteMapping("/{itemId}")
	public ResponseEntity<ResponseStructure<String>> removeItem(
			@PathVariable Integer orderId,
			@PathVariable Integer itemId) {

		return ResponseEntity.ok(
				orderItemService.removeItem(orderId, itemId));
	}
}