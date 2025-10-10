package com.fullcycle.admin.catalog.application.category.update;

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

import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultUpdateCategoryUseCaseTest {

    @Mock
    private CategoryGateway categoryGateway;

    @InjectMocks
    private DefaultUpdateCategoryUseCase useCase;

    @BeforeEach
    void cleanUp() {
        reset(categoryGateway);
    }

    @Test
    void givenAValidCommand_whenCallsUpdateCategory_thenShouldReturnCategoryID() {
        final var category = Category.create("Film", null, true);

        final var expectedID = category.getId();
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.of(category.clone()));
        when(categoryGateway.update(any())).thenAnswer(returnsFirstArg());

        final var command = UpdateCategoryCommand.with(expectedID.getValue(), expectedName, expectedDescription, expectedIsActive);

        final var output = useCase.execute(command).get();

        assertNotNull(output);
        assertNotNull(output.id());

        verify(categoryGateway, times(1)).findBy(eq(expectedID));

        verify(categoryGateway, times(1)).update(argThat(updatedCategory ->
                Objects.equals(expectedName, updatedCategory.getName())
                        && Objects.equals(expectedDescription, updatedCategory.getDescription())
                        && Objects.equals(expectedIsActive, updatedCategory.isActive())
                        && Objects.equals(expectedID, updatedCategory.getId())
                        && Objects.equals(category.getCreatedAt(), updatedCategory.getCreatedAt())
                        && updatedCategory.getUpdatedAt().isAfter(category.getUpdatedAt())
                        && Objects.isNull(category.getDeletedAt())));
    }

    @Test
    void givenAInvalidName_whenCallsUpdateCategory_thenShouldReturnDomainException() {
        final var expectedCount = 1;
        final var expectedErrorMessage = "'name' should not be null";
        final var category = Category.create("Film", null, true);
        final var expectedID = category.getId();
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.of(category.clone()));

        final var command = UpdateCategoryCommand.with(expectedID.getValue(), null, expectedDescription, expectedIsActive);

        final var notification = useCase.execute(command).getLeft();

        assertEquals(expectedCount, notification.getErrors().size());
        assertEquals(expectedErrorMessage, notification.getErrors().getFirst().message());

        verify(categoryGateway, never()).update(any());
    }

    @Test
    void givenAValidInactivateCommand_whenCallsUpdateCategory_thenShouldReturnInactiveCategoryID() {
        final var category = Category.create("Film", null, true);

        final var expectedID = category.getId();
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = false;

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.of(category.clone()));
        when(categoryGateway.update(any())).thenAnswer(returnsFirstArg());

        assertTrue(category.isActive());
        assertNull(category.getDeletedAt());

        final var command = UpdateCategoryCommand.with(expectedID.getValue(), expectedName, expectedDescription, expectedIsActive);

        final var output = useCase.execute(command).get();

        assertNotNull(output);
        assertNotNull(output.id());

        verify(categoryGateway, times(1)).findBy(eq(expectedID));

        verify(categoryGateway, times(1)).update(argThat(updatedCategory ->
                Objects.equals(expectedName, updatedCategory.getName())
                        && Objects.equals(expectedIsActive, updatedCategory.isActive())
                        && Objects.nonNull(updatedCategory.getId())
                        && Objects.nonNull(updatedCategory.getCreatedAt())
                        && Objects.nonNull(updatedCategory.getUpdatedAt())
                        && Objects.nonNull(updatedCategory.getDeletedAt())
        ));
    }

    @Test
    void givenAValidCommand_whenGatewayThrowsRandomException_thenShouldReturnAException() {
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "Gateway error";
        final var category = Category.create("Film", null, true);
        final var expectedID = category.getId();
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.of(category.clone()));
        when(categoryGateway.update(any())).thenThrow(new IllegalStateException(expectedErrorMessage));

        final var command = UpdateCategoryCommand.with(expectedID.getValue(), expectedName, expectedDescription, expectedIsActive);

        final var notification = useCase.execute(command).getLeft();

        assertEquals(expectedErrorCount, notification.getErrors().size());
        assertEquals(expectedErrorMessage, notification.getErrors().getFirst().message());

        verify(categoryGateway, times(1)).findBy(eq(expectedID));

        verify(categoryGateway, times(1)).update(argThat(updatedCategory ->
                Objects.equals(expectedName, updatedCategory.getName())
                        && Objects.equals(expectedDescription, updatedCategory.getDescription())
                        && Objects.equals(expectedIsActive, updatedCategory.isActive())
                        && Objects.nonNull(updatedCategory.getId())
                        && Objects.nonNull(updatedCategory.getCreatedAt())
                        && Objects.nonNull(updatedCategory.getUpdatedAt())
                        && Objects.isNull(updatedCategory.getDeletedAt())
        ));
    }

    @Test
    void givenACommandWithInvalidID_whenCallsUpdateCategory_thenShouldReturnNotFoundException() {
        final var expectedID = CategoryID.from("123");
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "Category with ID 123 was not found";
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.empty());

        final var command = UpdateCategoryCommand.with(expectedID.getValue(), expectedName, expectedDescription, expectedIsActive);

        final var exception = assertThrows(DomainException.class, () -> useCase.execute(command));

        assertEquals(expectedErrorCount, exception.getErrors().size());
        assertEquals(expectedErrorMessage, exception.getErrors().getFirst().message());

        verify(categoryGateway, times(1)).findBy(eq(expectedID));

        verify(categoryGateway, never()).update(any());
    }
}