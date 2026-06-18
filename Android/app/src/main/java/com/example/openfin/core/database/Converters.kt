package com.example.openfin.core.database

import androidx.room.TypeConverter
import kotlinx.datetime.Instant

/** Room type converters shared across entities. */
class Converters {
    @TypeConverter
    fun instantToEpochMillis(value: Instant?): Long? = value?.toEpochMilliseconds()

    @TypeConverter
    fun epochMillisToInstant(value: Long?): Instant? = value?.let { Instant.fromEpochMilliseconds(it) }
}
