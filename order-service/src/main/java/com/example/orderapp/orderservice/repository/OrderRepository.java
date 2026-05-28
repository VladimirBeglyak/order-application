package com.example.orderapp.orderservice.repository;

import com.example.orderapp.orderservice.entity.Order;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, UUID> {
}
