package pl.edu.taskflow

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import pl.edu.taskflow.data.local.TaskDao
import pl.edu.taskflow.data.local.TaskEntity
import pl.edu.taskflow.data.local.TaskFlowDatabase
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var database: TaskFlowDatabase
    private lateinit var taskDao: TaskDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TaskFlowDatabase::class.java)
            .allowMainThreadQueries() // Dozwolone wyłącznie w testach!
            .build()
        taskDao = database.taskDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun upsertAndGetTaskById_returnsSavedTask() = runBlocking {
        val entity = TaskEntity(id = "1", title = "Test Room", isCompleted = false)
        taskDao.upsertTask(entity)

        val loaded = taskDao.getTaskById("1")
        assertEquals("Test Room", loaded?.title)
        assertEquals(false, loaded?.isCompleted)
    }

    @Test
    fun upsertExistingTask_updatesFields() = runBlocking {
        val initial = TaskEntity(id = "1", title = "Stary tytuł", isCompleted = false)
        taskDao.upsertTask(initial)

        val updated = initial.copy(title = "Nowy tytuł", isCompleted = true)
        taskDao.upsertTask(updated)

        val allTasks = taskDao.observeAllTasks().first()
        assertEquals(1, allTasks.size)
        assertEquals("Nowy tytuł", allTasks[0].title)
        assertEquals(true, allTasks[0].isCompleted)
    }

    @Test
    fun deleteTaskById_removesTask() = runBlocking {
        val entity = TaskEntity(id = "42", title = "Usuń mnie")
        taskDao.upsertTask(entity)

        // Warunek wstępny: zadanie musi faktycznie istnieć przed usunięciem
        assertNotNull(taskDao.getTaskById("42"))

        taskDao.deleteTaskById("42")

        assertNull(taskDao.getTaskById("42"))
    }
}