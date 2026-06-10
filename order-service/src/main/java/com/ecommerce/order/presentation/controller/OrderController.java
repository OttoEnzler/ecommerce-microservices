package com.ecommerce.order.presentation.controller;

import com.ecommerce.order.application.command.CreateOrderCommand;
import com.ecommerce.order.application.command.OrderLineCommand;
import com.ecommerce.order.application.dto.AddressDto;
import com.ecommerce.order.application.usecase.CancelOrderUseCase;
import com.ecommerce.order.application.usecase.ConfirmOrderUseCase;
import com.ecommerce.order.application.usecase.CreateOrderUseCase;
import com.ecommerce.order.application.usecase.DeliverOrderUseCase;
import com.ecommerce.order.application.usecase.GetOrderUseCase;
import com.ecommerce.order.application.usecase.ListOrdersUseCase;
import com.ecommerce.order.application.usecase.ShipOrderUseCase;
import com.ecommerce.order.presentation.request.CreateOrderRequest;
import com.ecommerce.order.presentation.response.OrderResponse;
import com.ecommerce.order.presentation.security.RoleChecker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Order management API")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final ShipOrderUseCase shipOrderUseCase;
    private final DeliverOrderUseCase deliverOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final RoleChecker roleChecker;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                           ConfirmOrderUseCase confirmOrderUseCase,
                           CancelOrderUseCase cancelOrderUseCase,
                           ShipOrderUseCase shipOrderUseCase,
                           DeliverOrderUseCase deliverOrderUseCase,
                           GetOrderUseCase getOrderUseCase,
                           ListOrdersUseCase listOrdersUseCase,
                           RoleChecker roleChecker) {
        this.createOrderUseCase = createOrderUseCase;
        this.confirmOrderUseCase = confirmOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.shipOrderUseCase = shipOrderUseCase;
        this.deliverOrderUseCase = deliverOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.listOrdersUseCase = listOrdersUseCase;
        this.roleChecker = roleChecker;
    }

    @GetMapping
    @Operation(summary = "List orders for a customer")
    public Page<OrderResponse> listOrders(
            @RequestHeader("X-User-Id") UUID userId,
            @ParameterObject Pageable pageable) {
        return listOrdersUseCase.handle(userId, pageable).map(OrderResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public OrderResponse getOrder(@PathVariable UUID id) {
        return OrderResponse.from(getOrderUseCase.handle(id));
    }

    @PostMapping
    @Operation(summary = "Create a new order")
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CreateOrderRequest request) {
        AddressDto addressDto = new AddressDto(
                request.shippingAddress().street(),
                request.shippingAddress().city(),
                request.shippingAddress().state(),
                request.shippingAddress().zipCode(),
                request.shippingAddress().country()
        );
        List<OrderLineCommand> lines = request.items().stream()
                .map(item -> new OrderLineCommand(item.productId(), item.quantity()))
                .toList();
        CreateOrderCommand command = new CreateOrderCommand(userId, addressDto, request.currency(), lines);
        OrderResponse response = OrderResponse.from(createOrderUseCase.handle(command));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "Confirm an order")
    public OrderResponse confirmOrder(@PathVariable UUID id) {
        return OrderResponse.from(confirmOrderUseCase.handle(id));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order")
    public OrderResponse cancelOrder(@PathVariable UUID id) {
        return OrderResponse.from(cancelOrderUseCase.handle(id));
    }

    @PutMapping("/{id}/ship")
    @Operation(summary = "Ship an order (ADMIN only)")
    public OrderResponse shipOrder(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        roleChecker.requireAdmin(role);
        return OrderResponse.from(shipOrderUseCase.handle(id));
    }

    @PutMapping("/{id}/deliver")
    @Operation(summary = "Mark an order as delivered (ADMIN only)")
    public OrderResponse deliverOrder(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        roleChecker.requireAdmin(role);
        return OrderResponse.from(deliverOrderUseCase.handle(id));
    }
}
