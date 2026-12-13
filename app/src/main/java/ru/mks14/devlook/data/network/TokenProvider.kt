package ru.mks14.devlook.data.network


fun interface TokenProvider {
    fun token(): String?
}
