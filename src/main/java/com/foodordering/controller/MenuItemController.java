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

import com.foodordering.entity.MenuItem;
import com.foodordering.response.ResponseStructure;
import com.foodordering.service.MenuItemService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

	private final MenuItemService menuItemService;

	@PostMapping
	public ResponseEntity<ResponseStructure<MenuItem>> saveMenuItem(
			@Valid @RequestBody MenuItem menuItem) {

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(menuItemService.saveMenuItem(menuItem));
	}

	@GetMapping
	public ResponseEntity<ResponseStructure<List<MenuItem>>> getAllMenuItems() {

		return ResponseEntity.ok(menuItemService.getAllMenuItems());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ResponseStructure<MenuItem>> getMenuItemById(
			@PathVariable Integer id) {

		return ResponseEntity.ok(menuItemService.getMenuItemById(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ResponseStructure<MenuItem>> updateMenuItem(
			@PathVariable Integer id,
			@Valid @RequestBody MenuItem menuItem) {

		return ResponseEntity.ok(menuItemService.updateMenuItem(id, menuItem));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ResponseStructure<String>> deleteMenuItem(
			@PathVariable Integer id) {

		return ResponseEntity.ok(menuItemService.deleteMenuItem(id));
	}

	@GetMapping("/name/{name}")
	public ResponseEntity<ResponseStructure<List<MenuItem>>> getByName(
			@PathVariable String name) {

		return ResponseEntity.ok(menuItemService.getByName(name));
	}

	@GetMapping("/restaurant/{restaurantId}")
	public ResponseEntity<ResponseStructure<List<MenuItem>>> getByRestaurant(
			@PathVariable Integer restaurantId) {

		return ResponseEntity.ok(menuItemService.getByRestaurant(restaurantId));
	}

	@GetMapping("/sort/price")
	public ResponseEntity<ResponseStructure<List<MenuItem>>> sortByPrice() {

		return ResponseEntity.ok(menuItemService.sortByPrice());
	}
}