package com.example.openfin.di

import org.koin.core.module.Module

/**
 * The full Koin graph. Feature modules (repositoryModule, viewModelModule, syncModule)
 * are appended here as each phase lands.
 */
val appModules: List<Module> = listOf(
    networkModule,
    databaseModule,
    dataStoreModule,
    repositoryModule,
    viewModelModule,
    smsModule,
)
