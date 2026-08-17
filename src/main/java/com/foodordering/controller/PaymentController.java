package com.foodordering.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodordering.entity.Payment;
import com.foodordering.entity.PaymentMethod;
import com.foodordering.entity.PaymentStatus;
import com.foodordering.response.ResponseStructure;
import com.foodordering.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

	private final PaymentService paymentService;

	@GetMapping
	public ResponseEntity<ResponseStructure<List<Payment>>> getAllPayments() {
		return ResponseEntity.ok(paymentService.getAllPayments());
	}


	@GetMapping("/{id}")
	public ResponseEntity<ResponseStructure<Payment>> getPaymentById(
			@PathVariable Integer id) {

		return ResponseEntity.ok(paymentService.getPaymentById(id));
	}

	@GetMapping("/order/{orderId}")
	public ResponseEntity<ResponseStructure<Payment>> getPaymentByOrder(
			@PathVariable Integer orderId) {

		return ResponseEntity.ok(paymentService.getPaymentByOrder(orderId));
	}

	@GetMapping("/status/{status}")
	public ResponseEntity<ResponseStructure<List<Payment>>> getPaymentByStatus(
			@PathVariable PaymentStatus status) {

		return ResponseEntity.ok(paymentService.getPaymentByStatus(status));
	}

	@GetMapping("/method/{method}")
	public ResponseEntity<ResponseStructure<List<Payment>>> getPaymentByMethod(
			@PathVariable PaymentMethod method) {

		return ResponseEntity.ok(paymentService.getPaymentByMethod(method));
	}

	@PutMapping("/{id}/status")
	public ResponseEntity<ResponseStructure<Payment>> updatePaymentStatus(
			@PathVariable Integer id,
			@RequestBody Payment payment) {

		return ResponseEntity.ok(
				paymentService.updatePaymentStatus(id, payment.getStatus()));
	}
}