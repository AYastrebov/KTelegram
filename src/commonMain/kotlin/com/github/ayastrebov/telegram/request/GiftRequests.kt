package com.github.ayastrebov.telegram.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Parameters for [getUniqueGift][com.github.ayastrebov.telegram.Bot.getUniqueGift].
 */
@Serializable
public data class GetUniqueGiftRequest(
    /** Unique name of the gift. */
    val name: String,
)

/**
 * Parameters for [deleteBusinessAccountGift][com.github.ayastrebov.telegram.Bot.deleteBusinessAccountGift].
 */
@Serializable
public data class DeleteBusinessAccountGiftRequest(
    /** Unique identifier of the business connection. */
    @SerialName("business_connection_id")
    val businessConnectionId: String,

    /** Unique identifier of the regular gift that should be deleted. */
    @SerialName("owned_gift_id")
    val ownedGiftId: String,
)
