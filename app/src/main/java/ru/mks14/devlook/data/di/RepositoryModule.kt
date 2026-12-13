package ru.mks14.devlook.data.di

import org.koin.dsl.module
import ru.mks14.devlook.data.repository.RepoRepositoryImpl
import ru.mks14.devlook.domain.repository.RepoRepository

val repositoryModule = module {

    single<RepoRepository> {
        RepoRepositoryImpl(get())
    }

}