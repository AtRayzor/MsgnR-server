package dev.timray.messager.services.contacts

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.Data
import android.provider.ContactsContract.Directory
import android.telephony.PhoneNumberUtils
import android.util.Log
import androidx.core.database.getStringOrNull
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.state.AppPermission
import dev.timray.messager.services.state.PermissionsStateProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update

interface LocalContactListSource {
    val contactListFlow: Flow<List<PhoneContact>>
}

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<LocalContactListSource>())
internal class LocalContactListReaderImpl(
    private val context: Context,
    private val permissionsStateProvider: PermissionsStateProvider,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LocalContactListSource {
    private val projections =
        arrayOf(
            Data.CONTACT_ID,
            Data.HAS_PHONE_NUMBER,
            Data.DISPLAY_NAME_PRIMARY,
            Data.MIMETYPE,
            Data.DATA1,
        )

    private val selection = "${Data.MIMETYPE} IN (?, ?)"

    private val selectionArgs =
        arrayOf(
            Email.CONTENT_ITEM_TYPE,
            Phone.CONTENT_ITEM_TYPE,
        )
    private val cache = MutableStateFlow(emptyList<PhoneContact>())

    private val handler = Handler(Looper.getMainLooper())

    @OptIn(ExperimentalCoroutinesApi::class)
    override val contactListFlow: Flow<List<PhoneContact>>
        get() =
            permissionsStateProvider
                .appPermissionStateFlow
                .filter { state -> state.permissions.contains(AppPermission.CONTACTS) }
                .flatMapLatest {
                    createContactsListFlow()
                }.flowOn(ioDispatcher)

    private fun handleChange(
        uri: Uri = Data.CONTENT_URI,
        dispatchChanges: (List<PhoneContact>) -> Unit,
    ) {
        readContactsList(uri)
            ?.also { contacts ->
                val previousContacts = cache.value

                if (contacts == previousContacts) {
                    return@also
                }

                cache.update { contacts }
                dispatchChanges(contacts)
            }
    }

    private fun createContactsListFlow() =
        callbackFlow {
            val observer =
                object : ContentObserver(handler) {
                    override fun onChange(selfChange: Boolean) {
                        handleChange { updated ->
                            trySend(updated)
                        }
                    }

                    override fun onChange(
                        selfChange: Boolean,
                        uri: Uri?,
                        flags: Int,
                    ) {
                        handleChange { updated ->
                            trySend(updated)
                        }
                    }
                }

            context.contentResolver.registerContentObserver(
                Data.CONTENT_URI,
                true,
                observer,
            )

            awaitClose {
                context.contentResolver.unregisterContentObserver(observer)
            }
        }.onStart {
            val contactList = readContactsList()
            cache.update { contactList }
            emit(contactList)
        }.catch { throwable ->
            Log.e(
                "ContactsListReader",
                "An exception occurred with trying to read the user contacts list.",
                throwable,
            )
        }.flowOn(ioDispatcher)
            .distinctUntilChanged()

    private fun readContactsList(uri: Uri = Data.CONTENT_URI): List<PhoneContact> =
        try {
            context.contentResolver
                .query(uri, projections, selection, selectionArgs, null)
                ?.use { cursor ->
                    val mimeTypeIdx = cursor.getColumnIndexOrThrow(Data.MIMETYPE)
                    val contactIdIdx = cursor.getColumnIndexOrThrow(Data.CONTACT_ID)
                    val hasePhoneNumberIdx = cursor.getColumnIndexOrThrow(Data.HAS_PHONE_NUMBER)
                    val displayNamePrimaryIdx =
                        cursor.getColumnIndexOrThrow(
                            Data.DISPLAY_NAME_PRIMARY,
                        )
                    val data1Idx = cursor.getColumnIndexOrThrow(Data.DATA1)

                    sequence {
                        while (cursor.moveToNext()) {
                            val contactId = cursor.getString(contactIdIdx)
                            val displayName = cursor.getStringOrNull(displayNamePrimaryIdx)
                            val data1 = cursor.getString(data1Idx)

                            when (cursor.getString(mimeTypeIdx)) {
                                Email.CONTENT_ITEM_TYPE -> {
                                    yield(
                                        CollectedQueryResult.Email(
                                            contactId = contactId,
                                            displayName = displayName,
                                            email = data1,
                                        ),
                                    )
                                }

                                Phone.CONTENT_ITEM_TYPE -> {
                                    yield(
                                        CollectedQueryResult.Phone(
                                            contactId = contactId,
                                            displayName = displayName,
                                            number = formatPhoneNumber(data1),
                                        ),
                                    )
                                }
                            }
                        }
                    }.toList()
                }?.groupBy { item -> item.contactId }
                ?.values
                ?.map { items ->
                    val phone =
                        items
                            .filterIsInstance<CollectedQueryResult.Phone>()
                            .singleOrNull()
                    val email =
                        items
                            .filterIsInstance<CollectedQueryResult.Email>()
                            .singleOrNull()
                    PhoneContact(
                        name = phone?.displayName ?: email?.displayName,
                        number = phone?.number,
                        email = email?.email,
                    )
                } ?: emptyList()
        } catch (tr: Throwable) {
            Log.e(
                "LocalContactsList",
                "An exception occurred while querying the user's contacts.",
                tr,
            )
            emptyList()
        }
}

private sealed interface CollectedQueryResult {
    val contactId: String

    data class Phone(
        override val contactId: String,
        val displayName: String?,
        val number: String,
    ) : CollectedQueryResult

    data class Email(
        override val contactId: String,
        val displayName: String?,
        val email: String,
    ) : CollectedQueryResult
}

data class PhoneContact(
    val name: String?,
    val number: String?,
    val email: String?,
)

private fun PhoneContact.isNotEmpty(): Boolean = name != null || number != null || email != null

private fun formatPhoneNumber(number: String): String = PhoneNumberUtils.normalizeNumber(number)
