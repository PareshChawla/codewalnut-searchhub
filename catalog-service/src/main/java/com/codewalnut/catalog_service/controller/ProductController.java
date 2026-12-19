
package com.codewalnut.catalog_service.controller;

import com.codewalnut.catalog_service.dto.ProductSearchResponse;
import com.codewalnut.catalog_service.service.ProductService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import com.codewalnut.catalog_service.dto.ProductVisibilityRequest;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/search")
    public ProductSearchResponse search(
            @RequestParam(defaultValue = "")
            String q,

            @RequestParam(required = false)
            String category,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        return productService.search(
            q,
            category,
            page,
            size
        );
    }


@PatchMapping("/{id}/visibility")
public ResponseEntity<Void> updateVisibility(
        @PathVariable String id,
        @Valid @RequestBody
        ProductVisibilityRequest request) {

    productService.updateVisibility(
        id,
        request.active()
    );

    return ResponseEntity.noContent().build();
}

}
