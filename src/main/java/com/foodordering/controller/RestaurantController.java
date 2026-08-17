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
import com.foodordering.entity.Restaurant;
import com.foodordering.response.ResponseStructure;
import com.foodordering.service.RestaurantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

	private final RestaurantService restaurantService;

	@PostMapping
	public ResponseEntity<ResponseStructure<Restaurant>> saveRestaurant(
			@Valid @RequestBody Restaurant restaurant) {

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(restaurantService.saveRestaurant(restaurant));
	}

	@GetMapping
	public ResponseEntity<ResponseStructure<List<Restaurant>>> getAllRestaurants() {

		return ResponseEntity.ok(restaurantService.getAllRestaurants());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ResponseStructure<Restaurant>> getRestaurantById(
			@PathVariable Integer id) {

		return ResponseEntity.ok(restaurantService.getRestaurantById(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ResponseStructure<Restaurant>> updateRestaurant(
			@PathVariable Integer id,
			@Valid @RequestBody Restaurant restaurant) {

		return ResponseEntity.ok(restaurantService.updateRestaurant(id, restaurant));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ResponseStructure<String>> deleteRestaurant(
			@PathVariable Integer id) {

		return ResponseEntity.ok(restaurantService.deleteRestaurant(id));
	}

	@GetMapping("/name/{name}")
	public ResponseEntity<ResponseStructure<List<Restaurant>>> getByName(
			@PathVariable String name) {

		return ResponseEntity.ok(restaurantService.getByName(name));
	}

	@GetMapping("/location/{location}")
	public ResponseEntity<ResponseStructure<List<Restaurant>>> getByLocation(
			@PathVariable String location) {

		return ResponseEntity.ok(restaurantService.getByLocation(location));
	}

	@GetMapping("/rating/{rating}")
	public ResponseEntity<ResponseStructure<List<Restaurant>>> getByRating(
			@PathVariable Double rating) {

		return ResponseEntity.ok(restaurantService.getByRatingGreaterThan(rating));
	}

	@GetMapping("/{id}/menu-items")
	public ResponseEntity<ResponseStructure<List<MenuItem>>> getRestaurantMenu(
			@PathVariable Integer id) {

		return ResponseEntity.ok(restaurantService.getMenuItems(id));
	}
}