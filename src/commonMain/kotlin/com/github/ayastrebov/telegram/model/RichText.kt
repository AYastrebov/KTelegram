package com.github.ayastrebov.telegram.model

import com.github.ayastrebov.telegram.utils.InstantUnixSerializer
import kotlin.time.ExperimentalTime
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * A rich formatted text: plain text ([RichTextPlain]), a sequence of texts ([RichTextList]) or a formatted [RichTextEntity].
 *
 * Serialized by [RichTextSerializer] as a JSON string, array or object respectively.
 */
@Serializable(with = RichTextSerializer::class)
public sealed interface RichText

/** Plain text without formatting. */
public data class RichTextPlain(val text: String) : RichText

/** A sequence of rich texts. */
public data class RichTextList(val texts: List<RichText>) : RichText

/** A formatted rich text, distinguished by its `type`. */
@Serializable
public sealed class RichTextEntity : RichText

/** Serializes [RichText] as a JSON string, array or object. */
@OptIn(InternalSerializationApi::class, ExperimentalSerializationApi::class)
public object RichTextSerializer : KSerializer<RichText> {
    override val descriptor: SerialDescriptor =
        buildSerialDescriptor("RichText", PolymorphicKind.SEALED)

    override fun serialize(encoder: Encoder, value: RichText) {
        when (value) {
            is RichTextPlain -> encoder.encodeString(value.text)
            is RichTextList -> encoder.encodeSerializableValue(ListSerializer(this), value.texts)
            is RichTextEntity -> encoder.encodeSerializableValue(RichTextEntity.serializer(), value)
        }
    }

    override fun deserialize(decoder: Decoder): RichText {
        val jsonDecoder = decoder as? JsonDecoder
            ?: throw SerializationException("RichText can only be decoded from JSON")
        return when (val element = jsonDecoder.decodeJsonElement()) {
            is JsonPrimitive -> RichTextPlain(element.content)
            is JsonArray -> RichTextList(element.map { jsonDecoder.json.decodeFromJsonElement(this, it) })
            is JsonObject -> jsonDecoder.json.decodeFromJsonElement(RichTextEntity.serializer(), element)
        }
    }
}

/** A bold text. */
@Serializable
@SerialName("bold")
public data class RichTextBold(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** An italicized text. */
@Serializable
@SerialName("italic")
public data class RichTextItalic(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** An underlined text. */
@Serializable
@SerialName("underline")
public data class RichTextUnderline(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** A strikethrough text. */
@Serializable
@SerialName("strikethrough")
public data class RichTextStrikethrough(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** A text covered by a spoiler. */
@Serializable
@SerialName("spoiler")
public data class RichTextSpoiler(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** Formatted date and time. */
@OptIn(ExperimentalTime::class)
@Serializable
@SerialName("date_time")
public data class RichTextDateTime(
    /** The text. */
    val text: RichText,

    /** The Unix time associated with the entity. */
    @SerialName("unix_time")
    @Serializable(with = InstantUnixSerializer::class)
    val unixTime: kotlin.time.Instant,

    /** The string that defines the formatting of the date and time. See date-time entity formatting for more details. */
    @SerialName("date_time_format")
    val dateTimeFormat: String,
) : RichTextEntity()

/** A mention of a Telegram user by their identifier. */
@Serializable
@SerialName("text_mention")
public data class RichTextTextMention(
    /** The text. */
    val text: RichText,

    /** The mentioned user. */
    val user: User,
) : RichTextEntity()

/** A subscript text. */
@Serializable
@SerialName("subscript")
public data class RichTextSubscript(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** A superscript text. */
@Serializable
@SerialName("superscript")
public data class RichTextSuperscript(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** A marked text. */
@Serializable
@SerialName("marked")
public data class RichTextMarked(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** A monowidth text. */
@Serializable
@SerialName("code")
public data class RichTextCode(
    /** The text. */
    val text: RichText,
) : RichTextEntity()

/** A custom emoji. */
@Serializable
@SerialName("custom_emoji")
public data class RichTextCustomEmoji(
    /** Unique identifier of the custom emoji. Use getCustomEmojiStickers to get full information about the sticker. */
    @SerialName("custom_emoji_id")
    val customEmojiId: String,

    /** Alternative emoji for the custom emoji. */
    @SerialName("alternative_text")
    val alternativeText: String,
) : RichTextEntity()

/** A mathematical expression. */
@Serializable
@SerialName("mathematical_expression")
public data class RichTextMathematicalExpression(
    /** The expression in LaTeX format. */
    val expression: String,
) : RichTextEntity()

/** A text with a link. */
@Serializable
@SerialName("url")
public data class RichTextUrl(
    /** The text. */
    val text: RichText,

    /** URL of the link. */
    val url: String,
) : RichTextEntity()

/** A text with an email address. */
@Serializable
@SerialName("email_address")
public data class RichTextEmailAddress(
    /** The text. */
    val text: RichText,

    /** The email address. */
    @SerialName("email_address")
    val emailAddress: String,
) : RichTextEntity()

/** A text with a phone number. */
@Serializable
@SerialName("phone_number")
public data class RichTextPhoneNumber(
    /** The text. */
    val text: RichText,

    /** The phone number. */
    @SerialName("phone_number")
    val phoneNumber: String,
) : RichTextEntity()

/** A text with a bank card number. */
@Serializable
@SerialName("bank_card_number")
public data class RichTextBankCardNumber(
    /** The text. */
    val text: RichText,

    /** The bank card number. */
    @SerialName("bank_card_number")
    val bankCardNumber: String,
) : RichTextEntity()

/** An address in the TON blockchain. */
@Serializable
@SerialName("ton_address")
public data class RichTextTonAddress(
    /** Text of the address. */
    val text: RichText,

    /** The address. */
    val address: String,
) : RichTextEntity()

/** A mention by a username. */
@Serializable
@SerialName("mention")
public data class RichTextMention(
    /** The text. */
    val text: RichText,

    /** The username. */
    val username: String,
) : RichTextEntity()

/** A hashtag. */
@Serializable
@SerialName("hashtag")
public data class RichTextHashtag(
    /** The text. */
    val text: RichText,

    /** The hashtag. */
    val hashtag: String,
) : RichTextEntity()

/** A cashtag. */
@Serializable
@SerialName("cashtag")
public data class RichTextCashtag(
    /** The text. */
    val text: RichText,

    /** The cashtag. */
    val cashtag: String,
) : RichTextEntity()

/** A bot command. */
@Serializable
@SerialName("bot_command")
public data class RichTextBotCommand(
    /** The text. */
    val text: RichText,

    /** The bot command. */
    @SerialName("bot_command")
    val botCommand: String,
) : RichTextEntity()

/** A button. */
@Serializable
@SerialName("button")
public data class RichTextButton(
    /** The button. */
    val button: RichMessageButton,
) : RichTextEntity()

/** An anchor. */
@Serializable
@SerialName("anchor")
public data class RichTextAnchor(
    /** The name of the anchor. */
    val name: String,
) : RichTextEntity()

/** A link to an anchor. */
@Serializable
@SerialName("anchor_link")
public data class RichTextAnchorLink(
    /** The link text. */
    val text: RichText,

    /** The name of the anchor. If the name is empty, then the link brings the user back to the top of the message. */
    @SerialName("anchor_name")
    val anchorName: String,
) : RichTextEntity()

/** A reference. */
@Serializable
@SerialName("reference")
public data class RichTextReference(
    /** Text of the reference. */
    val text: RichText,

    /** The name of the reference. */
    val name: String,
) : RichTextEntity()

/** A link to a reference. */
@Serializable
@SerialName("reference_link")
public data class RichTextReferenceLink(
    /** The link text. */
    val text: RichText,

    /** The name of the reference. */
    @SerialName("reference_name")
    val referenceName: String,
) : RichTextEntity()

/** This object represents a button in a RichMessage. Exactly one of the fields other than text and style must be used to specify the type of the button. */
@Serializable
public data class RichMessageButton(
    /** Text of the button. May contain only plain text, RichTextCustomEmoji and RichTextDateTime entities. */
    val text: RichText,

    /** Style of the button. Must be one of “danger”, “success”, “primary”, or “link” (the button is shown as a regular link without borders). Apps may use theme-specific colors for the button background and text based on the style. The style “link” is allowed only for callback buttons. */
    val style: String? = null,

    /** HTTP or tg:// URL to be opened when the button is pressed. Links tg://user?id=<user_id> can be used to mention a user by their identifier without using a username, if this is allowed by their privacy settings. */
    val url: String? = null,

    /** Data to be sent in a callback query to the bot when the button is pressed, 1-64 bytes. */
    @SerialName("callback_data")
    val callbackData: String? = null,

    /** Description of the Web App that will be launched when the user presses the button. The Web App will be able to send an arbitrary message on behalf of the user using the method answerWebAppQuery. Available only in private chats between a user and the bot. Not supported for messages sent on behalf of a business account. */
    @SerialName("web_app")
    val webApp: WebAppInfo? = null,

    /** An HTTPS URL used to automatically authorize the user. Can be used as a replacement for the Telegram Login Widget. Not supported for ephemeral messages. */
    @SerialName("login_url")
    val loginUrl: LoginUrl? = null,

    /** If set, pressing the button will prompt the user to select one of their chats, open that chat and insert the bot's username and the specified inline query in the input field. May be empty, in which case just the bot's username will be inserted. Not supported for messages sent in channel direct messages chats and on behalf of a business account. */
    @SerialName("switch_inline_query")
    val switchInlineQuery: String? = null,

    /** If set, pressing the button will insert the bot's username and the specified inline query in the current chat's input field. May be empty, in which case only the bot's username will be inserted. Not supported in channels and for messages sent in channel direct messages chats and on behalf of a business account. */
    @SerialName("switch_inline_query_current_chat")
    val switchInlineQueryCurrentChat: String? = null,

    /** If set, pressing the button will prompt the user to select one of their chats of the specified type, open that chat and insert the bot's username and the specified inline query in the input field. Not supported for messages sent in channel direct messages chats and on behalf of a business account. */
    @SerialName("switch_inline_query_chosen_chat")
    val switchInlineQueryChosenChat: SwitchInlineQueryChosenChat? = null,

    /** A button that copies the specified text to the clipboard. */
    @SerialName("copy_text")
    val copyText: CopyTextButton? = null,

    /** If set, then the button is disabled and does nothing. */
    val disabled: DisabledButton? = null,
)

/** This object represents a disabled button which does nothing. Currently holds no information. */
@Serializable
public class DisabledButton
