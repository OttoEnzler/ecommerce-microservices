package com.ecommerce.product.presentation.controller;

import com.ecommerce.product.application.dto.ProductDto;
import com.ecommerce.product.application.usecase.*;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.ProductId;
import com.ecommerce.product.domain.model.ProductStatus;
import com.ecommerce.product.presentation.GlobalExceptionHandler;
import com.ecommerce.product.presentation.security.RoleChecker;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import({GlobalExceptionHandler.class, RoleChecker.class})
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateProductUseCase createProductUseCase;

    @MockBean
    private UpdateProductUseCase updateProductUseCase;

    @MockBean
    private DeactivateProductUseCase deactivateProductUseCase;

    @MockBean
    private GetProductUseCase getProductUseCase;

    @MockBean
    private ListProductsUseCase listProductsUseCase;

    @MockBean
    private ReserveStockUseCase reserveStockUseCase;

    @MockBean
    private ReleaseStockUseCase releaseStockUseCase;

    @MockBean
    private GetStockUseCase getStockUseCase;

    private ProductDto sampleDto() {
        return new ProductDto(
                UUID.randomUUID(),
                "Test Product",
                "A description",
                new BigDecimal("49.99"),
                "USD",
                100,
                Category.ELECTRONICS,
                ProductStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    void getProduct_whenFound_returns200() throws Exception {
        ProductDto dto = sampleDto();
        when(getProductUseCase.handle(dto.id())).thenReturn(dto);

        mockMvc.perform(get("/api/v1/products/{id}", dto.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.id().toString()))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void getProduct_whenNotFound_returns404WithApiError() throws Exception {
        UUID id = UUID.randomUUID();
        when(getProductUseCase.handle(id))
                .thenThrow(new ProductNotFoundException(new ProductId(id)));

        mockMvc.perform(get("/api/v1/products/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void createProduct_withoutAdminRole_returns403() throws Exception {
        String body = """
                {
                  "name": "Widget",
                  "description": "A widget",
                  "price": 9.99,
                  "currency": "USD",
                  "stock": 50,
                  "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void createProduct_withAdminRoleAndValidBody_returns201() throws Exception {
        ProductDto dto = sampleDto();
        when(createProductUseCase.handle(any())).thenReturn(dto);

        String body = """
                {
                  "name": "Widget",
                  "description": "A widget",
                  "price": 9.99,
                  "currency": "USD",
                  "stock": 50,
                  "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/v1/products")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(dto.id().toString()));
    }

    @Test
    void listProducts_returns200WithPage() throws Exception {
        ProductDto dto = sampleDto();
        when(listProductsUseCase.handle(any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Test Product"));
    }
}
