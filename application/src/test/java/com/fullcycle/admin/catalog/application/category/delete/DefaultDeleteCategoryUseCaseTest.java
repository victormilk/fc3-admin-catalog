package com.fullcycle.admin.catalog.application.category.delete;

import com.fullcycle.admin.catalog.domain.category.Category;
import com.fullcycle.admin.catalog.domain.category.CategoryGateway;
import com.fullcycle.admin.catalog.domain.category.CategoryID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DefaultDeleteCategoryUseCaseTest {

    @Mock
    private CategoryGateway categoryGateway;

    @InjectMocks
    private DefaultDeleteCategoryUseCase useCase;

    @BeforeEach
    void cleanUp() {
        reset(categoryGateway);
    }

    @Test
    void givenAValidID_whenCallsDeleteCategory_thenShouldBeOk() {
        final var category = Category.create("Films", "The most popular category", true);
        final var expectedID = category.getId();

        doNothing().when(categoryGateway).deleteBy(eq(expectedID));

        assertDoesNotThrow(() -> useCase.execute(expectedID.getValue()));

        verify(categoryGateway, times(1)).deleteBy(eq(expectedID));
    }

    @Test
    void givenAnInvalidID_whenCallsDeleteCategory_thenShouldBeOk() {
        final var expectedID = CategoryID.from("123");

        doNothing().when(categoryGateway).deleteBy(eq(expectedID));

        assertDoesNotThrow(() -> useCase.execute(expectedID.getValue()));

        verify(categoryGateway, times(1)).deleteBy(eq(expectedID));
    }

    @Test
    void givenAValidID_whenGatewayThrowsRandomException_thenShouldReturnAException() {
        final var expectedErrorMessage = "Gateway error";
        final var category = Category.create("Films", "The most popular category", true);
        final var expectedID = category.getId();

        doThrow(new IllegalArgumentException(expectedErrorMessage)).when(categoryGateway).deleteBy(eq(expectedID));

        final var exception = assertThrows(IllegalArgumentException.class, () -> useCase.execute(expectedID.getValue()));

        assertEquals(expectedErrorMessage, exception.getMessage());

        verify(categoryGateway, times(1)).deleteBy(eq(expectedID));
    }
}