package dev.timray.messager.services

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.flow.StateFlow

data class ImageUploadItem(
    val uri: Uri? = null,
    val bitmap: ImageBitmap? = null,
    val fileName: String? = null,
)

data class ImageUploadState(
    val items: List<ImageUploadItem> = emptyList(),
)

interface ImageUploader {
    val imageState: StateFlow<ImageUploadState>

    fun handlePermissionGranted(context: Context)

    fun handleImageSaved(context: Context)

    fun handlePickImage(
        uri: Uri?,
        context: Context,
    )

    fun submitImages(
        id: String? = null,
        resourceId: String? = null,
    )
}

/*class DefaultImageUploader @Inject constructor(
    private val imageRepository: ImageRepository,
    private val uploadType: ImageUploadType,
    @ApplicationId private val applicationId: String,
) : ImageUploader {
    private val scope = CoroutineScope(Dispatchers.Default)

    private val state = MutableStateFlow(ImageUploadState())
    override val imageState: StateFlow<ImageUploadState>
        get() = state

    override fun handlePermissionGranted(context: Context) {
        val tempFile = createImageTempFile(context)
        val uri = createImageUrl(tempFile, context, applicationId = applicationId)
        val item = ImageUploadItem(fileName = tempFile.name, uri = uri)

        state.update {
            it.copy(items = it.items + item)
        }
    }

    override fun handleImageSaved(context: Context) {
        state.update { currentState ->
            val lastItem = currentState.items.lastOrNull() ?: return@update currentState
            lastItem.uri ?: return@update currentState
            val bitmap = with(context) { uriToBitmap(lastItem.uri) }
            val updatedItem = lastItem.copy(bitmap = bitmap?.asImageBitmap())
            currentState.copy(items = currentState.items.dropLast(1) + updatedItem)
        }
    }

    override fun handlePickImage(
        uri: Uri?,
        context: Context,
    ) {
        uri ?: return

        state.update {
            val item =
                ImageUploadItem(uri = uri, bitmap = with(context) { uriToBitmap(uri)?.asImageBitmap() })
            it.copy(items = it.items + item)
        }
    }

    override fun submitImages(
        id: String?,
        resourceId: String?,
    ) {
        scope.launch {
            val dtos =
                state.value.let { currentState ->
                    currentState.items.map {
                        UploadImageRequestDto(
                            fileName = it.fileName ?: return@launch,
                            data = if (it.bitmap != null) bitmapToBase64(it.bitmap.asAndroidBitmap()) else return@launch,
                        )
                    }
                }

            when (
                val response =
                    imageRepository.uploadImage(
                        type = uploadType,
                        resourceId = resourceId ?: "",
                        imageUploadRequestDTOs = dtos,
                    )
            ) {
                is RepositoryResponse.Error<*, RepositoryError> -> {}

                is RepositoryResponse.Success<ImageUploadEndpointResponseModel, *> -> {
                }
            }
        }
    }
}

@HiltViewModel(assistedFactory = AvatarUploadViewModel.Factory::class)
class AvatarUploadViewModel
    @AssistedInject
    constructor(
        @Assisted("key") key: SettingsNavDestinationKey.UploadAvatar,
        private val imageRepository: ImageRepository,
    ) : ViewModel(),
        ImageUploader by DefaultImageUploader(
            imageRepository,
            ImageUploadType.UserAvatar,
        ) {
        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("key") key: SettingsNavDestinationKey.UploadAvatar = SettingsNavDestinationKey.UploadAvatar,
            ): AvatarUploadViewModel
        }
    }*/
