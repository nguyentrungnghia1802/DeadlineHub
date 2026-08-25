package com.deadlinehub.app.data.db

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Creates Room builders without fixing a placeholder production schema.
 * T012 supplies the first real entities, DAOs, and database version together.
 */
class DatabaseFactory(private val applicationContext: Context) {
    fun <Database : RoomDatabase> create(
        databaseClass: Class<Database>,
        name: String
    ): RoomDatabase.Builder<Database> =
        Room.databaseBuilder(applicationContext, databaseClass, name)
}
