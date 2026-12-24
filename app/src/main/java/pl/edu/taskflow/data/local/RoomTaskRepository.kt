package pl.edu.taskflow.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.edu.taskflow.data.Task
import pl.edu.taskflow.data.TaskRepository

class RoomTaskRepository(
    private val taskDao: TaskDao
) : TaskRepository {

    override fun observeAllTasks(): Flow<List<Task>> {
        return taskDao.observeAllTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTaskById(taskId: String): Task? {
        return taskDao.getTaskById(taskId)?.toDomain()
    }

    override suspend fun upsertTask(task: Task) {
        taskDao.upsertTask(task.toEntity())
    }

    override suspend fun deleteTaskById(taskId: String) {
        taskDao.deleteTaskById(taskId)
    }

    private fun TaskEntity.toDomain(): Task = Task(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted
    )

    private fun Task.toEntity(): TaskEntity = TaskEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted
    )
}