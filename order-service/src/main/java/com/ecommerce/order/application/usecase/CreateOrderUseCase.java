package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.command.CreateOrderCommand;
import com.ecommerce.order.application.command.OrderLineCommand;
import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.application.dto.ProductSnapshot;
import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.domain.model.Address;
import com.ecommerce.order.domain.model.CustomerId;
import com.ecommerce.order.domain.model.Money;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateOrderUseCase {

    private final OrderRepository orderRepository;
    private final ProductCatalogPort productCatalogPort;

    public CreateOrderUseCase(OrderRepository orderRepository, ProductCatalogPort productCatalogPort) {
        this.orderRepository = orderRepository;
        this.productCatalogPort = productCatalogPort;
    }

    @Transactional
    public OrderDto handle(CreateOrderCommand command) {
        CustomerId customerId = CustomerId.of(command.customerId());
        Address address = new Address(
                command.shippingAddress().street(),
                command.shippingAddress().city(),
                command.shippingAddress().state(),
                command.shippingAddress().zipCode(),
                command.shippingAddress().country()
        );

        Order order = Order.create(customerId, address, command.currency());

        for (OrderLineCommand line : command.items()) {
            ProductSnapshot snap = productCatalogPort.getProduct(line.productId());
            order.addItem(
                    line.productId(),
                    snap.name(),
                    new Money(snap.price(), snap.currency()),
                    line.quantity()
            );
        }

        Order saved = orderRepository.save(order);
        return OrderDto.from(saved);
    }
}
