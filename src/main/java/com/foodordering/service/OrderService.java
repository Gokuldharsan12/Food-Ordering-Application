package com.foodordering.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodordering.entity.Customer;
import com.foodordering.entity.MenuItem;
import com.foodordering.entity.Order;
import com.foodordering.entity.OrderItem;
import com.foodordering.entity.OrderStatus;
import com.foodordering.entity.Payment;
import com.foodordering.entity.PaymentStatus;
import com.foodordering.entity.Restaurant;
import com.foodordering.exception.IdNotFoundException;
import com.foodordering.exception.InvalidOrderException;
import com.foodordering.repository.CustomerRepository;
import com.foodordering.repository.MenuItemRepository;
import com.foodordering.repository.OrderRepository;
import com.foodordering.repository.PaymentRepository;
import com.foodordering.repository.RestaurantRepository;
import com.foodordering.response.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    @SuppressWarnings("unused")
    private final PaymentRepository paymentRepository;

    @Transactional
    public ResponseStructure<Order> placeOrder(Order order) {
        if (order.getCustomer() == null || order.getCustomer().getId() == null) {
            throw new InvalidOrderException("Order must contain a customer");
        }
        if (order.getRestaurant() == null || order.getRestaurant().getId() == null) {
            throw new InvalidOrderException("Order must contain a restaurant");
        }
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item");
        }
        if (order.getPayment() == null) {
            throw new InvalidOrderException("Order must contain payment");
        }

        Customer customer = customerRepository.findById(order.getCustomer().getId())
                .orElseThrow(() -> new IdNotFoundException("Customer with ID " + order.getCustomer().getId() + " not found"));
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurant().getId())
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + order.getRestaurant().getId() + " not found"));

        double totalAmount = 0;
        for (OrderItem item : order.getOrderItems()) {
            if (item.getMenuItem() == null || item.getMenuItem().getId() == null) {
                throw new InvalidOrderException("Every order item must contain a menu item");
            }
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                throw new InvalidOrderException("Order item quantity must be at least 1");
            }

            MenuItem menuItem = menuItemRepository.findById(item.getMenuItem().getId())
                    .orElseThrow(() -> new IdNotFoundException("Menu item with ID " + item.getMenuItem().getId() + " not found"));

            if (!Boolean.TRUE.equals(menuItem.getAvailability())) {
                throw new InvalidOrderException("Menu item " + menuItem.getName() + " is currently unavailable");
            }
            if (menuItem.getRestaurant() == null
                    || !menuItem.getRestaurant().getId().equals(restaurant.getId())) {
                throw new InvalidOrderException("Menu item does not belong to the selected restaurant");
            }

            double price = menuItem.getPrice();
            double subtotal = price * item.getQuantity();
            item.setOrder(order);
            item.setMenuItem(menuItem);
            item.setPrice(price);
            item.setSubtotal(subtotal);
            totalAmount += subtotal;
        }

        Payment payment = order.getPayment();
        if (payment.getAmount() == null) {
            throw new InvalidOrderException("Payment amount is required");
        }
        if (Double.compare(payment.getAmount(), totalAmount) != 0) {
            throw new InvalidOrderException("Payment amount must be same as order total amount");
        }

        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PLACED);

        payment.setOrder(order);
        if (payment.getStatus() == null) {
            payment.setStatus(PaymentStatus.PENDING);
        }
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now());
        }

        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("Order placed successfully");
        response.setData(orderRepository.save(order));
        return response;
    }

    public ResponseStructure<List<Order>> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        if (orders.isEmpty()) throw new IdNotFoundException("No orders available");
        return responseList(orders, "Orders fetched successfully");
    }

    public ResponseStructure<Order> getOrderById(Integer id) {
        Order order = findOrder(id);
        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order found successfully");
        response.setData(order);
        return response;
    }

    public ResponseStructure<List<Order>> getOrdersByCustomer(Integer customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new IdNotFoundException("Customer with ID " + customerId + " not found"));
        List<Order> orders = orderRepository.findByCustomerId(customerId);
        if (orders.isEmpty()) throw new IdNotFoundException("No orders found for this customer");
        return responseList(orders, "Customer orders fetched successfully");
    }

    public ResponseStructure<List<Order>> getOrdersByRestaurant(Integer restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IdNotFoundException("Restaurant with ID " + restaurantId + " not found"));
        List<Order> orders = orderRepository.findByRestaurantId(restaurantId);
        if (orders.isEmpty()) throw new IdNotFoundException("No orders found for this restaurant");
        return responseList(orders, "Restaurant orders fetched successfully");
    }

    public ResponseStructure<List<Order>> getOrdersByStatus(OrderStatus status) {
        List<Order> orders = orderRepository.findByStatus(status);
        if (orders.isEmpty()) throw new IdNotFoundException("No orders found with status " + status);
        return responseList(orders, "Orders fetched successfully");
    }

    public ResponseStructure<List<Order>> getOrdersByDate(LocalDate date) {
        List<Order> orders = orderRepository.findByOrderDateBetween(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        if (orders.isEmpty()) throw new IdNotFoundException("No orders found on " + date);
        return responseList(orders, "Orders fetched successfully");
    }

    @Transactional
    public ResponseStructure<Order> updateOrderStatus(Integer id, OrderStatus status) {
        Order order = findOrder(id);
        if (status == null) throw new InvalidOrderException("Order status cannot be null");
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Completed or cancelled order status cannot be changed");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Use cancel order API to cancel the order");
        }

        OrderStatus current = order.getStatus();
        if (!isNextStatus(current, status)) {
            throw new InvalidOrderException("Invalid order status transition from " + current + " to " + status);
        }

        order.setStatus(status);
        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order status updated successfully");
        response.setData(orderRepository.save(order));
        return response;
    }

    private boolean isNextStatus(OrderStatus current, OrderStatus next) {
        return (current == OrderStatus.PLACED && next == OrderStatus.CONFIRMED)
                || (current == OrderStatus.CONFIRMED && next == OrderStatus.PREPARING)
                || (current == OrderStatus.PREPARING && next == OrderStatus.OUT_FOR_DELIVERY)
                || (current == OrderStatus.OUT_FOR_DELIVERY && next == OrderStatus.DELIVERED);
    }

    @Transactional
    public ResponseStructure<Order> cancelOrder(Integer id) {
        Order order = findOrder(id);
        if (order.getStatus() == OrderStatus.PREPARING
                || order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                || order.getStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderException("Order cannot be cancelled after preparation");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Order is already cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        if (order.getPayment() != null && order.getPayment().getStatus() == PaymentStatus.SUCCESS) {
            order.getPayment().setStatus(PaymentStatus.REFUNDED);
        }

        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order cancelled successfully");
        response.setData(orderRepository.save(order));
        return response;
    }

    private Order findOrder(Integer id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Order with ID " + id + " not found"));
    }

    private ResponseStructure<List<Order>> responseList(List<Order> orders, String message) {
        ResponseStructure<List<Order>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage(message);
        response.setData(orders);
        return response;
    }
}
