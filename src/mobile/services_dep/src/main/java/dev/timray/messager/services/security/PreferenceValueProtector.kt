package dev.timray.messager.data.security

import android.content.Context
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceValueProtector
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val keySetManager = buildKeySetManager()
        private val wrappedSerializer = ByteSerializer()

        private val serializer =
            AeadSerializer(
                aead =
                    keySetManager.keysetHandle.getPrimitive(
                        RegistryConfiguration.get(),
                        Aead::class.java,
                    ),
                associatedData = "settings.json".encodeToByteArray(),
                wrappedSerializer = wrappedSerializer,
            )

        suspend fun encrypt(bytes: ByteArray): ByteArray {
            val stream = ByteArrayOutputStream()
            serializer.writeTo(bytes, stream)

            return stream.toByteArray()
        }

        suspend fun encrypt(input: String) = encrypt(input.toByteArray())

        suspend fun decrypt(bytes: ByteArray): ByteArray {
            val stream = ByteArrayInputStream(bytes)

            return serializer.readFrom(stream)
        }

        suspend fun decrypt(input: String) = decrypt(input.toByteArray())

        suspend fun decryptAsString(bytes: ByteArray) = decrypt(bytes).decodeToString()

        suspend fun decryptAsString(input: String) = decrypt(input).decodeToString()

        private fun buildKeySetManager(): AndroidKeysetManager {
            AeadConfig.register()

            return AndroidKeysetManager
                .Builder()
                .withSharedPref(context, KEYSET_NAME, PREFERENCE_FILE)
                .withKeyTemplate(KeyTemplate.createFrom(PredefinedAeadParameters.AES128_GCM))
                .withMasterKeyUri(MASTER_KEY_URI)
                .build()
        }

        private companion object {
            private const val KEYSET_NAME = "master_keyset"
            private const val PREFERENCE_FILE = "master_key_preference"
            private const val MASTER_KEY_URI = "android-keystore://master_key"
        }
    }
