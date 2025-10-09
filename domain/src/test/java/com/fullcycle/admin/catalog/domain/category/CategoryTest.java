package com.fullcycle.admin.catalog.domain.category;

import com.fullcycle.admin.catalog.domain.exceptions.DomainException;
import com.fullcycle.admin.catalog.domain.validation.handler.ThrowsValidationHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryTest {

    @Test
    void givenAValidParams_whenCallNewCategory_thenInstantiateACategory() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        assertNotNull(category);
        assertNotNull(category.getId());
        assertEquals(expectedName, category.getName());
        assertEquals(expectedDescription, category.getDescription());
        assertEquals(expectedIsActive, category.isActive());
        assertNotNull(category.getCreatedAt());
        assertNotNull(category.getUpdatedAt());
        assertNull(category.getDeletedAt());
    }

    @Test
    void givenAnInvalidNullName_whenCallNewCategoryAndValidate_thenShouldReceiveError() {
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be null";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create(null, expectedDescription, expectedIsActive);

        final var handler = new ThrowsValidationHandler();
        final var exception =
                assertThrows(DomainException.class, () -> category.validate(handler));

        assertEquals(expectedErrorCount, exception.getErrors().size());
        assertEquals(expectedErrorMessage, exception.getErrors().getFirst().message());
    }

    @Test
    void givenAnInvalidEmptyName_whenCallNewCategoryAndValidate_thenShouldReceiveError() {
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be empty";
        final var expectedName = "  ";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        final var handler = new ThrowsValidationHandler();
        final var exception =
                assertThrows(DomainException.class, () -> category.validate(handler));

        assertEquals(expectedErrorCount, exception.getErrors().size());
        assertEquals(expectedErrorMessage, exception.getErrors().getFirst().message());
    }

    @Test
    void givenAnInvalidNameLengthLessThan3_whenCallNewCategoryAndValidate_thenShouldReceiveError() {
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters long";
        final var expectedName = "Fi ";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        final var handler = new ThrowsValidationHandler();
        final var exception =
                assertThrows(DomainException.class, () -> category.validate(handler));

        assertEquals(expectedErrorCount, exception.getErrors().size());
        assertEquals(expectedErrorMessage, exception.getErrors().getFirst().message());
    }

    @Test
    void givenAnInvalidNameLengthGreaterThan255_whenCallNewCategoryAndValidate_thenShouldReceiveError() {
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters long";
        final var expectedName = "F".repeat(256);
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        final var handler = new ThrowsValidationHandler();
        final var exception =
                assertThrows(DomainException.class, () -> category.validate(handler));

        assertEquals(expectedErrorCount, exception.getErrors().size());
        assertEquals(expectedErrorMessage, exception.getErrors().getFirst().message());
    }

    @Test
    void givenAValidEmptyDescription_whenCallNewCategoryAndValidate_thenInstantiateACategory() {
        final var expectedName = "Films";
        final var expectedDescription = "  ";
        final var expectedIsActive = true;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        assertDoesNotThrow(() -> category.validate(new ThrowsValidationHandler()));

        assertNotNull(category);
        assertNotNull(category.getId());
        assertEquals(expectedName, category.getName());
        assertEquals(expectedDescription, category.getDescription());
        assertEquals(expectedIsActive, category.isActive());
        assertNotNull(category.getCreatedAt());
        assertNotNull(category.getUpdatedAt());
        assertNull(category.getDeletedAt());
    }


    @Test
    void givenAValidFalseIsActive_whenCallNewCategoryAndValidate_thenInstantiateACategory() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = false;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        assertDoesNotThrow(() -> category.validate(new ThrowsValidationHandler()));

        assertNotNull(category);
        assertNotNull(category.getId());
        assertEquals(expectedName, category.getName());
        assertEquals(expectedDescription, category.getDescription());
        assertEquals(expectedIsActive, category.isActive());
        assertNotNull(category.getCreatedAt());
        assertNotNull(category.getUpdatedAt());
        assertNotNull(category.getDeletedAt());
    }

    @Test
    void givenAValidActiveCategory_whenCallDeactivate_thenReturnCategoryDeactivated() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = false;

        final var activatedCategory = Category.create(expectedName, expectedDescription, true);

        assertDoesNotThrow(() -> activatedCategory.validate(new ThrowsValidationHandler()));

        final var createdAt = activatedCategory.getCreatedAt();
        final var updatedAt = activatedCategory.getUpdatedAt();

        assertTrue(activatedCategory.isActive());
        assertNull(activatedCategory.getDeletedAt());

        final var deactivatedCategory = activatedCategory.deactivate();

        assertDoesNotThrow(() -> deactivatedCategory.validate(new ThrowsValidationHandler()));

        assertNotNull(deactivatedCategory);
        assertEquals(activatedCategory.getId(), deactivatedCategory.getId());
        assertEquals(expectedName, deactivatedCategory.getName());
        assertEquals(expectedDescription, deactivatedCategory.getDescription());
        assertEquals(expectedIsActive, deactivatedCategory.isActive());
        assertEquals(createdAt, deactivatedCategory.getCreatedAt());
        assertTrue(deactivatedCategory.getUpdatedAt().isAfter(updatedAt));
        assertNotNull(deactivatedCategory.getDeletedAt());
    }

    @Test
    void givenAValidInactiveCategory_whenCallActivate_thenReturnCategoryActivated() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var deactivatedCategory = Category.create(expectedName, expectedDescription, false);

        assertDoesNotThrow(() -> deactivatedCategory.validate(new ThrowsValidationHandler()));

        final var createdAt = deactivatedCategory.getCreatedAt();
        final var updatedAt = deactivatedCategory.getUpdatedAt();

        assertFalse(deactivatedCategory.isActive());
        assertNotNull(deactivatedCategory.getDeletedAt());

        final var activatedCategory = deactivatedCategory.activate();

        assertDoesNotThrow(() -> activatedCategory.validate(new ThrowsValidationHandler()));

        assertNotNull(activatedCategory);
        assertEquals(deactivatedCategory.getId(), activatedCategory.getId());
        assertEquals(expectedName, activatedCategory.getName());
        assertEquals(expectedDescription, activatedCategory.getDescription());
        assertEquals(expectedIsActive, activatedCategory.isActive());
        assertEquals(createdAt, activatedCategory.getCreatedAt());
        assertTrue(activatedCategory.getUpdatedAt().isAfter(updatedAt));
        assertNull(activatedCategory.getDeletedAt());
    }

    @Test
    void givenAValidCategory_whenCallUpdate_thenReturnUpdatedDeactivatedCategory() {
        final var expectedName = "Series";
        final var expectedDescription = "The most popular series";
        final var expectedIsActive = true;

        final var deactivatedCategory = Category.create("Films", "The most popular category", false);

        assertDoesNotThrow(() -> deactivatedCategory.validate(new ThrowsValidationHandler()));

        final var createdAt = deactivatedCategory.getCreatedAt();
        final var updatedAt = deactivatedCategory.getUpdatedAt();

        assertFalse(deactivatedCategory.isActive());
        assertNotNull(deactivatedCategory.getDeletedAt());

        final var updatedCategory = deactivatedCategory.update(expectedName, expectedDescription, expectedIsActive);

        assertDoesNotThrow(() -> updatedCategory.validate(new ThrowsValidationHandler()));

        assertNotNull(updatedCategory);
        assertEquals(deactivatedCategory.getId(), updatedCategory.getId());
        assertEquals(expectedName, updatedCategory.getName());
        assertEquals(expectedDescription, updatedCategory.getDescription());
        assertEquals(expectedIsActive, updatedCategory.isActive());
        assertEquals(createdAt, updatedCategory.getCreatedAt());
        assertTrue(updatedCategory.getUpdatedAt().isAfter(updatedAt));
        assertNull(updatedCategory.getDeletedAt());
    }

    @Test
    void givenAValidInactivatedCategory_whenCallUpdate_thenReturnUpdatedActivatedCategory() {
        final var expectedName = "Series";
        final var expectedDescription = "The most popular series";
        final var expectedIsActive = false;

        final var activatedCategory = Category.create("Films", "The most popular category", true);

        assertDoesNotThrow(() -> activatedCategory.validate(new ThrowsValidationHandler()));

        final var createdAt = activatedCategory.getCreatedAt();
        final var updatedAt = activatedCategory.getUpdatedAt();

        assertTrue(activatedCategory.isActive());
        assertNull(activatedCategory.getDeletedAt());

        final var updatedCategory = activatedCategory.update(expectedName, expectedDescription, expectedIsActive);

        assertDoesNotThrow(() -> updatedCategory.validate(new ThrowsValidationHandler()));

        assertNotNull(updatedCategory);
        assertEquals(activatedCategory.getId(), updatedCategory.getId());
        assertEquals(expectedName, updatedCategory.getName());
        assertEquals(expectedDescription, updatedCategory.getDescription());
        assertEquals(expectedIsActive, updatedCategory.isActive());
        assertEquals(createdAt, updatedCategory.getCreatedAt());
        assertTrue(updatedCategory.getUpdatedAt().isAfter(updatedAt));
        assertNotNull(updatedCategory.getDeletedAt());
    }

    @Test
    void givenAValidInactivatedCategory_whenCallUpdateWithInvalidParams_thenReturnUpdatedCategory() {
        final var expectedDescription = "The most popular series";
        final var expectedIsActive = true;

        final var category = Category.create("Films", "The most popular category", expectedIsActive);

        assertDoesNotThrow(() -> category.validate(new ThrowsValidationHandler()));

        final var createdAt = category.getCreatedAt();
        final var updatedAt = category.getUpdatedAt();

        final var updatedCategory = category.update(null, expectedDescription, expectedIsActive);

        assertNotNull(updatedCategory);
        assertEquals(category.getId(), updatedCategory.getId());
        assertNull(updatedCategory.getName());
        assertEquals(expectedDescription, updatedCategory.getDescription());
        assertEquals(expectedIsActive, updatedCategory.isActive());
        assertEquals(createdAt, updatedCategory.getCreatedAt());
        assertTrue(updatedCategory.getUpdatedAt().isAfter(updatedAt));
        assertNull(updatedCategory.getDeletedAt());
    }
}