package com.deadlinehub.app.data.db.converter

import androidx.room.TypeConverter

class StringListConverter {
    @TypeConverter
    fun fromString(value: String?): List<String> = if (value.isNullOrEmpty()) {
        emptyList()
    } else {
        value.split(DELIMITER).filter { it.isNotEmpty() }
    }

    @TypeConverter
    fun toString(list: List<String>?): String = list?.joinToString(DELIMITER) ?: ""

    companion object {
        private const val DELIMITER = "\u001F"
    }
}
