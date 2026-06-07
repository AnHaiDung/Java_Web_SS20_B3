package com.demo.ss20_b3.service;

import com.demo.ss20_b3.dto.OrderSummaryDTO;
import com.demo.ss20_b3.entity.AppUser;
import com.demo.ss20_b3.entity.OrderStatus;
import com.demo.ss20_b3.entity.PurchaseOrder;
import com.demo.ss20_b3.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final PurchaseOrderRepository purchaseOrderRepository;

    @Transactional(readOnly = true)
    public OrderSummaryDTO getMySummary() {
        AppUser currentUser = (AppUser) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        List<PurchaseOrder> orders = purchaseOrderRepository.findByUserId(currentUser.getId());

        List<PurchaseOrder> completedOrders = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .toList();

        Double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .toList();

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
