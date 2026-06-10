package com.ecommerce.order.presentation.controller;

import com.ecommerce.order.application.dto.AddressDto;
import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.application.usecase.CancelOrderUseCase;
import com.ecommerce.order.application.usecase.ConfirmOrderUseCase;
import com.ecommerce.order.application.usecase.CreateOrderUseCase;
import com.ecommerce.order.application.usecase.DeliverOrderUseCase;
import com.ecommerce.order.application.usecase.GetOrderUseCase;
import com.ecommerce.order.application.usecase.ListOrdersUseCase;
import com.ecommerce.order.application.usecase.ShipOrderUseCase;
import com.ecommerce.order.presentation.GlobalExceptionHandler;
import com.ecommerce.order.presentation.security.RoleChecker;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import({RoleChecker.class, GlobalExceptionHandler.class})
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateOrderUseCase createOrderUseCase;

    @MockBean
    private ConfirmOrderUseCase confirmOrderUseCase;

    @MockBean
    private CancelOrderUseCase cancelOrderUseCase;

    @MockBean
    private ShipOrderUseCase shipOrderUseCase;

    @MockBean
    private DeliverOrderUseCase deliverOrderUseCase;

    @MockBean
    private GetOrderUseCase getOrderUseCase;

    @MockBean
    private ListOrdersUseCase listOrdersUseCase;

    private OrderDto stubOrderDto() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        AddressDto address = new AddressDto("123 Main St", "Springfield", "IL", "62701", "US");
        return new OrderDto(orderId, customerId, List.of(), BigDecimal.ZERO, "USD", "PENDING", address, LocalDateTime.now());
    }

    @Test
    void createOrder_validRequest_returns201() throws Exception {
        OrderDto dto = stubOrderDto();
        when(createOrderUseCase.handle(any())).thenReturn(dto);

        String body = """
                {
                  "shippingAddress": {
                    "street": "123 Main St",
                    "city": "Springfield",
                    "state": "IL",
                    "zipCode": "62701",
                    "country": "US"
                  },
                  "currency": "USD",
                  "items": [
                    { "productId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa", "quantity": 2 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/orders")
                        .header("X-User-Id", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void confirmOrder_validId_returns200() throws Exception {
        UUID orderId = UUID.randomUUID();
        OrderDto dto = stubOrderDto();
        when(confirmOrderUseCase.handle(any())).thenReturn(dto);

        mockMvc.perform(put("/api/v1/orders/{id}/confirm", orderId))
                .andExpect(status().isOk());
    }

    @Test
    void shipOrder_withoutAdminRole_returns403() throws Exception {
        UUID orderId = UUID.randomUUID();

        mockMvc.perform(put("/api/v1/orders/{id}/ship", orderId))
                .andExpect(status().isForbidden());
    }

    @Test
    void shipOrder_withAdminRole_returns200() throws Exception {
        UUID orderId = UUID.randomUUID();
        OrderDto dto = stubOrderDto();
        when(shipOrderUseCase.handle(any())).thenReturn(dto);

        mockMvc.perform(put("/api/v1/orders/{id}/ship", orderId)
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk());
    }
}
