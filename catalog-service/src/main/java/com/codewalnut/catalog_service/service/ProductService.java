
package com.codewalnut.catalog_service.service;

import java.util.List;
import java.util.Locale;

import com.codewalnut.catalog_service.dto.ProductResponse;
import com.codewalnut.catalog_service.dto.ProductSearchResponse;
import com.codewalnut.catalog_service.model.Category;
import com.codewalnut.catalog_service.model.Product;
import com.codewalnut.catalog_service.repository.ProductRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(
            ProductRepository repository) {
        this.repository = repository;
    }

    public ProductSearchResponse search(
            String q,
            String category,
            int page,
            int size) {

        String prefix = q == null
            ? ""
            : q.trim().toLowerCase(Locale.ROOT);

        if (prefix.length() > 80) {
            throw badRequest("q exceeds 80 characters");
        }

        if (page < 0 || page > 1000) {
            throw badRequest("Invalid page");
        }

        if (size < 1 || size > 100) {
            throw badRequest("Invalid size");
        }

        Category selectedCategory = null;

        if (category != null &&
                !category.trim().isEmpty()) {

            try {
                selectedCategory = Category.valueOf(
                    category.trim()
                );
            } catch (IllegalArgumentException ex) {
                throw badRequest("Invalid category");
            }
        }

        long total = repository.countActive(
            prefix,
            selectedCategory
        );

        List<Product> products =
            repository.findActivePage(
                prefix,
                selectedCategory,
                page,
                size
            );

        List<ProductResponse> items =
            products.stream()
                .map(product ->
                    new ProductResponse(
                        product.getId(),
                        product.getName(),
                        product.getCategory(),
                        product.getPriceCents()
                    )
                )
                .toList();

        long totalPages = total == 0
            ? 0
            : (total + size - 1) / size;

        return new ProductSearchResponse(
            items,
            page,
            size,
            total,
            totalPages
        );
    }

    private ResponseStatusException badRequest(
            String message) {

        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            message
        );
    }


public void updateVisibility(
        String id,
        boolean active) {

    boolean found = repository.updateVisibility(
        id,
        active
    );

    if (!found) {
        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Product not found"
        );
    }
}

}
