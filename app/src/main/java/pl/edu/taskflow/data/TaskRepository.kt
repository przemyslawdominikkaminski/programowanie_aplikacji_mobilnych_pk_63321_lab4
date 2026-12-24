package pl.edu.taskflow.data

import kotlinx.coroutines.flow.Flow

data class Task(
    val id: String,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false
)

interface TaskRepository {
    fun observeAllTasks(): Flow<List<Task>>
    suspend fun getTaskById(taskId: String): Task?
    suspend fun upsertTask(task: Task)
    suspend fun deleteTaskById(taskId: String)
}