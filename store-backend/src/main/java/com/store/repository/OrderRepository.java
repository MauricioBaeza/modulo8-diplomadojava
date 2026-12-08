package com.store.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.model.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllOrdersByUser_UserId(Long userId);
}