package com.foodordering.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodordering.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {

	Optional<Restaurant> findByNameIgnoreCase(String name);

	List<Restaurant> findByLocationIgnoreCase(String location);

	List<Restaurant> findByRatingGreaterThan(Double rating);

	boolean existsByNameIgnoreCaseAndLocationIgnoreCase(String name, String location);
}