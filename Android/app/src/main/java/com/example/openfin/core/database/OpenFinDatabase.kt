package com.example.openfin.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.openfin.core.database.dao.AccountDao
import com.example.openfin.core.database.dao.BudgetDao
import com.example.openfin.core.database.dao.CategoryDao
import com.example.openfin.core.database.dao.GoalDao
import com.example.openfin.core.database.dao.OutboxDao
import com.example.openfin.core.database.dao.SyncMetaDao
import com.example.openfin.core.database.dao.TransactionDao
import com.example.openfin.core.database.dao.UserDao
import com.example.openfin.core.database.entity.AccountEntity
import com.example.openfin.core.database.entity.BudgetEntity
import com.example.openfin.core.database.entity.CategoryEntity
import com.example.openfin.core.database.entity.GoalEntity
import com.example.openfin.core.database.entity.OutboxEntity
import com.example.openfin.core.database.entity.SyncMetaEntity
import com.example.openfin.core.database.entity.TransactionEntity
import com.example.openfin.core.database.entity.UserEntity

/**
 * Single source of truth for the app. Feature entities/DAOs are added per phase
 * (Budget/Goal in Phase 5, …), bumping [version] each time.
 */
@Database(
    entities = [
        SyncMetaEntity::class,
        UserEntity::class,
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        GoalEntity::class,
        OutboxEntity::class,
    ],
    version = 7,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class OpenFinDatabase : RoomDatabase() {
    abstract fun syncMetaDao(): SyncMetaDao
    abstract fun userDao(): UserDao
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun goalDao(): GoalDao
    abstract fun outboxDao(): OutboxDao
}
