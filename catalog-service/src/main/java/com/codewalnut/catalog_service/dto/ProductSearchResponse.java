package com.codewalnut.catalog_service.dto;

import java.util.List;

public record ProductSearchResponse(
    List<ProductResponse> items,
    int page,
    int size,
    long total,
    long totalPages
) {}