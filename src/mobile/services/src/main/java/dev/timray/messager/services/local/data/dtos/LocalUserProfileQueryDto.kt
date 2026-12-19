package dev.timray.messager.data.local.dtos

import dev.timray.messager.core.PhotoInfo
import kotlinx.datetime.LocalDate

data class LocalUserProfileQueryDto(
    val profileId: String,
    val email: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String?,
    val birthdate: LocalDate,
    val userAvatar: PhotoInfo?,
)

/*
public record UserProfile(
    UserProfileId Id,
    AccountUserId UserId,
    Email Email,
    Name Name,
    DisplayName DisplayName,
    Birthdate Birthdate,
    PhoneNumber? PhoneNumber,
    UserAvatar? AvatarPhoto = null
) : IEntity<UserProfileId>;

 */
