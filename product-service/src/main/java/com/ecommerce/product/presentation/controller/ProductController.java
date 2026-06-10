package com.ecommerce.product.presentation.controller;

import com.ecommerce.product.application.command.CreateProductCommand;
import com.ecommerce.product.application.command.StockChangeCommand;
import com.ecommerce.product.application.command.UpdateProductCommand;
import com.ecommerce.product.application.dto.ProductDto;
import com.ecommerce.product.application.usecase.*;
import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.ProductStatus;
import com.ecommerce.product.presentation.request.CreateProductRequest;
import com.ecommerce.product.presentation.request.StockRequest;
import com.ecommerce.product.presentation.request.UpdateProductRequest;
import com.ecommerce.product.presentation.response.ProductResponse;
import com.ecommerce.product.presentation.response.StockResponse;
import com.ecommerce.product.presentation.security.RoleChecker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Product management endpoints")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeactivateProductUseCase deactivateProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final ListProductsUseCase listProductsUseCase;
    private final ReserveStockUseCase reserveStockUseCase;
    private final ReleaseStockUseCase releaseStockUseCase;
    private final GetStockUseCase getStockUseCase;
    private final RoleChecker roleChecker;

    public ProductController(CreateProductUseCase createProductUseCase,
                             UpdateProductUseCase updateProductUseCase,
                             DeactivateProductUseCase deactivateProductUseCase,
                             GetProductUseCase getProductUseCase,
                             ListProductsUseCase listProductsUseCase,
                             ReserveStockUseCase reserveStockUseCase,
                             ReleaseStockUseCase releaseStockUseCase,
                             GetStockUseCase getStockUseCase,
                             RoleChecker roleChecker) {
        this.createProductUseCase    = createProductUseCase;
        this.updateProductUseCase    = updateProductUseCase;
        this.deactivateProductUseCase = deactivateProductUseCase;
        this.getProductUseCase       = getProductUseCase;
        this.listProductsUseCase     = listProductsUseCase;
        this.reserveStockUseCase     = reserveStockUseCase;
        this.releaseStockUseCase     = releaseStockUseCase;
        this.getStockUseCase         = getStockUseCase;
        this.roleChecker             = roleChecker;
    }

    @GetMapping
    @Operation(summary = "List products", description = "List all products with optional category/status filter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful response")
    })
    public ResponseEntity<Page<ProductResponse>> listProducts(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) ProductStatus status,
            @ParameterObject Pageable pageable) {
        Page<ProductResponse> page = listProductsUseCase.handle(category, status, pageable)
                .map(ProductResponse::from);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> getProduct(@PathVariable UUID id) {
        ProductDto dto = getProductUseCase.handle(id);
        return ResponseEntity.ok(ProductResponse.from(dto));
    }

    @PostMapping
    @Operation(summary = "Create product (ADMIN only)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ProductResponse> createProduct(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody CreateProductRequest request) {
        roleChecker.requireAdmin(role);
        CreateProductCommand cmd = new CreateProductCommand(
                request.name(),
                request.description(),
                request.price(),
                request.currency(),
                request.stock(),
                request.category()
        );
        ProductDto dto = createProductUseCase.handle(cmd);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductResponse.from(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product (ADMIN only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody UpdateProductRequest request) {
        roleChecker.requireAdmin(role);
        UpdateProductCommand cmd = new UpdateProductCommand(
                id,
                request.name(),
                request.description(),
                request.price(),
                request.currency(),
                request.category()
        );
        ProductDto dto = updateProductUseCase.handle(cmd);
        return ResponseEntity.ok(ProductResponse.from(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate product (ADMIN only)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deactivated"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Void> deactivateProduct(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        roleChecker.requireAdmin(role);
        deactivateProductUseCase.handle(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reserve")
    @Operation(summary = "Reserve stock")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock reserved"),
            @ApiResponse(responseCode = "409", description = "Insufficient stock")
    })
    public ResponseEntity<Void> reserveStock(
            @PathVariable UUID id,
            @Valid @RequestBody StockRequest request) {
        reserveStockUseCase.handle(new StockChangeCommand(id, request.quantity()));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/release")
    @Operation(summary = "Release stock")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock released"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Void> releaseStock(
            @PathVariable UUID id,
            @Valid @RequestBody StockRequest request) {
        releaseStockUseCase.handle(new StockChangeCommand(id, request.quantity()));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/stock")
    @Operation(summary = "Get available stock")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock retrieved"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<StockResponse> getStock(@PathVariable UUID id) {
        int stock = getStockUseCase.handle(id);
        return ResponseEntity.ok(new StockResponse(id, stock));
    }
}
