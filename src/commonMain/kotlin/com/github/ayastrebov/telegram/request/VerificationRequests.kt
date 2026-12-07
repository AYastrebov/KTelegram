package com.github.ayastrebov.telegram.request

import com.github.ayastrebov.telegram.model.MessageEntity
import com.github.ayastrebov.telegram.model.ParseMode
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Parameters for [verifyUser][com.github.ayastrebov.telegram.Bot.verifyUser].
 */
@Serializable
public data class VerifyUserRequest(
    /** Unique identifier of the target user. */
    @SerialName("user_id")
    val userId: Long,

    /** Custom description for the verification; 0-70 characters. Must be empty if the organization isn't allowed to provide a custom verification description. */
    @SerialName("custom_description")
    val customDescription: String? = null,

    /** Mode for parsing entities in the custom description. See formatting options for more details. Only “text_link” entities are supported. */
    @SerialName("custom_description_parse_mode")
    val customDescriptionParseMode: ParseMode? = null,

    /** A JSON-serialized list of special entities that appear in the custom description, which can be specified instead of custom_description_parse_mode. Only “text_link” entities are supported. */
    @SerialName("custom_description_entities")
    val customDescriptionEntities: List<MessageEntity>? = null,
)

/**
 * Parameters for [verifyChat][com.github.ayastrebov.telegram.Bot.verifyChat].
 */
@Serializable
public data class VerifyChatRequest(
    /** Unique identifier for the target chat or username of the target bot, supergroup, or channel in the format @username. Channel direct messages chats can't be verified. */
    @SerialName("chat_id")
    val chatId: String,

    /** Custom description for the verification; 0-70 characters. Must be empty if the organization isn't allowed to provide a custom verification description. */
    @SerialName("custom_description")
    val customDescription: String? = null,

    /** Mode for parsing entities in the custom description. See formatting options for more details. Only “text_link” entities are supported. */
    @SerialName("custom_description_parse_mode")
    val customDescriptionParseMode: ParseMode? = null,

    /** A JSON-serialized list of special entities that appear in the custom description, which can be specified instead of custom_description_parse_mode. Only “text_link” entities are supported. */
    @SerialName("custom_description_entities")
    val customDescriptionEntities: List<MessageEntity>? = null,
)
