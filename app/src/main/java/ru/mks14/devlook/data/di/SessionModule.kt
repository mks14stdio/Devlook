package ru.mks14.devlook.data.di

import com.google.crypto.tink.Aead
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.binds
import org.koin.dsl.module
import ru.mks14.devlook.data.network.TokenProvider
import ru.mks14.devlook.data.repository.SessionRepositoryImpl
import ru.mks14.devlook.data.session.DataStoreTokenStore
import ru.mks14.devlook.data.session.TinkAeadFactory
import ru.mks14.devlook.data.session.TokenStore
import ru.mks14.devlook.domain.repository.SessionRepository

val sessionModule = module {

    single<Aead> { TinkAeadFactory.create(androidContext()) }
    single<TokenStore> { DataStoreTokenStore(androidContext(), get()) }

    single { SessionRepositoryImpl(get(), get(), get(), get()) }.binds(
        arrayOf(
            SessionRepository::class,
            TokenProvider::class
        )
    )
}