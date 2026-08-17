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

import com.foodordering.entity.Customer;
import com.foodordering.response.ResponseStructure;
import com.foodordering.service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

	private final CustomerService customerService;

	@PostMapping
	public ResponseEntity<ResponseStructure<Customer>> saveCustomer(
			@Valid @RequestBody Customer customer) {

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(customerService.saveCustomer(customer));
	}

	@GetMapping
	public ResponseEntity<ResponseStructure<List<Customer>>> getAllCustomers() {

		return ResponseEntity.ok(customerService.getAllCustomers());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ResponseStructure<Customer>> getCustomerById(
			@PathVariable Integer id) {

		return ResponseEntity.ok(customerService.getCustomerById(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ResponseStructure<Customer>> updateCustomer(
			@PathVariable Integer id,
			@Valid @RequestBody Customer customer) {

		return ResponseEntity.ok(customerService.updateCustomer(id, customer));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ResponseStructure<String>> deleteCustomer(
			@PathVariable Integer id) {

		return ResponseEntity.ok(customerService.deleteCustomer(id));
	}

	@GetMapping("/name/{name}")
	public ResponseEntity<ResponseStructure<List<Customer>>> getByName(
			@PathVariable String name) {

		return ResponseEntity.ok(customerService.getByName(name));
	}

	@GetMapping("/email/{email}")
	public ResponseEntity<ResponseStructure<Customer>> getByEmail(
			@PathVariable String email) {

		return ResponseEntity.ok(customerService.getByEmail(email));
	}

	@GetMapping("/contact/{contact}")
	public ResponseEntity<ResponseStructure<Customer>> getByContact(
			@PathVariable String contact) {

		return ResponseEntity.ok(customerService.getByContact(contact));
	}
}