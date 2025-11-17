package com.example.locallanguagelearner.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserLessonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserLesson(entity: UserLessonEntity): Long

    @Update
    suspend fun updateUserLesson(entity: UserLessonEntity)

    @Query("SELECT * FROM user_lessons ORDER BY createdAt ASC")
    suspend fun getAllUserLessons(): List<UserLessonEntity>

    @Query("SELECT * FROM user_lessons WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getByLessonId(lessonId: String): UserLessonEntity?

    @Query("DELETE FROM user_lessons WHERE uid = :uid")
    suspend fun deleteById(uid: Long)
}
