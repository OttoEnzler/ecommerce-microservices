package com.ecommerce.product.infrastructure.messaging;

import com.ecommerce.product.application.command.StockChangeCommand;
import com.ecommerce.product.application.usecase.DecrementStockUseCase;
import com.ecommerce.product.application.usecase.GetStockUseCase;
import com.ecommerce.product.application.usecase.ReleaseStockUseCase;
import com.ecommerce.product.infrastructure.messaging.dto.OrderCancelledMessage;
import com.ecommerce.product.infrastructure.messaging.dto.OrderPlacedMessage;
import com.ecommerce.product.infrastructure.messaging.dto.StockUpdatedMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final DecrementStockUseCase decrementStockUseCase;
    private final ReleaseStockUseCase releaseStockUseCase;
    private final GetStockUseCase getStockUseCase;
    private final StockEventPublisher stockEventPublisher;

    public OrderEventConsumer(DecrementStockUseCase decrementStockUseCase,
                              ReleaseStockUseCase releaseStockUseCase,
                              GetStockUseCase getStockUseCase,
                              StockEventPublisher stockEventPublisher) {
        this.decrementStockUseCase = decrementStockUseCase;
        this.releaseStockUseCase   = releaseStockUseCase;
        this.getStockUseCase       = getStockUseCase;
        this.stockEventPublisher   = stockEventPublisher;
    }

    @RabbitListener(queues = RabbitConfig.ORDER_PLACED_QUEUE)
    public void onOrderPlaced(OrderPlacedMessage msg) {
        log.info("Received order.placed event for orderId={}", msg.orderId());
        for (var item : msg.items()) {
            try {
                decrementStockUseCase.handle(new StockChangeCommand(item.productId(), item.quantity()));
                int remaining = getStockUseCase.handle(item.productId());
                if (remaining == 0) {
                    stockEventPublisher.publishStockUpdated(
                            new StockUpdatedMessage(item.productId(), 0, LocalDateTime.now()));
                }
            } catch (Exception ex) {
                log.error("Failed to process order.placed item productId={} qty={}: {}",
                        item.productId(), item.quantity(), ex.getMessage(), ex);
            }
        }
    }

    @RabbitListener(queues = RabbitConfig.ORDER_CANCELLED_QUEUE)
    public void onOrderCancelled(OrderCancelledMessage msg) {
        log.info("Received order.cancelled event for orderId={}", msg.orderId());
        for (var item : msg.items()) {
            try {
                releaseStockUseCase.handle(new StockChangeCommand(item.productId(), item.quantity()));
            } catch (Exception ex) {
                log.error("Failed to process order.cancelled item productId={} qty={}: {}",
                        item.productId(), item.quantity(), ex.getMessage(), ex);
            }
        }
    }
}
