package com.ecommerce.order.domain.model;

import com.ecommerce.order.domain.event.OrderLine;
import com.ecommerce.order.domain.exception.InvalidOrderStatusTransitionException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {

    private final OrderId id;
    private final CustomerId customerId;
    private final List<OrderItem> items;
    private Money totalAmount;
    private OrderStatus status;
    private final Address shippingAddress;
    private final LocalDateTime createdAt;
    private final String currency;

    private Order(OrderId id,
                  CustomerId customerId,
                  List<OrderItem> items,
                  Money totalAmount,
                  OrderStatus status,
                  Address shippingAddress,
                  LocalDateTime createdAt,
                  String currency) {
        this.id = id;
        this.customerId = customerId;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.currency = currency;
    }

    // ── Static factories ──────────────────────────────────────────────────────

    public static Order create(CustomerId customerId, Address shippingAddress, String currency) {
        return new Order(
                OrderId.newId(),
                customerId,
                new ArrayList<>(),
                Money.zero(currency),
                OrderStatus.PENDING,
                shippingAddress,
                LocalDateTime.now(),
                currency
        );
    }

    public static Order reconstitute(OrderId id,
                                     CustomerId customerId,
                                     List<OrderItem> items,
                                     Money totalAmount,
                                     OrderStatus status,
                                     Address shippingAddress,
                                     LocalDateTime createdAt) {
        String currency = totalAmount.currency();
        return new Order(id, customerId, new ArrayList<>(items), totalAmount, status, shippingAddress, createdAt, currency);
    }

    // ── Behavior ──────────────────────────────────────────────────────────────

    public void addItem(UUID productId, String productName, Money unitPrice, int quantity) {
        if (status != OrderStatus.PENDING) {
            throw new InvalidOrderStatusTransitionException(status, OrderStatus.PENDING);
        }
        items.stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .ifPresentOrElse(
                        existing -> {
                            int idx = items.indexOf(existing);
                            items.set(idx, existing.withAddedQuantity(quantity));
                        },
                        () -> items.add(new OrderItem(UUID.randomUUID(), productId, productName, unitPrice, quantity))
                );
        calculateTotal();
    }

    public void calculateTotal() {
        if (items.isEmpty()) {
            this.totalAmount = Money.zero(currency);
        } else {
            this.totalAmount = items.stream()
                    .map(OrderItem::subtotal)
                    .reduce(Money.zero(currency), Money::add);
        }
    }

    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new InvalidOrderStatusTransitionException(status, OrderStatus.CONFIRMED);
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot confirm an order with no items");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    public void cancel() {
        if (status != OrderStatus.PENDING && status != OrderStatus.CONFIRMED) {
            throw new InvalidOrderStatusTransitionException(status, OrderStatus.CANCELLED);
        }
        this.status = OrderStatus.CANCELLED;
    }

    public void ship() {
        if (status != OrderStatus.CONFIRMED) {
            throw new InvalidOrderStatusTransitionException(status, OrderStatus.SHIPPED);
        }
        this.status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw new InvalidOrderStatusTransitionException(status, OrderStatus.DELIVERED);
        }
        this.status = OrderStatus.DELIVERED;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public List<OrderLine> toOrderLines() {
        return items.stream()
                .map(i -> new OrderLine(i.getProductId(), i.getQuantity()))
                .toList();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public OrderId getId() {
        return id;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
