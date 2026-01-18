package dev.panuszewski.endlesstodo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.panuszewski.endlesstodo.application.AddItemToSectionUseCase
import dev.panuszewski.endlesstodo.application.AppDependencies
import dev.panuszewski.endlesstodo.application.CompleteItemUseCase
import dev.panuszewski.endlesstodo.application.CreateCustomSectionUseCase
import dev.panuszewski.endlesstodo.application.CreateSectionUseCase
import dev.panuszewski.endlesstodo.application.DeleteItemUseCase
import dev.panuszewski.endlesstodo.application.DeleteSectionUseCase
import dev.panuszewski.endlesstodo.application.GetAllSectionsUseCase
import dev.panuszewski.endlesstodo.application.MoveItemBetweenSectionsUseCase
import dev.panuszewski.endlesstodo.application.MoveSectionUseCase
import dev.panuszewski.endlesstodo.application.RenameSectionUseCase
import dev.panuszewski.endlesstodo.application.ReorderItemWithinSectionUseCase
import dev.panuszewski.endlesstodo.ui.TodoListScreen
import dev.panuszewski.endlesstodo.ui.TodoListViewModel

@Composable
fun App() {
    val dependencies = remember { AppDependencies() }
    val viewModel = remember {
        TodoListViewModel(
            getAllSectionsUseCase = GetAllSectionsUseCase(dependencies.sectionRepository),
            addItemToSectionUseCase = AddItemToSectionUseCase(dependencies.sectionRepository),
            completeItemUseCase = CompleteItemUseCase(dependencies.sectionRepository),
            createSectionUseCase = CreateSectionUseCase(dependencies.sectionRepository),
            createCustomSectionUseCase = CreateCustomSectionUseCase(dependencies.sectionRepository),
            renameSectionUseCase = RenameSectionUseCase(dependencies.sectionRepository),
            deleteSectionUseCase = DeleteSectionUseCase(dependencies.sectionRepository),
            deleteItemUseCase = DeleteItemUseCase(dependencies.sectionRepository),
            moveSectionUseCase = MoveSectionUseCase(dependencies.sectionRepository),
            reorderItemUseCase = ReorderItemWithinSectionUseCase(dependencies.sectionRepository),
            moveItemBetweenSectionsUseCase = MoveItemBetweenSectionsUseCase(dependencies.sectionRepository),
            sectionRepository = dependencies.sectionRepository
        )
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            TodoListScreen(viewModel = viewModel)
        }
    }
}
