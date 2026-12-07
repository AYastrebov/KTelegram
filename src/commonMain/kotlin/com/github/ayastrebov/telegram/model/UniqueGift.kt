package com.github.ayastrebov.telegram.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** This object describes a unique gift that was upgraded from a regular gift. */
@Serializable
public data class UniqueGift(
    /** Identifier of the regular gift from which the gift was upgraded. */
    @SerialName("gift_id")
    val giftId: String,

    /** Human-readable name of the regular gift from which this unique gift was upgraded. */
    @SerialName("base_name")
    val baseName: String,

    /** Unique name of the gift. This name can be used in https://t.me/nft/... links and story areas. */
    val name: String,

    /** Unique number of the upgraded gift among gifts upgraded from the same regular gift. */
    val number: Int,

    /** Model of the gift. */
    val model: UniqueGiftModel,

    /** Symbol of the gift. */
    val symbol: UniqueGiftSymbol,

    /** Backdrop of the gift. */
    val backdrop: UniqueGiftBackdrop,

    /** True, if the original regular gift was exclusively purchasable by Telegram Premium subscribers. */
    @SerialName("is_premium")
    val isPremium: Boolean? = null,

    /** True, if the gift was used to craft another gift and isn't available anymore. */
    @SerialName("is_burned")
    val isBurned: Boolean? = null,

    /** True, if the gift is assigned from the TON blockchain and can't be resold or transferred in Telegram. */
    @SerialName("is_from_blockchain")
    val isFromBlockchain: Boolean? = null,

    /** The color scheme that can be used by the gift's owner for the chat's name, replies to messages and link previews; for business account gifts and gifts that are currently on sale only. */
    val colors: UniqueGiftColors? = null,

    /** Information about the chat that published the gift. */
    @SerialName("publisher_chat")
    val publisherChat: Chat? = null,
)

/** This object describes the model of a unique gift. */
@Serializable
public data class UniqueGiftModel(
    /** Name of the model. */
    val name: String,

    /** The sticker that represents the unique gift. */
    val sticker: Sticker,

    /** The number of unique gifts that receive this model for every 1000 gift upgrades. Always 0 for crafted gifts. */
    @SerialName("rarity_per_mille")
    val rarityPerMille: Int,

    /** Rarity of the model if it is a crafted model. Currently, can be “uncommon”, “rare”, “epic”, or “legendary”. */
    val rarity: String? = null,
)

/** This object describes the symbol shown on the pattern of a unique gift. */
@Serializable
public data class UniqueGiftSymbol(
    /** Name of the symbol. */
    val name: String,

    /** The sticker that represents the unique gift. */
    val sticker: Sticker,

    /** The number of unique gifts that receive this symbol for every 1000 gifts upgraded. */
    @SerialName("rarity_per_mille")
    val rarityPerMille: Int,
)

/** This object describes the backdrop of a unique gift. */
@Serializable
public data class UniqueGiftBackdrop(
    /** Name of the backdrop. */
    val name: String,

    /** Colors of the backdrop. */
    val colors: UniqueGiftBackdropColors,

    /** The number of unique gifts that receive this backdrop for every 1000 gifts upgraded. */
    @SerialName("rarity_per_mille")
    val rarityPerMille: Int,
)

/** This object describes the colors of the backdrop of a unique gift. */
@Serializable
public data class UniqueGiftBackdropColors(
    /** The color in the center of the backdrop in RGB format. */
    @SerialName("center_color")
    val centerColor: Int,

    /** The color on the edges of the backdrop in RGB format. */
    @SerialName("edge_color")
    val edgeColor: Int,

    /** The color to be applied to the symbol in RGB format. */
    @SerialName("symbol_color")
    val symbolColor: Int,

    /** The color for the text on the backdrop in RGB format. */
    @SerialName("text_color")
    val textColor: Int,
)

/** This object contains information about the color scheme for a user's name, message replies and link previews based on a unique gift. */
@Serializable
public data class UniqueGiftColors(
    /** Custom emoji identifier of the unique gift's model. */
    @SerialName("model_custom_emoji_id")
    val modelCustomEmojiId: String,

    /** Custom emoji identifier of the unique gift's symbol. */
    @SerialName("symbol_custom_emoji_id")
    val symbolCustomEmojiId: String,

    /** Main color used in light themes; RGB format. */
    @SerialName("light_theme_main_color")
    val lightThemeMainColor: Int,

    /** List of 1-3 additional colors used in light themes; RGB format. */
    @SerialName("light_theme_other_colors")
    val lightThemeOtherColors: List<Int>,

    /** Main color used in dark themes; RGB format. */
    @SerialName("dark_theme_main_color")
    val darkThemeMainColor: Int,

    /** List of 1-3 additional colors used in dark themes; RGB format. */
    @SerialName("dark_theme_other_colors")
    val darkThemeOtherColors: List<Int>,
)
