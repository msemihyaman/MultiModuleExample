package com.msy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.msy.data.local.dao.ExampleDao
import com.msy.data.local.entitiy.ExampleEntity

@Database(
    entities = [ExampleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase: RoomDatabase() {

    abstract fun exampleDao(): ExampleDao

}