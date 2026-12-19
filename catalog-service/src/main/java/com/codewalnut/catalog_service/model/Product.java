package com.codewalnut.catalog_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "products")
public class Product {

    @Id
    private String id;

    private String name;
    private String nameKey;
    private Category category;
    private Integer priceCents;
    private Boolean active;

    public Product() {
    }

    public Product(
            String id,
            String name,
            String nameKey,
            Category category,
            Integer priceCents,
            Boolean active) {

        this.id = id;
        this.name = name;
        this.nameKey = nameKey;
        this.category = category;
        this.priceCents = priceCents;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNameKey() {
        return nameKey;
    }

    public Category getCategory() {
        return category;
    }

    public Integer getPriceCents() {
        return priceCents;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}