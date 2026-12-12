package ru.mks14.devlook.domain.model


sealed interface Session {
    data object Unknown : Session
    data object Unauthenticated : Session
    data class Authenticated(val login: String? = null) : Session
}
