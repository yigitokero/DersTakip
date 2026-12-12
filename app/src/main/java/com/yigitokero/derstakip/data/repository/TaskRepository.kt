package com.yigitokero.derstakip.data.repository

import com.yigitokero.derstakip.data.local.dao.TaskDao
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    val tasks: Flow<List<TaskEntity>> = taskDao.observeAll()

    suspend fun getTask(id: Long): TaskEntity? = taskDao.getById(id)

    suspend fun getAllOnce(): List<TaskEntity> = taskDao.getAllOnce()

    suspend fun getPendingOnce(): List<TaskEntity> = taskDao.getPendingOnce()

    suspend fun getSubjects(): List<String> = taskDao.getSubjects()

    suspend fun save(task: TaskEntity): Long = taskDao.save(task)

    suspend fun setCompleted(task: TaskEntity, completed: Boolean) {
        taskDao.setCompleted(
            id = task.id,
            completed = completed,
            completedAt = if (completed) System.currentTimeMillis() else null,
        )
    }

    suspend fun delete(id: Long) = taskDao.deleteById(id)

    suspend fun replaceAll(tasks: List<TaskEntity>) {
        taskDao.deleteAll()
        taskDao.insertAll(tasks)
    }
}
