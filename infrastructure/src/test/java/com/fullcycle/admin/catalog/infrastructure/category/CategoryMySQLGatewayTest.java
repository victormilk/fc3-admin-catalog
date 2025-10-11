package com.fullcycle.admin.catalog.infrastructure.category;

import com.fullcycle.admin.catalog.domain.category.Category;
import com.fullcycle.admin.catalog.infrastructure.MySQLGatewayTest;
import com.fullcycle.admin.catalog.infrastructure.category.persistence.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


@MySQLGatewayTest
class CategoryMySQLGatewayTest {

    @Autowired
    private CategoryMySQLGateway categoryGateway;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void givenAValidCategory_whenCallsCreate_thenShouldReturnANewCategory() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        assertEquals(0, categoryRepository.count());

        final var createdCategory = categoryGateway.create(category);

        assertEquals(1, categoryRepository.count());

        assertEquals(category.getId(), createdCategory.getId());
        assertEquals(expectedName, createdCategory.getName());
        assertEquals(expectedDescription, createdCategory.getDescription());
        assertEquals(expectedIsActive, createdCategory.isActive());
        assertEquals(category.getCreatedAt(), createdCategory.getCreatedAt());
        assertEquals(category.getUpdatedAt(), createdCategory.getUpdatedAt());
        assertEquals(category.getDeletedAt(), createdCategory.getDeletedAt());

        final var opPersistedCategory = categoryRepository.findById(createdCategory.getId().getValue());
        assertTrue(opPersistedCategory.isPresent());

        final var persistedCategory = opPersistedCategory.get();

        assertEquals(category.getId().getValue(), persistedCategory.getId());
        assertEquals(expectedName, persistedCategory.getName());
        assertEquals(expectedDescription, persistedCategory.getDescription());
        assertEquals(expectedIsActive, persistedCategory.isActive());
        assertEquals(category.getCreatedAt(), persistedCategory.getCreatedAt());
        assertEquals(category.getUpdatedAt(), persistedCategory.getUpdatedAt());
        assertEquals(category.getDeletedAt(), persistedCategory.getDeletedAt());
    }
}