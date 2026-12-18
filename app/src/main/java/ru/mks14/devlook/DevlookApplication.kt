package ru.mks14.devlook

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.mks14.devlook.data.di.networkModule
import ru.mks14.devlook.data.di.repositoryModule
import ru.mks14.devlook.data.di.sessionModule
import ru.mks14.devlook.ui.screen.auth.LoginViewModel
import ru.mks14.devlook.ui.screen.home.HomeViewModel
import ru.mks14.devlook.ui.screen.issue.IssueViewModel
import ru.mks14.devlook.ui.screen.repo.content.ContentViewModel
import ru.mks14.devlook.ui.screen.repo.RepoViewModel

class DevlookApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()

            val app = module {
                single<CoroutineScope> {
                    CoroutineScope(SupervisorJob() + Dispatchers.IO)
                }
            }

            val viewModel = module {
                viewModel {
                    AuthStateViewModel(get())
                }
                viewModel {
                    LoginViewModel(get())
                }
                viewModel {
                    HomeViewModel(get())
                }
                viewModel { (ownerLogin: String, repositoryName: String) ->
                    RepoViewModel(
                        ownerLogin = ownerLogin,
                        repositoryName = repositoryName,
                        branchRepository = get(),
                        repoRepository = get(),
                        treeRepository = get(),
                        commitRepository = get(),
                        issueRepository = get()
                    )
                }
                viewModel { (ownerLogin: String, repositoryName: String, sha: String, isFile: Boolean) ->
                    ContentViewModel(
                        ownerLogin = ownerLogin,
                        repositoryName = repositoryName,
                        sha = sha,
                        isFile = isFile,
                        treeRepository = get()
                    )
                }
                viewModel { (ownerLogin: String, repositoryName: String, issueNumber: Int) ->
                    IssueViewModel(
                        ownerLogin = ownerLogin,
                        repoName = repositoryName,
                        issueNumber = issueNumber,
                        issueRepository = get()
                    )
                }
            }

            androidContext(this@DevlookApplication)
            modules(networkModule, app, sessionModule, viewModel, repositoryModule)
        }
    }
}
