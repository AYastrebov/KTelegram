package com.github.ayastrebov.telegram.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Describes the parameters of an ephemeral message to be sent. */
@Serializable
public data class EphemeralMessageParameters(
    /**
     * Identifier of the user who will receive the message.
     *
     * Required unless the message is an ephemeral reply to [callbackQueryId]. If omitted, the `chatId` of the request is ignored.
     */
    @SerialName("receiver_user_id")
    val receiverUserId: Long? = null,

    /** Identifier of the callback query which triggered the message, if any. */
    @SerialName("callback_query_id")
    val callbackQueryId: String? = null,

    /** Pass True if the ephemeral message must be shown in place of the original message. */
    @SerialName("replace_callback_query_message")
    val replaceCallbackQueryMessage: Boolean? = null,
)
