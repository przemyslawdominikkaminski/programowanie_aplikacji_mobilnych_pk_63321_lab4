package pl.edu.taskflow

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pl.edu.taskflow.data.Task
import pl.edu.taskflow.data.TaskRepository

class FakeTaskRepository : TaskRepository {

    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())

    override fun observeAllTasks(): Flow<List<Task>> = tasksFlow.asStateFlow()

    override suspend fun getTaskById(taskId: String): Task? {
        return tasksFlow.value.find { it.id == taskId }
    }

    override suspend fun upsertTask(task: Task) {
        tasksFlow.update { currentList ->
            val index = currentList.indexOfFirst { it.id == task.id }
            if (index >= 0) {
                currentList.toMutableList().apply { set(index, task) }
            } else {
                currentList + task
            }
        }
    }

    override suspend fun deleteTaskById(taskId: String) {
        tasksFlow.update { currentList ->
            currentList.filterNot { it.id == taskId }
        }
    }
}