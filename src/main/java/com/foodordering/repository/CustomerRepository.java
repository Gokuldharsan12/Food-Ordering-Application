package com.foodordering.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodordering.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {

	Optional<Customer> findByEmail(String email);

	Optional<Customer> findByContact(String contact);

	List<Customer> findByNameIgnoreCase(String name);

	boolean existsByEmail(String email);

	boolean existsByContact(String contact);

	boolean existsByEmailAndIdNot(String email, Integer id);

	boolean existsByContactAndIdNot(String contact, Integer id);
}