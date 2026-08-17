package com.foodordering.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodordering.entity.MenuItem;

public interface MenuItemRepository extends JpaRepository<MenuItem, Integer> {

	List<MenuItem> findByNameIgnoreCase(String name);

	List<MenuItem> findByRestaurantId(Integer restaurantId);

	List<MenuItem> findByRestaurantIdAndAvailabilityTrue(Integer restaurantId);

	List<MenuItem> findByAvailabilityTrue();

	List<MenuItem> findAllByOrderByPriceAsc();

	boolean existsByNameIgnoreCaseAndRestaurantId(String name, Integer restaurantId);

long countByRestaurantId(Integer restaurantId);
}