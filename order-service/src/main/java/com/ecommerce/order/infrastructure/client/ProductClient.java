package com.ecommerce.order.infrastructure.client;

import com.ecommerce.order.infrastructure.client.dto.ProductClientResponse;
import com.ecommerce.order.infrastructure.client.dto.StockClientRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/api/v1/products/{id}")
    ProductClientResponse getProduct(@PathVariable("id") UUID id);

    @PostMapping("/api/v1/products/{id}/reserve")
    void reserveStock(@PathVariable("id") UUID id, @RequestBody StockClientRequest request);

    @PostMapping("/api/v1/products/{id}/release")
    void releaseStock(@PathVariable("id") UUID id, @RequestBody StockClientRequest request);
}
