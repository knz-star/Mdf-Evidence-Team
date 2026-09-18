package com.example.data.dao

import androidx.room.*
import com.example.data.entity.Link
import com.example.data.entity.Screenshot
import com.example.data.entity.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Tasks
    @Query("SELECT * FROM tasks ORDER BY dateCreated DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): Task?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    // Links
    @Query("SELECT * FROM links WHERE taskId = :taskId ORDER BY mdfId ASC")
    fun getLinksForTask(taskId: Long): Flow<List<Link>>

    @Query("SELECT * FROM links WHERE taskId = :taskId AND (status = 'WORKING' OR status = 'NOT_WORKING')")
    suspend fun getCompletedLinksForTask(taskId: Long): List<Link>

    @Query("SELECT * FROM links WHERE id = :id")
    suspend fun getLinkById(id: Long): Link?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLink(link: Link): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinks(links: List<Link>): List<Long>

    @Update
    suspend fun updateLink(link: Link)

    @Query("DELETE FROM links WHERE taskId = :taskId AND (status = 'WORKING' OR status = 'NOT_WORKING')")
    suspend fun deleteCompletedLinks(taskId: Long)

    @Query("DELETE FROM links WHERE id IN (:ids)")
    suspend fun deleteLinksByIds(ids: List<Long>)

    @Query("SELECT COUNT(*) FROM links WHERE taskId = :taskId")
    fun getLinkCountForTask(taskId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM links WHERE taskId = :taskId AND (status = 'WORKING' OR status = 'NOT_WORKING')")
    fun getCompletedLinkCountForTask(taskId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM links WHERE status = 'WORKING'")
    fun getWorkingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM links WHERE status = 'NOT_WORKING'")
    fun getNotWorkingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM links WHERE status = 'PENDING' OR status = 'OPENED'")
    fun getPendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM screenshots")
    fun getTotalScreenshotsCount(): Flow<Int>

    // Screenshots
    @Query("SELECT * FROM screenshots WHERE linkId = :linkId")
    fun getScreenshotsForLink(linkId: Long): Flow<List<Screenshot>>

    @Query("SELECT * FROM screenshots WHERE linkId = :linkId")
    suspend fun getScreenshotsForLinkSync(linkId: Long): List<Screenshot>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScreenshot(screenshot: Screenshot)

    @Query("DELETE FROM screenshots WHERE id = :screenshotId")
    suspend fun deleteScreenshotById(screenshotId: Long)

    @Query("SELECT MAX(id) FROM tasks")
    suspend fun getLastTaskId(): Long?

    @Query("SELECT COUNT(*) FROM links")
    suspend fun getTotalLinkCount(): Int

    @Query("SELECT * FROM links ORDER BY mdfId DESC")
    fun getAllLinks(): Flow<List<Link>>

    @Query("SELECT * FROM screenshots ORDER BY id DESC")
    fun getAllScreenshots(): Flow<List<Screenshot>>
}
