package ru.mks14.devlook.data.session

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.AeadConfig2026
import com.google.crypto.tink.integration.android.AndroidKeysetManager


object TinkAeadFactory {

    fun create(context: Context): Aead {
        AeadConfig.register()

        return AndroidKeysetManager.Builder()
            .withSharedPref(context.applicationContext, KEYSET_NAME, KEYSET_PREF_FILE)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(AeadConfig2026.get(), Aead::class.java)
    }

    private const val KEYSET_NAME = "devlook_token_keyset"
    private const val KEYSET_PREF_FILE = "devlook_token_keyset_prefs"
    private const val MASTER_KEY_URI = "android-keystore://devlook_token_master_key"
}
