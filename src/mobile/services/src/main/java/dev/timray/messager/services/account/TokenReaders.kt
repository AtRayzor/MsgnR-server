package dev.timray.messager.services.account

import com.auth0.jwt.interfaces.DecodedJWT

internal val DecodedJWT.resourceId
    get() = claims["ref_id"]?.asString()
