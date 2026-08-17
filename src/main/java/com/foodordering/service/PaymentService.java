package com.foodordering.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.foodordering.entity.Order;
import com.foodordering.entity.Payment;
import com.foodordering.entity.PaymentMethod;
import com.foodordering.entity.PaymentStatus;
import com.foodordering.exception.IdNotFoundException;
import com.foodordering.exception.InvalidDataException;
import com.foodordering.exception.InvalidOrderException;
import com.foodordering.repository.OrderRepository;
import com.foodordering.repository.PaymentRepository;
import com.foodordering.response.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public ResponseStructure<List<Payment>> getAllPayments() {
        List<Payment> payments = paymentRepository.findAll();
        if (payments.isEmpty()) throw new IdNotFoundException("No payments available");
        ResponseStructure<List<Payment>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Payments fetched successfully");
        response.setData(payments);
        return response;
    }

    public ResponseStructure<Payment> getPaymentById(Integer id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Payment with ID " + id + " not found"));
        return paymentResponse(payment, "Payment found successfully");
    }

    public ResponseStructure<Payment> getPaymentByOrder(Integer orderId) {
        orderRepository.findById(orderId)
                .orElseThrow(() -> new IdNotFoundException("Order with ID " + orderId + " not found"));
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IdNotFoundException("Payment not found for this order"));
        return paymentResponse(payment, "Payment found successfully");
    }

    public ResponseStructure<List<Payment>> getPaymentByStatus(PaymentStatus status) {
        List<Payment> payments = paymentRepository.findByStatus(status);
        if (payments.isEmpty()) throw new IdNotFoundException("No payments found with status " + status);
        return listResponse(payments);
    }

    public ResponseStructure<List<Payment>> getPaymentByMethod(PaymentMethod method) {
        List<Payment> payments = paymentRepository.findByMethod(method);
        if (payments.isEmpty()) throw new IdNotFoundException("No payments found with method " + method);
        return listResponse(payments);
    }

    public ResponseStructure<Payment> updatePaymentStatus(Integer id, PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Payment with ID " + id + " not found"));

        if (status == null) throw new InvalidDataException("Payment status cannot be null");
        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            throw new InvalidOrderException("Refunded payment status cannot be changed");
        }

        Order order = payment.getOrder();
        if (order == null) throw new InvalidOrderException("Payment must be associated with an order");

        if (status == PaymentStatus.SUCCESS) {
            if (order.getTotalAmount() == null || payment.getAmount() == null) {
                throw new InvalidOrderException("Payment amount and order amount are required");
            }
            if (Double.compare(payment.getAmount(), order.getTotalAmount()) != 0) {
                throw new InvalidOrderException("Payment amount must be same as order total amount");
            }
        }

        payment.setStatus(status);
        return paymentResponse(paymentRepository.save(payment), "Payment status updated successfully");
    }

    private ResponseStructure<Payment> paymentResponse(Payment payment, String message) {
        ResponseStructure<Payment> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage(message);
        response.setData(payment);
        return response;
    }

    private ResponseStructure<List<Payment>> listResponse(List<Payment> payments) {
        ResponseStructure<List<Payment>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Payments found successfully");
        response.setData(payments);
        return response;
    }
}
