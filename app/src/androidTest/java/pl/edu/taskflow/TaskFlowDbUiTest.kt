package pl.edu.taskflow

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pl.edu.taskflow.data.local.RoomTaskRepository
import pl.edu.taskflow.data.local.TaskFlowDatabase

@RunWith(AndroidJUnit4::class)
class TaskFlowDbUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: TaskFlowDatabase
    private lateinit var viewModel: TasksViewModel

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TaskFlowDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repository = RoomTaskRepository(database.taskDao())
        viewModel = TasksViewModel(repository)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addTaskThroughUi_persistsInRoomAndDisplaysOnList() {
        composeTestRule.setContent {
            TaskFlowApp(tasksViewModel = viewModel)
        }

        // 1. Kliknij FAB dodawania zadania
        composeTestRule.onNodeWithTag("fab_add_task").performClick()

        // 2. Wprowadź tytuł zadania i zapisz
        composeTestRule.onNodeWithTag("input_task_title")
            .performTextInput("Zadanie z bazy SQLite")
        composeTestRule.onNodeWithTag("btn_save_task").performClick()

        // 3. Sprawdź, czy po powrocie na listę zadanie jest widoczne (pobrane z Room Flow)
        composeTestRule.onNodeWithText("Zadanie z bazy SQLite")
            .assertIsDisplayed()
    }
}