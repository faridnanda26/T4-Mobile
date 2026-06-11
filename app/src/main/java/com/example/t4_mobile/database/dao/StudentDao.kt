package com.example.t4_mobile.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.t4_mobile.database.entity.StudentEntity

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<StudentEntity>)

    @Query("SELECT * FROM student ORDER BY name ASC")
    suspend fun getAllStudents(): List<StudentEntity>

    @Query("SELECT * FROM student WHERE id = :id")
    suspend fun getStudentById(id: Int): StudentEntity?

    @Query(
        "SELECT * FROM student WHERE name LIKE :keyword OR nim LIKE :keyword ORDER BY name ASC"
    )
    suspend fun searchStudents(keyword: String): List<StudentEntity>

    @Update
    suspend fun update(student: StudentEntity): Int

    @Query("DELETE FROM student WHERE id = :id")
    suspend fun deleteById(id: Int): Int

    @Query("SELECT COUNT(*) FROM student")
    suspend fun getStudentCount(): Int
}