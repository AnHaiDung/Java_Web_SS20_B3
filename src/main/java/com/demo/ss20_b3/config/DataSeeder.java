package com.demo.ss20_b3.config;

import com.demo.ss20_b3.entity.AppUser;
import com.demo.ss20_b3.entity.OrderItem;
import com.demo.ss20_b3.entity.OrderStatus;
import com.demo.ss20_b3.entity.Product;
import com.demo.ss20_b3.entity.PurchaseOrder;
import com.demo.ss20_b3.repository.AppUserRepository;
import com.demo.ss20_b3.repository.ProductRepository;
import com.demo.ss20_b3.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {
    private final AppUserRepository appUserRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedInventoryData() {
        return args -> {
            if (appUserRepository.existsByUsername("newbie")) {
                return;
            }

            AppUser user = appUserRepository.save(AppUser.builder()
                    .username("newbie")
                    .password(passwordEncoder.encode("123456"))
                    .email("newbie@example.com")
                    .build());

            Product keyboard = Product.builder().name("Keyboard").price(500000D).build();
            Product mouse = Product.builder().name("Mouse").price(250000D).build();
            Product monitor = Product.builder().name("Monitor").price(3200000D).build();
            productRepository.saveAll(List.of(keyboard, mouse, monitor));

            PurchaseOrder completedOrderOne = PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now().minusDays(3))
                    .status(OrderStatus.COMPLETED)
                    .user(user)
                    .build();
            completedOrderOne.setItems(List.of(
                    OrderItem.builder().order(completedOrderOne).product(keyboard).quantity(2).unitPrice(500000D).build(),
                    OrderItem.builder().order(completedOrderOne).product(mouse).quantity(1).unitPrice(250000D).build()
            ));

            PurchaseOrder completedOrderTwo = PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now().minusDays(1))
                    .status(OrderStatus.COMPLETED)
                    .user(user)
                    .build();
            completedOrderTwo.setItems(List.of(
                    OrderItem.builder().order(completedOrderTwo).product(monitor).quantity(1).unitPrice(3200000D).build(),
                    OrderItem.builder().order(completedOrderTwo).product(mouse).quantity(2).unitPrice(250000D).build()
            ));

            PurchaseOrder canceledOrder = PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now())
                    .status(OrderStatus.CANCELED)
                    .user(user)
                    .build();
            canceledOrder.setItems(List.of(
                    OrderItem.builder().order(canceledOrder).product(monitor).quantity(10).unitPrice(3200000D).build()
            ));

            purchaseOrderRepository.saveAll(List.of(completedOrderOne, completedOrderTwo, canceledOrder));
        };
    }
}
