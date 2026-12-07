package com.github.ayastrebov.telegram.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** This object describes the theme of the screen for sharing a link to a user or a chat. */
@Serializable
public sealed class ChatShareTheme

/** The theme with emoji placed on a background. */
@Serializable
@SerialName("emoji")
public data class ChatShareThemeEmoji(
    /** The emoji; 0-6 regular or custom emoji. */
    val emojis: List<EmojiType>,

    /** Identifier of the backdrop used as the background; omitted if the default background is used. Use getChatShareThemeBackdrops to get details about the backdrop. */
    @SerialName("background_backdrop_id")
    val backgroundBackdropId: Long? = null,
) : ChatShareTheme()

/** The theme based on a unique gift owned by the user or the chat. */
@Serializable
@SerialName("unique_gift")
public data class ChatShareThemeUniqueGift(
    /** The gift. */
    val gift: UniqueGift,
) : ChatShareTheme()

/** This object describes a backdrop, which can be used as the background of a theme of the screen for sharing a link to a user or a chat. */
@Serializable
public data class ChatShareThemeBackdrop(
    /** Unique identifier of the backdrop. */
    val id: Long,

    /** Name of the backdrop. */
    val name: String,

    /** Colors of the backdrop. */
    val colors: UniqueGiftBackdropColors,
)

/** This object contains a list of backdrops, which can be used as the background of a theme of the screen for sharing a link to a user or a chat. */
@Serializable
public data class ChatShareThemeBackdrops(
    /** The list of backdrops. */
    val backdrops: List<ChatShareThemeBackdrop>,
)

/** This object describes an emoji. */
@Serializable
public sealed class EmojiType

/** A regular emoji. */
@Serializable
@SerialName("emoji")
public data class EmojiTypeEmoji(
    /** The emoji. */
    val emoji: String,
) : EmojiType()

/** A custom emoji. */
@Serializable
@SerialName("custom_emoji")
public data class EmojiTypeCustomEmoji(
    /** Identifier of the custom emoji. Use getCustomEmojiStickers to get full information about the sticker. */
    @SerialName("custom_emoji_id")
    val customEmojiId: String,
) : EmojiType()
