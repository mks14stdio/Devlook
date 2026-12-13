package ru.mks14.devlook.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.FileStorage
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.InputStream
import java.io.OutputStream

private const val TOKEN_FILE_NAME = "session_token.pb"
private val ASSOCIATED_DATA = "devlook.session.token".toByteArray()

class DataStoreTokenStore(
    context: Context,
    aead: Aead
) : TokenStore {

    private val dataStore: DataStore<String> = DataStoreFactory.create(
        storage = FileStorage(
            serializer = AeadSerializer(
                aead = aead,
                wrappedSerializer = TokenSerializer,
                associatedData = ASSOCIATED_DATA
            ),
            produceFile = { File(context.applicationContext.filesDir, "datastore/$TOKEN_FILE_NAME") }
        ),

        corruptionHandler = ReplaceFileCorruptionHandler { "" }
    )

    override fun observeToken(): Flow<String?> = dataStore.data
        .map { token -> token.ifBlank { null } }

    override suspend fun saveToken(token: String) {
        dataStore.updateData { token }
    }

    override suspend fun clearToken() {
        dataStore.updateData { "" }
    }
}

private object TokenSerializer : Serializer<String> {
    override val defaultValue: String = ""

    override suspend fun readFrom(input: InputStream): String =
        input.readBytes().decodeToString()

    override suspend fun writeTo(t: String, output: OutputStream) {
        output.write(t.encodeToByteArray())
    }
}
