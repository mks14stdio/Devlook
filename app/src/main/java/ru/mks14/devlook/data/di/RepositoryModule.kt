package ru.mks14.devlook.data.di

import org.koin.dsl.module
import ru.mks14.devlook.data.repository.BranchRepositoryImpl
import ru.mks14.devlook.data.repository.CommitRepositoryImpl
import ru.mks14.devlook.data.repository.IssueRepositoryImpl
import ru.mks14.devlook.data.repository.RepoRepositoryImpl
import ru.mks14.devlook.data.repository.TreeRepositoryImpl
import ru.mks14.devlook.domain.repository.BranchRepository
import ru.mks14.devlook.domain.repository.CommitRepository
import ru.mks14.devlook.domain.repository.IssueRepository
import ru.mks14.devlook.domain.repository.RepoRepository
import ru.mks14.devlook.domain.repository.TreeRepository

val repositoryModule = module {

    single<RepoRepository> {
        RepoRepositoryImpl(get(), get())
    }

    single<CommitRepository> {
        CommitRepositoryImpl(get(), get())
    }

    single<TreeRepository> {
        TreeRepositoryImpl(get(), get())
    }

    single<BranchRepository> {
        BranchRepositoryImpl(get(), get())
    }

    single<IssueRepository> {
        IssueRepositoryImpl(get(), get())
    }

}
