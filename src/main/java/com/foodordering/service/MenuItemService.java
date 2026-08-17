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
import com.foodordering.repository.RestaurantRepository;
import com.foodordering.response.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public ResponseStructure<MenuItem> saveMenuItem(MenuItem menuItem) {
        if (menuItem.getPrice() == null || menuItem.getPrice() < 0) {
            throw new InvalidDataException("Menu item price cannot be negative");
        }
        if (menuItem.getRestaurant() == null || menuItem.getRestaurant().getId() == null) {
            throw new InvalidDataException("Menu item must contain a restaurant");
        }
        if (!Boolean.TRUE.equals(menuItem.getAvailability())) {
            throw new InvalidDataException("Menu item cannot be added if it is unavailable");
        }

        Integer restaurantId = menuItem.getRestaurant().getId();
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + restaurantId + " not found"));

        if (menuItemRepository.existsByNameIgnoreCaseAndRestaurantId(menuItem.getName(), restaurantId)) {
            throw new DuplicateDataException("Menu item already exists in this restaurant");
        }

        menuItem.setRestaurant(restaurant);

        ResponseStructure<MenuItem> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("Menu item added successfully");
        response.setData(menuItemRepository.save(menuItem));
        return response;
    }

    public ResponseStructure<List<MenuItem>> getAllMenuItems() {
        List<MenuItem> menuItems = menuItemRepository.findAll();
        if (menuItems.isEmpty()) {
            throw new IdNotFoundException("No menu items available");
        }
        ResponseStructure<List<MenuItem>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Menu items fetched successfully");
        response.setData(menuItems);
        return response;
    }

    public ResponseStructure<MenuItem> getMenuItemById(Integer id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Menu item with ID " + id + " not found"));
        ResponseStructure<MenuItem> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Menu item found successfully");
        response.setData(menuItem);
        return response;
    }

    public ResponseStructure<MenuItem> updateMenuItem(Integer id, MenuItem menuItem) {
        MenuItem existing = menuItemRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Menu item with ID " + id + " not found"));

        if (menuItem.getPrice() == null || menuItem.getPrice() < 0) {
            throw new InvalidDataException("Price cannot be negative");
        }
        if (menuItem.getAvailability() == null) {
            throw new InvalidDataException("Availability must be provided");
        }

        existing.setPrice(menuItem.getPrice());
        existing.setAvailability(menuItem.getAvailability());

        ResponseStructure<MenuItem> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Menu item updated successfully");
        response.setData(menuItemRepository.save(existing));
        return response;
    }

    public ResponseStructure<String> deleteMenuItem(Integer id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Menu item with ID " + id + " not found"));
        menuItemRepository.delete(menuItem);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Menu item deleted successfully");
        response.setData("Menu item ID " + id + " deleted successfully");
        return response;
    }

    public ResponseStructure<List<MenuItem>> getByName(String name) {
        List<MenuItem> menuItems = menuItemRepository.findByNameIgnoreCase(name);
        if (menuItems.isEmpty()) {
            throw new IdNotFoundException("Menu item with name " + name + " not found");
        }
        ResponseStructure<List<MenuItem>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Menu items found successfully");
        response.setData(menuItems);
        return response;
    }

    public ResponseStructure<List<MenuItem>> getByRestaurant(Integer restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + restaurantId + " not found"));

        List<MenuItem> menuItems = menuItemRepository.findByRestaurantId(restaurantId);
        if (menuItems.isEmpty()) {
            throw new IdNotFoundException("No menu items found");
        }
        ResponseStructure<List<MenuItem>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Menu items fetched successfully");
        response.setData(menuItems);
        return response;
    }

    public ResponseStructure<List<MenuItem>> sortByPrice() {
        List<MenuItem> menuItems = menuItemRepository.findAllByOrderByPriceAsc();
        if (menuItems.isEmpty()) {
            throw new IdNotFoundException("No menu items available");
        }
        ResponseStructure<List<MenuItem>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Menu items sorted by price successfully");
        response.setData(menuItems);
        return response;
    }
}
