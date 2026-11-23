package com.dgmltn.clipit.data.db

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

@Database(entities = [ClipEntity::class, DraftEntity::class], version = 1)
@ConstructedBy(ClipItDbConstructor::class)
abstract class ClipItDb : RoomDatabase() {
    abstract fun clipDao(): ClipDao

    abstract fun draftDao(): DraftDao
}

// Room's KSP processor generates the actual implementations per platform.
@Suppress("KotlinNoActualForExpect", "NO_ACTUAL_FOR_EXPECT")
expect object ClipItDbConstructor : RoomDatabaseConstructor<ClipItDb> {
    override fun initialize(): ClipItDb
}
