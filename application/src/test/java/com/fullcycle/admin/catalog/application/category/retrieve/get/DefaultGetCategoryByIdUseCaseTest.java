package com.fullcycle.admin.catalog.application.category.retrieve.get;

import com.fullcycle.admin.catalog.domain.category.Category;
import com.fullcycle.admin.catalog.domain.category.CategoryGateway;
import com.fullcycle.admin.catalog.domain.category.CategoryID;
import com.fullcycle.admin.catalog.domain.exceptions.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultGetCategoryByIdUseCaseTest {

    @Mock
    private CategoryGateway categoryGateway;

    @InjectMocks
    private DefaultGetCategoryByIdUseCase useCase;

    @BeforeEach
    void cleanUp() {
        reset(categoryGateway);
    }

    @Test
    void givenAValidID_whenCallsGetCategory_thenShouldReturnCategory() {
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;
        final var category = Category.create(expectedName, expectedDescription, expectedIsActive);
        final var expectedID = category.getId();

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.of(category.clone()));

        final var output = useCase.execute(expectedID.getValue());

        assertEquals(expectedName, output.name());
        assertEquals(expectedDescription, output.description());
        assertEquals(expectedIsActive, output.active());
        assertEquals(expectedID, output.id());
        assertEquals(category.getCreatedAt(), output.createdAt());
        assertEquals(category.getUpdatedAt(), output.updatedAt());
        assertEquals(category.getDeletedAt(), output.deletedAt());
        assertEquals(CategoryOutput.from(category), output);

        verify(categoryGateway, times(1)).findBy(eq(expectedID));
    }


    @Test
    void givenAnInvalidID_whenCallsGetCategory_thenShouldReturnNotFoundException() {
        final var expectedErrorMessage = "Category with ID 123 was not found";
        final var expectedID = CategoryID.from("123");

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.empty());

        final var exception = assertThrows(DomainException.class, () -> useCase.execute(expectedID.getValue()));

        assertEquals(expectedErrorMessage, exception.getMessage());

        verify(categoryGateway, times(1)).findBy(eq(expectedID));
    }

    @Test
    void givenAValidId_whenGatewayThrowsRandomException_thenShouldReturnAException() {
        final var expectedErrorMessage = "Gateway error";
        final var expectedID = CategoryID.from("123");

        when(categoryGateway.findBy(eq(expectedID))).thenThrow(new IllegalStateException(expectedErrorMessage));

        final var exception = assertThrows(IllegalStateException.class, () -> useCase.execute(expectedID.getValue()));

        assertEquals(expectedErrorMessage, exception.getMessage());

        verify(categoryGateway, times(1)).findBy(eq(expectedID));
    }
}