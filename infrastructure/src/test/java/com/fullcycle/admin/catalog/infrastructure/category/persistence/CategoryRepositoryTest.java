package com.fullcycle.admin.catalog.infrastructure.category.persistence;

import com.fullcycle.admin.catalog.domain.category.Category;
import com.fullcycle.admin.catalog.infrastructure.MySQLGatewayTest;
import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

@MySQLGatewayTest
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void givenAnInvalidNullName_whenCallsCreate_thenShouldReturnError() {
        final var expectedProperty = "name";
        final var expectedMessage = "not-null property references a null or transient value: com.fullcycle.admin.catalog.infrastructure.category.persistence.CategoryJpaEntity.name";
        final var category = Category.create("Films", "The most popular category", true);

        final var entity = CategoryJpaEntity.from(category);
        entity.setName(null);

        final var exception = assertThrows(DataIntegrityViolationException.class, () -> categoryRepository.save(entity));

        final var cause = assertInstanceOf(PropertyValueException.class, exception.getCause());

        assertEquals(expectedProperty, cause.getPropertyName());
        assertEquals(expectedMessage, cause.getMessage());
    }

    @Test
    void givenAnInvalidNullCreatedAt_whenCallsCreate_thenShouldReturnError() {
        final var expectedProperty = "createdAt";
        final var expectedMessage = "not-null property references a null or transient value: com.fullcycle.admin.catalog.infrastructure.category.persistence.CategoryJpaEntity.createdAt";
        final var category = Category.create("Films", "The most popular category", true);

        final var entity = CategoryJpaEntity.from(category);
        entity.setCreatedAt(null);

        final var exception = assertThrows(DataIntegrityViolationException.class, () -> categoryRepository.save(entity));

        final var cause = assertInstanceOf(PropertyValueException.class, exception.getCause());

        assertEquals(expectedProperty, cause.getPropertyName());
        assertEquals(expectedMessage, cause.getMessage());
    }

    @Test
    void givenAnInvalidNullUpdatedAt_whenCallsCreate_thenShouldReturnError() {
        final var expectedProperty = "updatedAt";
        final var expectedMessage = "not-null property references a null or transient value: com.fullcycle.admin.catalog.infrastructure.category.persistence.CategoryJpaEntity.updatedAt";
        final var category = Category.create("Films", "The most popular category", true);

        final var entity = CategoryJpaEntity.from(category);
        entity.setUpdatedAt(null);

        final var exception = assertThrows(DataIntegrityViolationException.class, () -> categoryRepository.save(entity));

        final var cause = assertInstanceOf(PropertyValueException.class, exception.getCause());

        assertEquals(expectedProperty, cause.getPropertyName());
        assertEquals(expectedMessage, cause.getMessage());
    }
}