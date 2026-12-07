package com.github.ayastrebov.telegram.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.jsonObject

/**
 * Content of a message to be sent as a result of an inline query.
 *
 * Serialized by [InputMessageContentSerializer], which writes the concrete object as-is
 * (Telegram distinguishes the variants by their fields, not by a discriminator).
 */
@Serializable(with = InputMessageContentSerializer::class)
public sealed class InputMessageContent {
    /** Represents the content of a text message to be sent as the result of an inline query. */
    @Serializable
    public class InputTextMessageContent(
        @SerialName("message_text")
        public val messageText: String,

        @SerialName("parse_mode")
        public val parseMode: ParseMode? = null,

        @SerialName("entities")
        public val entities: List<MessageEntity>? = null,

        /** Link preview generation options for the message. */
        @SerialName("link_preview_options")
        public val linkPreviewOptions: LinkPreviewOptions? = null,
    ) : InputMessageContent()

    /** Represents the content of a message with an HTML widget to be sent as the result of an inline query. Currently, widgets can't be sent in response to inline queries in the production environment. */
    @Serializable
    public class InputWidgetMessageContent(
        /** HTML code of the widget, 1-32768 bytes. The code must not exceed 4096 bytes when compressed by zlib with the maximum compression level. */
        public val html: String,

        /** Width of the widget in logical pixels; omit if the widget must occupy the whole width of the message bubble. The width is clamped by the app to the range from 200 to the maximum width of the message bubble. */
        public val width: Int? = null,

        /** Height of the widget in logical pixels; omit if the height of the widget isn't fixed. The height is clamped by the app to the range 50-600. */
        public val height: Int? = null,

        /** Public data of the widget, 0-1024 bytes, which will be available wherever the widget is shown. If the widget is shared, then all messages with it will have the same public data. */
        @SerialName("public_data")
        public val publicData: String? = null,

        /** Data of the widget, which is specific to the message, 0-1024 bytes. */
        @SerialName("chat_data")
        public val chatData: String? = null,

        /** Widget caption, 0-1024 characters after entities parsing. */
        public val caption: String? = null,

        /** Mode for parsing entities in the widget caption. See formatting options for more details. */
        @SerialName("parse_mode")
        public val parseMode: ParseMode? = null,

        /** List of special entities that appear in the caption, which can be specified instead of parse_mode. */
        @SerialName("caption_entities")
        public val captionEntities: List<MessageEntity>? = null,

        /** Pass True if the caption must be shown above the widget. */
        @SerialName("show_caption_above_media")
        public val showCaptionAboveMedia: Boolean? = null,

        /** Pass True to allow the widget to send queries to the bot. */
        @SerialName("allow_queries")
        public val allowQueries: Boolean? = null,

        /** Pass True to create a shared widget. Each message sent from the result creates a separate shared widget, whose identifier is received by the bot only in the field widget_id of queries from the widget. To send an existing shared widget in response to an inline query, use InputSharedWidgetMessageContent instead. */
        @SerialName("is_shared")
        public val isShared: Boolean? = null,
    ) : InputMessageContent()

    /** Represents the content of a message with a shared widget to be sent as the result of an inline query. Currently, widgets can't be sent in response to inline queries in the production environment. */
    @Serializable
    public class InputSharedWidgetMessageContent(
        /** Unique identifier of the shared widget created by the bot. */
        @SerialName("widget_id")
        public val widgetId: String,

        /** Data of the widget, which is specific to the message, 0-1024 bytes. */
        @SerialName("chat_data")
        public val chatData: String? = null,

        /** Widget caption, 0-1024 characters after entities parsing. */
        public val caption: String? = null,

        /** Mode for parsing entities in the widget caption. See formatting options for more details. */
        @SerialName("parse_mode")
        public val parseMode: ParseMode? = null,

        /** List of special entities that appear in the caption, which can be specified instead of parse_mode. */
        @SerialName("caption_entities")
        public val captionEntities: List<MessageEntity>? = null,

        /** Pass True if the caption must be shown above the widget. */
        @SerialName("show_caption_above_media")
        public val showCaptionAboveMedia: Boolean? = null,
    ) : InputMessageContent()
}

/** Serializes [InputMessageContent] without a class discriminator. */
@OptIn(InternalSerializationApi::class, ExperimentalSerializationApi::class)
public object InputMessageContentSerializer : KSerializer<InputMessageContent> {
    override val descriptor: SerialDescriptor =
        buildSerialDescriptor("InputMessageContent", PolymorphicKind.SEALED)

    override fun serialize(encoder: Encoder, value: InputMessageContent) {
        when (value) {
            is InputMessageContent.InputTextMessageContent ->
                encoder.encodeSerializableValue(InputMessageContent.InputTextMessageContent.serializer(), value)
            is InputMessageContent.InputWidgetMessageContent ->
                encoder.encodeSerializableValue(InputMessageContent.InputWidgetMessageContent.serializer(), value)
            is InputMessageContent.InputSharedWidgetMessageContent ->
                encoder.encodeSerializableValue(InputMessageContent.InputSharedWidgetMessageContent.serializer(), value)
        }
    }

    override fun deserialize(decoder: Decoder): InputMessageContent {
        val jsonDecoder = decoder as? JsonDecoder
            ?: throw SerializationException("InputMessageContent can only be decoded from JSON")
        val element = jsonDecoder.decodeJsonElement().jsonObject
        val serializer = when {
            "message_text" in element -> InputMessageContent.InputTextMessageContent.serializer()
            "html" in element -> InputMessageContent.InputWidgetMessageContent.serializer()
            "widget_id" in element -> InputMessageContent.InputSharedWidgetMessageContent.serializer()
            else -> throw SerializationException("Unknown InputMessageContent variant: $element")
        }
        return jsonDecoder.json.decodeFromJsonElement(serializer, element)
    }
}
