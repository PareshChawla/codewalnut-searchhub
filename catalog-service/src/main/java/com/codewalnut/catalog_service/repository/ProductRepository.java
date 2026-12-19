
package com.codewalnut.catalog_service.repository;

import java.util.List;

import com.codewalnut.catalog_service.model.Category;
import com.codewalnut.catalog_service.model.Product;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.core.query.Update;

@Repository
public class ProductRepository {

    private final MongoTemplate mongoTemplate;

    public ProductRepository(
            MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public long countActive(
            String prefix,
            Category category) {

        Query query = buildQuery(prefix, category);

        return mongoTemplate.count(
            query,
            Product.class
        );
    }

    public List<Product> findActivePage(
            String prefix,
            Category category,
            int page,
            int size) {

        Query query = buildQuery(prefix, category);

        query.with(Sort.by(
            Sort.Order.asc("nameKey"),
            Sort.Order.asc("id")
        ));

        query.skip((long) page * size);
        query.limit(size);

        return mongoTemplate.find(
            query,
            Product.class
        );
    }

    private Query buildQuery(
            String prefix,
            Category category) {

        Criteria criteria =
            Criteria.where("active").is(true);

        if (prefix != null && !prefix.isEmpty()) {
            criteria.and("nameKey").regex(
                "^" + escapeRegex(prefix)
            );
        }

        if (category != null) {
            criteria.and("category").is(category);
        }

        return new Query(criteria);
    }

    private String escapeRegex(String value) {

        StringBuilder escaped = new StringBuilder();

        String specialChars =
            "\\.^$|?*+()[]{}";

        for (char ch : value.toCharArray()) {

            if (specialChars.indexOf(ch) >= 0) {
                escaped.append('\\');
            }

            escaped.append(ch);
        }

        return escaped.toString();
    }


public boolean updateVisibility(
        String id,
        boolean active) {

    Query query = new Query(
        Criteria.where("id").is(id)
    );

    Update update = new Update()
        .set("active", active);

    var result = mongoTemplate.updateFirst(
        query,
        update,
        Product.class
    );

    return result.getMatchedCount() > 0;
}

}
