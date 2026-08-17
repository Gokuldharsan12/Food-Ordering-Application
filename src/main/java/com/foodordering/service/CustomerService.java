package com.foodordering.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.foodordering.entity.Customer;
import com.foodordering.entity.OrderStatus;
import com.foodordering.exception.DuplicateDataException;
import com.foodordering.exception.IdNotFoundException;
import com.foodordering.exception.InvalidDataException;
import com.foodordering.repository.CustomerRepository;
import com.foodordering.repository.OrderRepository;
import com.foodordering.response.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public ResponseStructure<Customer> saveCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateDataException("Customer email already exists");
        }
        if (customerRepository.existsByContact(customer.getContact())) {
            throw new DuplicateDataException("Customer contact number already exists");
        }

        ResponseStructure<Customer> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("Customer created successfully");
        response.setData(customerRepository.save(customer));
        return response;
    }

    public ResponseStructure<List<Customer>> getAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        if (customers.isEmpty()) {
            throw new IdNotFoundException("No customers available");
        }
        ResponseStructure<List<Customer>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Customers fetched successfully");
        response.setData(customers);
        return response;
    }

    public ResponseStructure<Customer> getCustomerById(Integer id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Customer with ID " + id + " not found"));
        ResponseStructure<Customer> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Customer found successfully");
        response.setData(customer);
        return response;
    }

    public ResponseStructure<Customer> updateCustomer(Integer id, Customer customer) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Customer with ID " + id + " not found"));

        if (customerRepository.existsByEmailAndIdNot(customer.getEmail(), id)) {
            throw new DuplicateDataException("Customer email already exists");
        }
        if (customerRepository.existsByContactAndIdNot(customer.getContact(), id)) {
            throw new DuplicateDataException("Customer contact number already exists");
        }

        existing.setName(customer.getName());
        existing.setEmail(customer.getEmail());
        existing.setContact(customer.getContact());
        existing.setAddress(customer.getAddress());

        ResponseStructure<Customer> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Customer updated successfully");
        response.setData(customerRepository.save(existing));
        return response;
    }

    public ResponseStructure<String> deleteCustomer(Integer id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("Customer with ID " + id + " not found"));

        boolean completedOrder = orderRepository.existsByCustomerIdAndStatus(id, OrderStatus.DELIVERED);
        if (!completedOrder) {
            throw new InvalidDataException(
                    "Customer can be deleted only if the customer has completed orders");
        }

        customerRepository.delete(customer);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Customer deleted successfully");
        response.setData("Customer ID " + id + " deleted successfully");
        return response;
    }

    public ResponseStructure<List<Customer>> getByName(String name) {
        List<Customer> customers = customerRepository.findByNameIgnoreCase(name);
        if (customers.isEmpty()) {
            throw new IdNotFoundException("Customer with name " + name + " not found");
        }
        ResponseStructure<List<Customer>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Customer found successfully");
        response.setData(customers);
        return response;
    }

    public ResponseStructure<Customer> getByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new IdNotFoundException("Customer with email " + email + " not found"));
        ResponseStructure<Customer> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Customer found successfully");
        response.setData(customer);
        return response;
    }

    public ResponseStructure<Customer> getByContact(String contact) {
        Customer customer = customerRepository.findByContact(contact)
                .orElseThrow(() -> new IdNotFoundException("Customer with contact " + contact + " not found"));
        ResponseStructure<Customer> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Customer found successfully");
        response.setData(customer);
        return response;
    }
}
