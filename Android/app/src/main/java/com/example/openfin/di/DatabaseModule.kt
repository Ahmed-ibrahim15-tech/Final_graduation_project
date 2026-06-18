package com.example.openfin.di

import androidx.room.Room
import com.example.openfin.core.database.OpenFinDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {

    single {
        Room.databaseBuilder(
            androidContext(),
            OpenFinDatabase::class.java,
            "openfin.db",
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single { get<OpenFinDatabase>().syncMetaDao() }
    single { get<OpenFinDatabase>().userDao() }
    single { get<OpenFinDatabase>().accountDao() }
    single { get<OpenFinDatabase>().categoryDao() }
    single { get<OpenFinDatabase>().transactionDao() }
    single { get<OpenFinDatabase>().budgetDao() }
    single { get<OpenFinDatabase>().goalDao() }
    single { get<OpenFinDatabase>().outboxDao() }
}
