package com.msy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.msy.data.local.entitiy.ExampleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExampleDao {

    @Query("SELECT * FROM example_entity")
    fun getExampleData(): Flow<List<ExampleEntity>>

    @Query("SELECT * FROM example_entity")
    suspend fun getExampleDataSnapshot(): List<ExampleEntity>?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertData(data: List<ExampleEntity>)

}