package pl.edu.taskflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    // Przy synchronizacji offline-first updatedAt pozwala ustalić, która wersja zadania (lokalna czy z serwera) jest nowsza
    val updatedAt: Long = System.currentTimeMillis()
)