package com.codewalnut.catalog_service.dto;

import com.codewalnut.catalog_service.model.Category;

public record ProductResponse(
    String id,
    String name,
    Category category,
    Integer priceCents
) {}