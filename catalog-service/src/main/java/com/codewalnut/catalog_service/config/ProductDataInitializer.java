
package com.codewalnut.catalog_service.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.codewalnut.catalog_service.model.Category;
import com.codewalnut.catalog_service.model.Product;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Query;

@Configuration
public class ProductDataInitializer {

    private static final int TOTAL_PRODUCTS = 50000;
    private static final int BATCH_SIZE = 1000;

    @Bean
    CommandLineRunner seedProducts(
            MongoTemplate mongoTemplate) {

        return args -> {

String databaseName = mongoTemplate
    .getCollection("products")
    .getNamespace()
    .getDatabaseName();

System.out.println(
    "SEED DATABASE: " + databaseName
);

long existingCount = mongoTemplate.count(
    new Query(),
    Product.class
);

System.out.println(
    "EXISTING PRODUCTS: " + existingCount
);

if (existingCount == 0) {

    System.out.println("Starting product seed...");

    insertFixtures(mongoTemplate);
    insertGeneratedProducts(mongoTemplate);

} else {
    System.out.println(
        "Skipping seed. Existing count: "
        + existingCount
    );
}

            if (existingCount == 0) {
                insertFixtures(mongoTemplate);
                insertGeneratedProducts(mongoTemplate);
            }

            createIndexes(mongoTemplate);

            System.out.println(
                "Product initialization completed."
            );
        };
    }

    private void insertFixtures(
            MongoTemplate mongoTemplate) {

        List<Product> fixtures = List.of(

            new Product(
                "FIX-001",
                "Alpha Drill",
                "alpha drill",
                Category.TOOLS,
                10000,
                true
            ),

            new Product(
                "FIX-002",
                "Alpha Drill",
                "alpha drill",
                Category.TOOLS,
                12000,
                true
            ),

            new Product(
                "FIX-003",
                "Alpha Driver",
                "alpha driver",
                Category.TOOLS,
                15000,
                true
            ),

            new Product(
                "FIX-004",
                "Alpha Hidden",
                "alpha hidden",
                Category.TOOLS,
                9000,
                false
            ),

            new Product(
                "FIX-005",
                "A+B Adapter",
                "a+b adapter",
                Category.ELECTRONICS,
                2500,
                true
            ),

            new Product(
                "FIX-006",
                "AB Adapter",
                "ab adapter",
                Category.ELECTRONICS,
                3000,
                true
            ),

            new Product(
                "FIX-007",
                "Alpha Notebook",
                "alpha notebook",
                Category.OFFICE,
                5000,
                true
            )
        );

        mongoTemplate.insert(
            fixtures,
            Product.class
        );

        System.out.println("Inserted 7 fixtures.");
    }

    private void insertGeneratedProducts(
            MongoTemplate mongoTemplate) {

        List<Product> batch =
            new ArrayList<>(BATCH_SIZE);

        Category[] categories = Category.values();

        for (int i = 1; i <= TOTAL_PRODUCTS; i++) {

            String id = String.format(
                Locale.ROOT,
                "ITEM-%05d",
                i
            );

            String name = String.format(
                Locale.ROOT,
                "Item %05d",
                i
            );

            String nameKey = name.toLowerCase(
                Locale.ROOT
            );

            Category category = categories[
                (i - 1) % categories.length
            ];

            int priceCents = 1000 + (i % 50000);

            boolean active = i % 10 != 0;

            Product product = new Product(
                id,
                name,
                nameKey,
                category,
                priceCents,
                active
            );

            batch.add(product);

            if (batch.size() == BATCH_SIZE) {
                insertBatch(mongoTemplate, batch);
            }
        }

        if (!batch.isEmpty()) {
            insertBatch(mongoTemplate, batch);
        }

        System.out.println(
            "Inserted 50000 generated products."
        );
    }

    private void insertBatch(
            MongoTemplate mongoTemplate,
            List<Product> batch) {

        mongoTemplate.bulkOps(
            BulkOperations.BulkMode.UNORDERED,
            Product.class
        ).insert(batch).execute();

        batch.clear();
    }

    private void createIndexes(
            MongoTemplate mongoTemplate) {

        var indexOps = mongoTemplate.indexOps(
            Product.class
        );

        indexOps.createIndex(
            new Index()
                .on("active", Sort.Direction.ASC)
                .on("nameKey", Sort.Direction.ASC)
                .on("id", Sort.Direction.ASC)
                .named("active_name_id_idx")
        );

        indexOps.createIndex(
            new Index()
                .on("active", Sort.Direction.ASC)
                .on("category", Sort.Direction.ASC)
                .on("nameKey", Sort.Direction.ASC)
                .on("id", Sort.Direction.ASC)
                .named("active_category_name_id_idx")
        );
    }
}
