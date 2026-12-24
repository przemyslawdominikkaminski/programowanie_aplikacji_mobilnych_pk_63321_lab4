package pl.edu.taskflow

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeTaskRepository
    private lateinit var viewModel: TasksViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeTaskRepository()
        viewModel = TasksViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addTask_withBlankTitle_isIgnored() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.tasks.collect()
        }

        viewModel.addTask("   ", "Opis nieistotny")
        advanceUntilIdle()

        val tasks = viewModel.tasks.value
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun addTask_withValidTitle_addsToRepository() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.tasks.collect()
        }

        viewModel.addTask("Kupić mleko", "2% z lodówki")
        advanceUntilIdle()

        val tasks = viewModel.tasks.value
        assertEquals(1, tasks.size)
        assertEquals("Kupić mleko", tasks[0].title)
        assertFalse(tasks[0].isCompleted)
    }

    @Test
    fun toggleTaskCompleted_updatesStatus() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.tasks.collect()
        }

        viewModel.addTask("Zrobić lab 4", "Room i testy")
        advanceUntilIdle()

        val taskId = viewModel.tasks.value.first().id
        viewModel.toggleTaskCompleted(taskId)
        advanceUntilIdle()

        assertTrue(viewModel.tasks.value.first().isCompleted)
    }

    @Test
    fun deleteTask_removesFromRepository() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.tasks.collect()
        }

        viewModel.addTask("Do usunięcia", "")
        advanceUntilIdle()

        val taskId = viewModel.tasks.value.first().id
        viewModel.deleteTask(taskId)
        advanceUntilIdle()

        assertTrue(viewModel.tasks.value.isEmpty())
    }
}