package com.fullcycle.admin.catalog.application.category.update;

import com.fullcycle.admin.catalog.domain.category.Category;
import com.fullcycle.admin.catalog.domain.category.CategoryGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultUpdateCategoryUseCaseTest {

    @Mock
    private CategoryGateway categoryGateway;

    @InjectMocks
    private DefaultUpdateCategoryUseCase useCase;

    @Test
    void givenAValidCommand_whenCallsUpdateCategory_shouldReturnCategoryID() {
        final var category = Category.create("Film", null, true);

        final var expectedID = category.getId();
        final var expectedName = "Films";
        final var expectedDescription = "The most popular category";
        final var expectedIsActive = true;

        when(categoryGateway.findBy(eq(expectedID))).thenReturn(Optional.of(category));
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
                        && updatedCategory.getUpdatedAt().equals(category.getUpdatedAt()) // TODO: Fix assertion
                        && Objects.isNull(category.getDeletedAt())));
    }
}