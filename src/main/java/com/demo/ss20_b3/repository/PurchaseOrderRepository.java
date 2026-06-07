package com.demo.ss20_b3.repository;

import com.demo.ss20_b3.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @EntityGraph(attributePaths = {"items", "items.product"})
    List<PurchaseOrder> findByUserId(Long userId);
}
