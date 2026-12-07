package com.github.ayastrebov.telegram.request

import com.github.ayastrebov.telegram.model.BotCommand
import com.github.ayastrebov.telegram.model.BotCommandScope
import com.github.ayastrebov.telegram.model.CallbackQueryMode
import com.github.ayastrebov.telegram.model.ChatAdministratorRights
import com.github.ayastrebov.telegram.model.MenuButton
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Parameters for [setMyCommands][com.github.ayastrebov.telegram.Bot.setMyCommands].
 */
@Serializable
public data class SetMyCommandsRequest(
    val commands: List<BotCommand>,

    /** A JSON-serialized object, describing scope of users for which the commands are relevant. */
    val scope: BotCommandScope? = null,

    /** A two-letter ISO 639-1 language code. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [getMyCommands][com.github.ayastrebov.telegram.Bot.getMyCommands].
 */
@Serializable
public data class GetMyCommandsRequest(
    /** A JSON-serialized object, describing scope of users. */
    val scope: BotCommandScope? = null,

    /** A two-letter ISO 639-1 language code or an empty string. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [deleteMyCommands][com.github.ayastrebov.telegram.Bot.deleteMyCommands].
 */
@Serializable
public data class DeleteMyCommandsRequest(
    /** A JSON-serialized object, describing scope of users for which the commands are relevant. */
    val scope: BotCommandScope? = null,

    /** A two-letter ISO 639-1 language code. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [setMyName][com.github.ayastrebov.telegram.Bot.setMyName].
 */
@Serializable
public data class SetMyNameRequest(
    /** New bot name; 0-64 characters. */
    val name: String? = null,

    /** A two-letter ISO 639-1 language code. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [getMyName][com.github.ayastrebov.telegram.Bot.getMyName].
 */
@Serializable
public data class GetMyNameRequest(
    /** A two-letter ISO 639-1 language code or an empty string. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [setMyDescription][com.github.ayastrebov.telegram.Bot.setMyDescription].
 */
@Serializable
public data class SetMyDescriptionRequest(
    /** New bot description; 0-512 characters. */
    val description: String? = null,

    /** A two-letter ISO 639-1 language code. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [getMyDescription][com.github.ayastrebov.telegram.Bot.getMyDescription].
 */
@Serializable
public data class GetMyDescriptionRequest(
    /** A two-letter ISO 639-1 language code or an empty string. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [setMyShortDescription][com.github.ayastrebov.telegram.Bot.setMyShortDescription].
 */
@Serializable
public data class SetMyShortDescriptionRequest(
    /** New short description for the bot; 0-120 characters. */
    @SerialName("short_description")
    val shortDescription: String? = null,

    /** A two-letter ISO 639-1 language code. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [getMyShortDescription][com.github.ayastrebov.telegram.Bot.getMyShortDescription].
 */
@Serializable
public data class GetMyShortDescriptionRequest(
    /** A two-letter ISO 639-1 language code or an empty string. */
    @SerialName("language_code")
    val languageCode: String? = null,
)

/**
 * Parameters for [setMyDefaultAdministratorRights][com.github.ayastrebov.telegram.Bot.setMyDefaultAdministratorRights].
 */
@Serializable
public data class SetMyDefaultAdministratorRightsRequest(
    /** A JSON-serialized object describing new default administrator rights. */
    val rights: ChatAdministratorRights? = null,

    /** Pass True to change the default administrator rights of the bot in channels. */
    @SerialName("for_channels")
    val forChannels: Boolean? = null,
)

/**
 * Parameters for [getMyDefaultAdministratorRights][com.github.ayastrebov.telegram.Bot.getMyDefaultAdministratorRights].
 */
@Serializable
public data class GetMyDefaultAdministratorRightsRequest(
    /** Pass True to get default administrator rights of the bot in channels. */
    @SerialName("for_channels")
    val forChannels: Boolean? = null,
)

/**
 * Parameters for [setChatMenuButton][com.github.ayastrebov.telegram.Bot.setChatMenuButton].
 */
@Serializable
public data class SetChatMenuButtonRequest(
    /** Unique identifier for the target private chat. */
    @SerialName("chat_id")
    val chatId: Long? = null,

    /** A JSON-serialized object for the bot's new menu button. */
    @SerialName("menu_button")
    val menuButton: MenuButton? = null,
)

/**
 * Parameters for [getChatMenuButton][com.github.ayastrebov.telegram.Bot.getChatMenuButton].
 */
@Serializable
public data class GetChatMenuButtonRequest(
    /** Unique identifier for the target private chat. */
    @SerialName("chat_id")
    val chatId: Long? = null,
)

/**
 * Parameters for [setMySettings][com.github.ayastrebov.telegram.Bot.setMySettings].
 */
@Serializable
public data class SetMySettingsRequest(
    /** Pass True to enable inline mode for the bot or False to disable it. */
    @SerialName("supports_inline_queries")
    val supportsInlineQueries: Boolean? = null,

    /** New placeholder for inline queries, which is shown in the input field after the bot's username. Pass an empty string to use the default placeholder. */
    @SerialName("inline_query_placeholder")
    val inlineQueryPlaceholder: String? = null,

    /** Pass True to request the location of the user with every inline query to the bot or False to stop requesting it. */
    @SerialName("needs_inline_query_location")
    val needsInlineQueryLocation: Boolean? = null,

    /** Denominator of the share of chosen inline results received by the bot; the bot receives 1 out of inline_feedback_share_denominator chosen results. Must be one of 1, 10, 100, or 1000. Pass 0 to stop receiving chosen inline results. */
    @SerialName("inline_feedback_share_denominator")
    val inlineFeedbackShareDenominator: Int? = null,

    /** Pass True to allow adding the bot to groups or False to disallow it. */
    @SerialName("can_join_groups")
    val canJoinGroups: Boolean? = null,

    /** Pass True to disable privacy mode for the bot or False to enable it. */
    @SerialName("can_read_all_group_messages")
    val canReadAllGroupMessages: Boolean? = null,

    /** Pass True to allow connecting the bot to user accounts to manage them or False to disallow it. */
    @SerialName("can_connect_to_business")
    val canConnectToBusiness: Boolean? = null,

    /** Pass True to allow creating other bots that will be controlled by the bot or False to disallow it. */
    @SerialName("can_manage_bots")
    val canManageBots: Boolean? = null,

    /** Pass True to allow guest queries to the bot from chats it isn't a member of or False to disallow them. */
    @SerialName("supports_guest_queries")
    val supportsGuestQueries: Boolean? = null,

    /** Pass True to allow assigning the bot to process join request queries or False to disallow it. */
    @SerialName("supports_join_request_queries")
    val supportsJoinRequestQueries: Boolean? = null,

    /** Pass True to enable forum topic mode in private chats with the bot or False to disable it. */
    @SerialName("has_topics_enabled")
    val hasTopicsEnabled: Boolean? = null,

    /** Pass True to allow users to create and delete topics in private chats with the bot or False to disallow it. */
    @SerialName("allows_users_to_create_topics")
    val allowsUsersToCreateTopics: Boolean? = null,

    /** Pass True to show topics in private chats with the bot in a sidebar or False to stop showing them in a sidebar. */
    @SerialName("has_topic_sidebar")
    val hasTopicSidebar: Boolean? = null,

    /** Pass True to allow the bot to communicate with other bots in groups, private chats, and through business accounts or False to disallow it. */
    @SerialName("can_communicate_with_bots")
    val canCommunicateWithBots: Boolean? = null,

    /** Mode in which the bot receives callback queries from buttons in messages sent by the bot. Must be one of “default” (the field message is always used and contains an InaccessibleMessage if the message is inaccessible to the bot), “auto” (the field inline_message_id is used instead of the field message if the message is inaccessible to the bot; the field message can still contain an inaccessible message if the message has just been deleted), or “inline” (the field inline_message_id is always used instead of the field message). */
    @SerialName("callback_query_mode")
    val callbackQueryMode: CallbackQueryMode? = null,
)
