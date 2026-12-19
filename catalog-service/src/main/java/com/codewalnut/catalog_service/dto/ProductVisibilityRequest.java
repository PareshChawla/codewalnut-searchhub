package com.codewalnut.catalog_service.dto;

import jakarta.validation.constraints.NotNull;

public record ProductVisibilityRequest(

    @NotNull
    Boolean active

) {}
