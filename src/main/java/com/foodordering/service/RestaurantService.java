package com.foodordering.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.foodordering.entity.MenuItem;
import com.foodordering.entity.Restaurant;
import com.foodordering.exception.DuplicateDataException;
import com.foodordering.exception.IdNotFoundException;
import com.foodordering.exception.InvalidDataException;
import com.foodordering.repository.MenuItemRepository;
import com.foodordering.repository.OrderRepository;
import com.foodordering.repository.RestaurantRepository;
import com.foodordering.response.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;

    public ResponseStructure<Restaurant> saveRestaurant(Restaurant restaurant) {
        if (restaurantRepository.existsByNameIgnoreCaseAndLocationIgnoreCase(
                restaurant.getName(), restaurant.getLocation())) {
            throw new DuplicateDataException("Restaurant already exists at this location");
        }

        ResponseStructure<Restaurant> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("Restaurant added successfully");
        response.setData(restaurantRepository.save(restaurant));
        return response;
    }

    public ResponseStructure<List<Restaurant>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        if (restaurants.isEmpty()) {
            throw new IdNotFoundException("No restaurants available");
        }
        ResponseStructure<List<Restaurant>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurants fetched successfully");
        response.setData(restaurants);
        return response;
    }

    public ResponseStructure<Restaurant> getRestaurantById(Integer id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + id + " not found"));
        ResponseStructure<Restaurant> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurant found successfully");
        response.setData(restaurant);
        return response;
    }

    public ResponseStructure<Restaurant> updateRestaurant(Integer id, Restaurant restaurant) {
        Restaurant existing = restaurantRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + id + " not found"));

        existing.setName(restaurant.getName());
        existing.setLocation(restaurant.getLocation());
        existing.setRating(restaurant.getRating());
        existing.setVenue(restaurant.getVenue());

        ResponseStructure<Restaurant> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurant updated successfully");
        response.setData(restaurantRepository.save(existing));
        return response;
    }

    public ResponseStructure<String> deleteRestaurant(Integer id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + id + " not found"));

        if (menuItemRepository.countByRestaurantId(id) > 0 || orderRepository.existsByRestaurantId(id)) {
            throw new InvalidDataException(
                    "Restaurant cannot be deleted because menu items or order history still reference it");
        }

        restaurantRepository.delete(restaurant);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurant deleted successfully");
        response.setData("Restaurant ID " + id + " deleted successfully");
        return response;
    }

    public ResponseStructure<List<Restaurant>> getByName(String name) {
        Restaurant restaurant = restaurantRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with name " + name + " not found"));
        ResponseStructure<List<Restaurant>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurant found successfully");
        response.setData(List.of(restaurant));
        return response;
    }

    public ResponseStructure<List<Restaurant>> getByLocation(String location) {
        List<Restaurant> restaurants = restaurantRepository.findByLocationIgnoreCase(location);
        if (restaurants.isEmpty()) {
            throw new IdNotFoundException("No restaurants found at " + location);
        }
        ResponseStructure<List<Restaurant>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurants found successfully");
        response.setData(restaurants);
        return response;
    }

    public ResponseStructure<List<Restaurant>> getByRatingGreaterThan(Double rating) {
        List<Restaurant> restaurants = restaurantRepository.findByRatingGreaterThan(rating);
        if (restaurants.isEmpty()) {
            throw new IdNotFoundException("No restaurants found with rating greater than " + rating);
        }
        ResponseStructure<List<Restaurant>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurants found successfully");
        response.setData(restaurants);
        return response;
    }

    public ResponseStructure<List<MenuItem>> getMenuItems(Integer restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + restaurantId + " not found"));

        List<MenuItem> menuItems = menuItemRepository.findByRestaurantId(restaurantId);
        if (menuItems.isEmpty()) {
            throw new IdNotFoundException("No menu items found for this restaurant");
        }

        ResponseStructure<List<MenuItem>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Restaurant menu fetched successfully");
        response.setData(menuItems);
        return response;
    }
}
