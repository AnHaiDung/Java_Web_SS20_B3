package com.demo.ss20_b3.repository;

import com.demo.ss20_b3.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
