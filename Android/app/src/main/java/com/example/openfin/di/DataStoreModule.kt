package com.example.openfin.di

import com.example.openfin.core.datastore.SettingsStore
import com.example.openfin.core.datastore.TokenStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataStoreModule = module {
    single { TokenStore(androidContext()) }
    single { SettingsStore(androidContext()) }
}
