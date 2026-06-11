package com.ecommerce.order.infrastructure.config;

import com.ecommerce.order.domain.model.Address;
import com.ecommerce.order.domain.model.CustomerId;
import com.ecommerce.order.domain.model.Money;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Profile({"dev", "seed"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final UUID CUSTOMER_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID CUSTOMER_2 = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private static final UUID PRODUCT_A = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID PRODUCT_B = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID PRODUCT_C = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");

    private final OrderRepository orderRepository;

    public DataInitializer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) {
        log.info("Seeding dev data for order-service...");

        Address address1 = new Address("123 Main St", "Springfield", "IL", "62701", "US");
        Address address2 = new Address("456 Oak Ave", "Shelbyville", "IL", "62565", "US");

        // Order 1 — PENDING
        Order order1 = Order.create(CustomerId.of(CUSTOMER_1), address1, "USD");
        order1.addItem(PRODUCT_A, "Widget Alpha", new Money(new BigDecimal("19.99"), "USD"), 2);
        order1.addItem(PRODUCT_B, "Widget Beta", new Money(new BigDecimal("9.50"), "USD"), 1);
        orderRepository.save(order1);
        log.info("Seeded order1 [PENDING] id={}", order1.getId().value());

        // Order 2 — CONFIRMED
        Order order2 = Order.create(CustomerId.of(CUSTOMER_1), address1, "USD");
        order2.addItem(PRODUCT_C, "Gadget Gamma", new Money(new BigDecimal("49.00"), "USD"), 1);
        order2.confirm();
        orderRepository.save(order2);
        log.info("Seeded order2 [CONFIRMED] id={}", order2.getId().value());

        // Order 3 — SHIPPED
        Order order3 = Order.create(CustomerId.of(CUSTOMER_2), address2, "USD");
        order3.addItem(PRODUCT_A, "Widget Alpha", new Money(new BigDecimal("19.99"), "USD"), 3);
        order3.confirm();
        order3.ship();
        orderRepository.save(order3);
        log.info("Seeded order3 [SHIPPED] id={}", order3.getId().value());

        log.info("Dev seed complete: 3 orders created.");
    }
}
