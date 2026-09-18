package com.example.data

import com.example.data.dao.AppDao
import com.example.data.entity.Link
import com.example.data.entity.Screenshot
import com.example.data.entity.Task
import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    val allTasks: Flow<List<Task>> = appDao.getAllTasks()

    suspend fun getTaskById(id: Long): Task? = appDao.getTaskById(id)
    suspend fun insertTask(task: Task): Long = appDao.insertTask(task)
    suspend fun updateTask(task: Task) = appDao.updateTask(task)
    suspend fun deleteTask(task: Task) = appDao.deleteTask(task)

    fun getLinksForTask(taskId: Long): Flow<List<Link>> = appDao.getLinksForTask(taskId)
    suspend fun getCompletedLinksForTask(taskId: Long): List<Link> = appDao.getCompletedLinksForTask(taskId)
    suspend fun getLinkById(id: Long): Link? = appDao.getLinkById(id)
    suspend fun insertLink(link: Link): Long = appDao.insertLink(link)
    suspend fun insertLinks(links: List<Link>): List<Long> = appDao.insertLinks(links)
    suspend fun updateLink(link: Link) = appDao.updateLink(link)
    suspend fun deleteCompletedLinks(taskId: Long) = appDao.deleteCompletedLinks(taskId)
    suspend fun deleteLinksByIds(ids: List<Long>) = appDao.deleteLinksByIds(ids)

    fun getLinkCountForTask(taskId: Long): Flow<Int> = appDao.getLinkCountForTask(taskId)
    fun getCompletedLinkCountForTask(taskId: Long): Flow<Int> = appDao.getCompletedLinkCountForTask(taskId)
    fun getWorkingCount(): Flow<Int> = appDao.getWorkingCount()
    fun getNotWorkingCount(): Flow<Int> = appDao.getNotWorkingCount()
    fun getPendingCount(): Flow<Int> = appDao.getPendingCount()
    fun getTotalScreenshotsCount(): Flow<Int> = appDao.getTotalScreenshotsCount()

    fun getScreenshotsForLink(linkId: Long): Flow<List<Screenshot>> = appDao.getScreenshotsForLink(linkId)
    suspend fun getScreenshotsForLinkSync(linkId: Long): List<Screenshot> = appDao.getScreenshotsForLinkSync(linkId)
    suspend fun insertScreenshot(screenshot: Screenshot) = appDao.insertScreenshot(screenshot)
    suspend fun deleteScreenshotById(screenshotId: Long) = appDao.deleteScreenshotById(screenshotId)

    suspend fun getLastTaskId(): Long? = appDao.getLastTaskId()
    suspend fun getTotalLinkCount(): Int = appDao.getTotalLinkCount()

    fun getAllLinks(): Flow<List<Link>> = appDao.getAllLinks()
    fun getAllScreenshots(): Flow<List<Screenshot>> = appDao.getAllScreenshots()
}
