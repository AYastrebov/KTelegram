package com.github.ayastrebov.telegram.request

import com.github.ayastrebov.telegram.model.KeyboardMarkup
import com.github.ayastrebov.telegram.model.MessageEntity
import com.github.ayastrebov.telegram.model.ParseMode
import com.github.ayastrebov.telegram.model.ReplyParameters
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Parameters for [sendWidget][com.github.ayastrebov.telegram.Bot.sendWidget].
 */
@Serializable
public data class SendWidgetRequest(
    /** Unique identifier for the target chat or username of the target supergroup in the format @username. */
    @SerialName("chat_id")
    val chatId: String,

    /** HTML code of the widget, 1-32768 bytes. The code must not exceed 4096 bytes when compressed by zlib with the maximum compression level. */
    val html: String,

    /** Unique identifier for the target message thread (topic) of a forum; for forum supergroups and private chats of bots with forum topic mode enabled only. */
    @SerialName("message_thread_id")
    val messageThreadId: Int? = null,

    /** Width of the widget in logical pixels; omit if the widget must occupy the whole width of the message bubble. The width is clamped by the app to the range from 200 to the maximum width of the message bubble. */
    val width: Int? = null,

    /** Height of the widget in logical pixels; omit if the height of the widget isn't fixed. The height is clamped by the app to the range 50-600. */
    val height: Int? = null,

    /** Public data of the widget, 0-1024 bytes, which will be available wherever the widget is shown. If the widget is shared, then all messages with it will have the same public data. */
    @SerialName("public_data")
    val publicData: String? = null,

    /** Data of the widget, which is specific to the message, 0-1024 bytes. */
    @SerialName("chat_data")
    val chatData: String? = null,

    /** Widget caption, 0-1024 characters after entities parsing. */
    val caption: String? = null,

    /** Mode for parsing entities in the widget caption. See formatting options for more details. */
    @SerialName("parse_mode")
    val parseMode: ParseMode? = null,

    /** A JSON-serialized list of special entities that appear in the caption, which can be specified instead of parse_mode. */
    @SerialName("caption_entities")
    val captionEntities: List<MessageEntity>? = null,

    /** Pass True if the caption must be shown above the widget. */
    @SerialName("show_caption_above_media")
    val showCaptionAboveMedia: Boolean? = null,

    /** Pass True to allow the widget to send queries to the bot. */
    @SerialName("allow_queries")
    val allowQueries: Boolean? = null,

    /** Pass True to create a shared widget, which can be sent again using the method sendSharedWidget. */
    @SerialName("is_shared")
    val isShared: Boolean? = null,

    /** Sends the message silently. Users will receive a notification with no sound. */
    @SerialName("disable_notification")
    val disableNotification: Boolean? = null,

    /** Protects the contents of the sent message from forwarding and saving. */
    @SerialName("protect_content")
    val protectContent: Boolean? = null,

    /** Pass True to allow up to 1000 messages per second, ignoring broadcasting limits for a fee of 0.1 Telegram Stars per message. The relevant Stars will be withdrawn from the bot's balance. */
    @SerialName("allow_paid_broadcast")
    val allowPaidBroadcast: Boolean? = null,

    /** Unique identifier of the message effect to be added to the message; for private chats only. */
    @SerialName("message_effect_id")
    val messageEffectId: String? = null,

    /** Description of the message to reply to. */
    @SerialName("reply_parameters")
    val replyParameters: ReplyParameters? = null,

    /** Additional interface options. A JSON-serialized object for an inline keyboard, custom reply keyboard, instructions to remove a reply keyboard or to force a reply from the user. */
    @SerialName("reply_markup")
    val replyMarkup: KeyboardMarkup? = null,
)

/**
 * Parameters for [sendSharedWidget][com.github.ayastrebov.telegram.Bot.sendSharedWidget].
 */
@Serializable
public data class SendSharedWidgetRequest(
    /** Unique identifier for the target chat or username of the target supergroup in the format @username. */
    @SerialName("chat_id")
    val chatId: String,

    /** Unique identifier of the shared widget. */
    @SerialName("widget_id")
    val widgetId: String,

    /** Unique identifier for the target message thread (topic) of a forum; for forum supergroups and private chats of bots with forum topic mode enabled only. */
    @SerialName("message_thread_id")
    val messageThreadId: Int? = null,

    /** Data of the widget, which is specific to the message, 0-1024 bytes. */
    @SerialName("chat_data")
    val chatData: String? = null,

    /** Widget caption, 0-1024 characters after entities parsing. */
    val caption: String? = null,

    /** Mode for parsing entities in the widget caption. See formatting options for more details. */
    @SerialName("parse_mode")
    val parseMode: ParseMode? = null,

    /** A JSON-serialized list of special entities that appear in the caption, which can be specified instead of parse_mode. */
    @SerialName("caption_entities")
    val captionEntities: List<MessageEntity>? = null,

    /** Pass True if the caption must be shown above the widget. */
    @SerialName("show_caption_above_media")
    val showCaptionAboveMedia: Boolean? = null,

    /** Sends the message silently. Users will receive a notification with no sound. */
    @SerialName("disable_notification")
    val disableNotification: Boolean? = null,

    /** Protects the contents of the sent message from forwarding and saving. */
    @SerialName("protect_content")
    val protectContent: Boolean? = null,

    /** Pass True to allow up to 1000 messages per second, ignoring broadcasting limits for a fee of 0.1 Telegram Stars per message. The relevant Stars will be withdrawn from the bot's balance. */
    @SerialName("allow_paid_broadcast")
    val allowPaidBroadcast: Boolean? = null,

    /** Unique identifier of the message effect to be added to the message; for private chats only. */
    @SerialName("message_effect_id")
    val messageEffectId: String? = null,

    /** Description of the message to reply to. */
    @SerialName("reply_parameters")
    val replyParameters: ReplyParameters? = null,

    /** Additional interface options. A JSON-serialized object for an inline keyboard, custom reply keyboard, instructions to remove a reply keyboard or to force a reply from the user. */
    @SerialName("reply_markup")
    val replyMarkup: KeyboardMarkup? = null,
)

/**
 * Parameters for [answerWidgetQuery][com.github.ayastrebov.telegram.Bot.answerWidgetQuery].
 */
@Serializable
public data class AnswerWidgetQueryRequest(
    /** Unique identifier for the query to be answered. */
    @SerialName("widget_query_id")
    val widgetQueryId: String,

    /** Data to be returned to the widget, 0-1024 bytes. */
    val data: String? = null,
)

/**
 * Parameters for [editMessageWidgetData][com.github.ayastrebov.telegram.Bot.editMessageWidgetData].
 */
@Serializable
public data class EditMessageWidgetDataRequest(
    /** Required if inline_message_id is not specified. Unique identifier for the target chat or username of the target supergroup in the format @username. */
    @SerialName("chat_id")
    val chatId: String? = null,

    /** Required if inline_message_id is not specified. Identifier of the message with the widget. */
    @SerialName("message_id")
    val messageId: Long? = null,

    /** Required if chat_id and message_id are not specified. Identifier of the inline message. */
    @SerialName("inline_message_id")
    val inlineMessageId: String? = null,

    /** New public data of the widget, 0-1024 bytes; pass an empty string to remove the public data. If omitted, then the public data isn't changed. */
    @SerialName("public_data")
    val publicData: String? = null,

    /** New data of the widget, which is specific to the message, 0-1024 bytes; pass an empty string to remove the data. If omitted, then the data isn't changed. */
    @SerialName("chat_data")
    val chatData: String? = null,
)

/**
 * Parameters for [editSharedWidgetData][com.github.ayastrebov.telegram.Bot.editSharedWidgetData].
 */
@Serializable
public data class EditSharedWidgetDataRequest(
    /** Unique identifier of the shared widget. */
    @SerialName("widget_id")
    val widgetId: String,

    /** New public data of the widget, 0-1024 bytes; pass an empty string to remove the public data. */
    @SerialName("public_data")
    val publicData: String,

    /** The maximum amount of time in seconds that the public data of the widget may be cached client-side; 5-3600. If omitted, then the current value is kept, which is 30 by default. */
    @SerialName("cache_time")
    val cacheTime: Int? = null,
)
