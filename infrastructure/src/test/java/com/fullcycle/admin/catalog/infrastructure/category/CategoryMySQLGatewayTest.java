package com.fullcycle.admin.catalog.infrastructure.category;

import com.fullcycle.admin.catalog.domain.category.Category;
import com.fullcycle.admin.catalog.domain.category.CategoryID;
import com.fullcycle.admin.catalog.domain.category.CategorySearchQuery;
import com.fullcycle.admin.catalog.infrastructure.MySQLGatewayTest;
import com.fullcycle.admin.catalog.infrastructure.category.persistence.CategoryJpaEntity;
import com.fullcycle.admin.catalog.infrastructure.category.persistence.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @Test
    void givenAValidCategory_whenCallsUpdate_thenShouldReturnAUpdatedCategory() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create("Film", null, expectedIsActive);

        assertEquals(0, categoryRepository.count());

        categoryRepository.saveAndFlush(CategoryJpaEntity.from(category));

        assertEquals(1, categoryRepository.count());

        final var opOldPersistedCategory = categoryRepository.findById(category.getId().getValue());
        assertTrue(opOldPersistedCategory.isPresent());

        final var oldPersistedCategory = opOldPersistedCategory.get();

        assertEquals("Film", oldPersistedCategory.getName());
        assertNull(oldPersistedCategory.getDescription());
        assertEquals(expectedIsActive, oldPersistedCategory.isActive());

        final var updatedCategory = category.clone().update(expectedName, expectedDescription, expectedIsActive);
        final var actualCategory = categoryGateway.update(updatedCategory);

        assertEquals(category.getId(), actualCategory.getId());
        assertEquals(expectedName, actualCategory.getName());
        assertEquals(expectedDescription, actualCategory.getDescription());
        assertEquals(expectedIsActive, actualCategory.isActive());
        assertEquals(category.getCreatedAt(), actualCategory.getCreatedAt());
        assertTrue(actualCategory.getUpdatedAt().isAfter(category.getUpdatedAt()));
        assertEquals(category.getDeletedAt(), actualCategory.getDeletedAt());
        assertNull(actualCategory.getDeletedAt());

        final var opPersistedCategory = categoryRepository.findById(actualCategory.getId().getValue());
        assertTrue(opPersistedCategory.isPresent());

        final var persistedCategory = opPersistedCategory.get();

        assertEquals(category.getId().getValue(), persistedCategory.getId());
        assertEquals(expectedName, persistedCategory.getName());
        assertEquals(expectedDescription, persistedCategory.getDescription());
        assertEquals(expectedIsActive, persistedCategory.isActive());
        assertEquals(category.getCreatedAt(), persistedCategory.getCreatedAt());
        assertTrue(persistedCategory.getUpdatedAt().isAfter(category.getUpdatedAt()));
        assertEquals(category.getDeletedAt(), persistedCategory.getDeletedAt());
        assertNull(actualCategory.getDeletedAt());
    }

    @Test
    void givenAPrePersistedCategoryAndValidCategoryID_whenCallsDeleteBy_thenShouldDeleteCategory() {
        final var category = Category.create("Films", null, true);

        assertEquals(0, categoryRepository.count());

        categoryRepository.saveAndFlush(CategoryJpaEntity.from(category));

        assertEquals(1, categoryRepository.count());

        categoryGateway.deleteBy(category.getId());

        assertEquals(0, categoryRepository.count());
    }

    @Test
    void givenAnInvalidCategoryID_whenCallsDeleteBy_thenShouldBeOk() {
        assertEquals(0, categoryRepository.count());

        categoryGateway.deleteBy(CategoryID.from("invalid-id"));

        assertEquals(0, categoryRepository.count());
    }

    @Test
    void givenAPrePersistedCategoryAndValidCategoryID_whenCallsFindById_thenShouldReturnCategory() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);

        assertEquals(0, categoryRepository.count());

        categoryRepository.saveAndFlush(CategoryJpaEntity.from(category));

        assertEquals(1, categoryRepository.count());

        final var opPersistedCategory = categoryGateway.findBy(category.getId());
        assertTrue(opPersistedCategory.isPresent());

        final var persistedCategory = opPersistedCategory.get();

        assertEquals(category.getId(), persistedCategory.getId());
        assertEquals(expectedName, persistedCategory.getName());
        assertEquals(expectedDescription, persistedCategory.getDescription());
        assertEquals(expectedIsActive, persistedCategory.isActive());
        assertEquals(category.getCreatedAt(), persistedCategory.getCreatedAt());
        assertEquals(category.getUpdatedAt(), persistedCategory.getUpdatedAt());
        assertEquals(category.getDeletedAt(), persistedCategory.getDeletedAt());
        assertNull(persistedCategory.getDeletedAt());
    }

    @Test
    void givenAValidCategoryIDNotStored_whenCallsFindById_thenShouldReturnEmpty() {
        assertEquals(0, categoryRepository.count());

        final var opPersistedCategory = categoryGateway.findBy(CategoryID.from("empty"));

        assertTrue(opPersistedCategory.isEmpty());
    }

    @Test
    void givenPrePersistedCategories_whenCallsFindAll_thenShouldReturnPaginated() {
        final var expectedPage = 0;
        final var expectedPerPage = 1;
        final var expectedTotal = 3;

        final var films = Category.create("Films", null, true);
        final var series = Category.create("Series", null, true);
        final var documentaries = Category.create("Documentaries", null, true);

        assertEquals(0, categoryRepository.count());

        categoryRepository.saveAll(List.of(
                CategoryJpaEntity.from(films),
                CategoryJpaEntity.from(series),
                CategoryJpaEntity.from(documentaries)
        ));

        assertEquals(3, categoryRepository.count());

        final var query = new CategorySearchQuery(0, 1, "", "name", "asc");
        final var result = categoryGateway.findAll(query);

        assertEquals(expectedPage, result.currentPage());
        assertEquals(expectedPerPage, result.perPage());
        assertEquals(expectedTotal, result.total());
        assertEquals(expectedPerPage, result.items().size());
        assertEquals(documentaries.getId(), result.items().getFirst().getId());
    }

    @Test
    void givenEmptyCategoriesTable_whenCallsFindAll_thenShouldReturnEmptyPage() {
        final var expectedPage = 0;
        final var expectedPerPage = 1;
        final var expectedTotal = 0;

        assertEquals(0, categoryRepository.count());

        final var query = new CategorySearchQuery(0, 1, "", "name", "asc");
        final var result = categoryGateway.findAll(query);

        assertEquals(expectedPage, result.currentPage());
        assertEquals(expectedPerPage, result.perPage());
        assertEquals(expectedTotal, result.total());
        assertEquals(expectedTotal, result.items().size());
    }

    @Test
    void givenFollowPagination_whenCallsFindAll_thenShouldReturnPaginated() {
        var expectedPage = 0;
        final var expectedPerPage = 1;
        final var expectedTotal = 3;

        final var films = Category.create("Films", null, true);
        final var series = Category.create("Series", null, true);
        final var documentaries = Category.create("Documentaries", null, true);

        assertEquals(0, categoryRepository.count());

        categoryRepository.saveAll(List.of(
                CategoryJpaEntity.from(films),
                CategoryJpaEntity.from(series),
                CategoryJpaEntity.from(documentaries)
        ));

        assertEquals(3, categoryRepository.count());

        var query = new CategorySearchQuery(0, 1, "", "name", "asc");
        var result = categoryGateway.findAll(query);

        assertEquals(expectedPage, result.currentPage());
        assertEquals(expectedPerPage, result.perPage());
        assertEquals(expectedTotal, result.total());
        assertEquals(expectedPerPage, result.items().size());
        assertEquals(documentaries.getId(), result.items().getFirst().getId());

        expectedPage = 1;
        query = new CategorySearchQuery(1, 1, "", "name", "asc");
        result = categoryGateway.findAll(query);

        assertEquals(expectedPage, result.currentPage());
        assertEquals(expectedPerPage, result.perPage());
        assertEquals(expectedTotal, result.total());
        assertEquals(expectedPerPage, result.items().size());
        assertEquals(films.getId(), result.items().getFirst().getId());

        expectedPage = 2;
        query = new CategorySearchQuery(2, 1, "", "name", "asc");
        result = categoryGateway.findAll(query);

        assertEquals(expectedPage, result.currentPage());
        assertEquals(expectedPerPage, result.perPage());
        assertEquals(expectedTotal, result.total());
        assertEquals(expectedPerPage, result.items().size());
        assertEquals(series.getId(), result.items().getFirst().getId());
    }

    @Test
    void givenPrePersistedCategoriesAndDocAsTerms_whenCallsFindAllAndTermsMatchesCategoryName_thenShouldReturnPaginated() {
        final var expectedPage = 0;
        final var expectedPerPage = 1;
        final var expectedTotal = 1;

        final var films = Category.create("Films", null, true);
        final var series = Category.create("Series", null, true);
        final var documentaries = Category.create("Documentaries", null, true);

        assertEquals(0, categoryRepository.count());

        categoryRepository.saveAll(List.of(
                CategoryJpaEntity.from(films),
                CategoryJpaEntity.from(series),
                CategoryJpaEntity.from(documentaries)
        ));

        assertEquals(3, categoryRepository.count());

        final var query = new CategorySearchQuery(0, 1, "doc", "name", "asc");
        final var result = categoryGateway.findAll(query);

        assertEquals(expectedPage, result.currentPage());
        assertEquals(expectedPerPage, result.perPage());
        assertEquals(expectedTotal, result.total());
        assertEquals(expectedPerPage, result.items().size());
        assertEquals(documentaries.getId(), result.items().getFirst().getId());
    }

    @Test
    void givenPrePersistedCategoriesAndMostPopularAsTerms_whenCallsFindAllAndTermsMatchesCategoryDescription_thenShouldReturnPaginated() {
        final var expectedPage = 0;
        final var expectedPerPage = 1;
        final var expectedTotal = 1;

        final var films = Category.create("Films", "The most popular category", true);
        final var series = Category.create("Series", "One of popular category", true);
        final var documentaries = Category.create("Documentaries", "The less popular category", true);

        assertEquals(0, categoryRepository.count());

        categoryRepository.saveAll(List.of(
                CategoryJpaEntity.from(films),
                CategoryJpaEntity.from(series),
                CategoryJpaEntity.from(documentaries)
        ));

        assertEquals(3, categoryRepository.count());

        final var query = new CategorySearchQuery(0, 1, "MOST POPULAR", "name", "asc");
        final var result = categoryGateway.findAll(query);

        assertEquals(expectedPage, result.currentPage());
        assertEquals(expectedPerPage, result.perPage());
        assertEquals(expectedTotal, result.total());
        assertEquals(expectedPerPage, result.items().size());
        assertEquals(films.getId(), result.items().getFirst().getId());
    }
}