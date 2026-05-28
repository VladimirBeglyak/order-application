package com.example.orderapp.productservice.repository;

import com.example.orderapp.productservice.entity.Product;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {
}
