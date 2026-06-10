package com.ecommerce.order.infrastructure.client;

import com.ecommerce.order.application.dto.ProductSnapshot;
import com.ecommerce.order.application.exception.InsufficientStockException;
import com.ecommerce.order.application.exception.ProductNotFoundException;
import com.ecommerce.order.application.exception.ProductUnavailableException;
import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.infrastructure.client.dto.StockClientRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProductCatalogAdapter implements ProductCatalogPort {

    private final ProductClient productClient;

    public ProductCatalogAdapter(ProductClient productClient) {
        this.productClient = productClient;
    }

    @Override
    @CircuitBreaker(name = "product-service")
    public ProductSnapshot getProduct(UUID productId) {
        try {
            var resp = productClient.getProduct(productId);
            return new ProductSnapshot(resp.id(), resp.name(), resp.price(), resp.currency(), resp.stock());
        } catch (feign.FeignException.NotFound e) {
            throw new ProductNotFoundException(productId);
        } catch (feign.FeignException e) {
            throw new ProductUnavailableException("product-service error: " + e.status());
        } catch (RuntimeException e) {
            if (e instanceof ProductNotFoundException
                    || e instanceof InsufficientStockException
                    || e instanceof ProductUnavailableException) {
                throw e;
            }
            throw new ProductUnavailableException(e.getMessage());
        }
    }

    @Override
    @CircuitBreaker(name = "product-service")
    public void reserveStock(UUID productId, int quantity) {
        try {
            productClient.reserveStock(productId, new StockClientRequest(quantity));
        } catch (feign.FeignException.NotFound e) {
            throw new ProductNotFoundException(productId);
        } catch (feign.FeignException.Conflict e) {
            throw new InsufficientStockException(productId, quantity);
        } catch (feign.FeignException e) {
            throw new ProductUnavailableException("product-service error: " + e.status());
        } catch (RuntimeException e) {
            if (e instanceof ProductNotFoundException
                    || e instanceof InsufficientStockException
                    || e instanceof ProductUnavailableException) {
                throw e;
            }
            throw new ProductUnavailableException(e.getMessage());
        }
    }

    @Override
    @CircuitBreaker(name = "product-service")
    public void releaseStock(UUID productId, int quantity) {
        try {
            productClient.releaseStock(productId, new StockClientRequest(quantity));
        } catch (feign.FeignException.NotFound e) {
            throw new ProductNotFoundException(productId);
        } catch (feign.FeignException e) {
            throw new ProductUnavailableException("product-service error: " + e.status());
        } catch (RuntimeException e) {
            if (e instanceof ProductNotFoundException
                    || e instanceof InsufficientStockException
                    || e instanceof ProductUnavailableException) {
                throw e;
            }
            throw new ProductUnavailableException(e.getMessage());
        }
    }
}
