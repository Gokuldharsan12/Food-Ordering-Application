package com.foodordering.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodordering.entity.MenuItem;
import com.foodordering.entity.Order;
import com.foodordering.entity.OrderItem;
import com.foodordering.entity.OrderStatus;
import com.foodordering.entity.PaymentStatus;
import com.foodordering.exception.IdNotFoundException;
import com.foodordering.exception.InvalidDataException;
import com.foodordering.exception.InvalidOrderException;
import com.foodordering.repository.MenuItemRepository;
import com.foodordering.repository.OrderItemRepository;
import com.foodordering.repository.OrderRepository;
import com.foodordering.response.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    @Transactional
    public ResponseStructure<OrderItem> addItemToOrder(Integer orderId, OrderItem orderItem) {
        Order order = getOrder(orderId);
        validateOrderForAddingItem(order);

        if (orderItem.getQuantity() == null || orderItem.getQuantity() < 1) {
            throw new InvalidDataException("Quantity must be at least 1");
        }
        if (orderItem.getMenuItem() == null || orderItem.getMenuItem().getId() == null) {
            throw new InvalidOrderException("Menu item is required");
        }

        MenuItem menuItem = menuItemRepository.findById(orderItem.getMenuItem().getId())
                .orElseThrow(() -> new IdNotFoundException("Menu item with ID "
                        + orderItem.getMenuItem().getId() + " not found"));

        validateMenuItemForOrder(menuItem, order);

        orderItem.setOrder(order);
        orderItem.setMenuItem(menuItem);
        orderItem.setPrice(menuItem.getPrice());
        orderItem.setSubtotal(menuItem.getPrice() * orderItem.getQuantity());

        OrderItem savedItem = orderItemRepository.save(orderItem);
        updateOrderTotal(order);

        ResponseStructure<OrderItem> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("Item added to order successfully");
        response.setData(savedItem);
        return response;
    }

    public ResponseStructure<List<OrderItem>> getOrderItems(Integer orderId) {
        getOrder(orderId);
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        if (items.isEmpty()) throw new IdNotFoundException("No order items found");
        ResponseStructure<List<OrderItem>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order items fetched successfully");
        response.setData(items);
        return response;
    }

    @Transactional
    public ResponseStructure<OrderItem> updateQuantity(Integer orderId, Integer itemId, Integer quantity) {
        Order order = getOrder(orderId);
        validateOrderForAddingItem(order);

        if (quantity == null || quantity < 1) {
            throw new InvalidDataException("Quantity must be at least 1");
        }

        OrderItem orderItem = orderItemRepository.findByIdAndOrderId(itemId, orderId)
                .orElseThrow(() -> new IdNotFoundException("Order item with ID " + itemId + " not found"));

        orderItem.setQuantity(quantity);
        orderItem.setSubtotal(orderItem.getPrice() * quantity);

        OrderItem updatedItem = orderItemRepository.save(orderItem);
        updateOrderTotal(order);

        ResponseStructure<OrderItem> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order item quantity updated successfully");
        response.setData(updatedItem);
        return response;
    }

    @Transactional
    public ResponseStructure<String> removeItem(Integer orderId, Integer itemId) {
        Order order = getOrder(orderId);
        validateOrderForAddingItem(order);

        OrderItem orderItem = orderItemRepository.findByIdAndOrderId(itemId, orderId)
                .orElseThrow(() -> new IdNotFoundException("Order item with ID " + itemId + " not found"));

        long count = orderItemRepository.countByOrderId(orderId);
        if (count <= 1) {
            throw new InvalidOrderException("Order must contain at least one item");
        }

        orderItemRepository.delete(orderItem);
        updateOrderTotal(order);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order item removed successfully");
        response.setData("Order item ID " + itemId + " removed successfully");
        return response;
    }

    private Order getOrder(Integer orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IdNotFoundException("Order with ID " + orderId + " not found"));
    }

    private void validateOrderForAddingItem(Order order) {
        if (order.getStatus() == OrderStatus.PREPARING
                || order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Items cannot be modified after order preparation");
        }
    }

    private void validateMenuItemForOrder(MenuItem menuItem, Order order) {
        if (!Boolean.TRUE.equals(menuItem.getAvailability())) {
            throw new InvalidOrderException("Menu item is currently unavailable");
        }
        if (menuItem.getRestaurant() == null
                || !menuItem.getRestaurant().getId().equals(order.getRestaurant().getId())) {
            throw new InvalidOrderException("Menu item does not belong to the restaurant");
        }
    }

    private void updateOrderTotal(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        order.setTotalAmount(total);

        if (order.getPayment() != null) {
            if (order.getPayment().getStatus() == PaymentStatus.SUCCESS) {
                throw new InvalidOrderException("Order items cannot be changed after successful payment");
            }
            order.getPayment().setAmount(total);
        }

        orderRepository.save(order);
    }
}
