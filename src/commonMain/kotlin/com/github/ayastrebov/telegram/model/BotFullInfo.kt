package com.github.ayastrebov.telegram.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Full information about the bot itself, returned by [getMe][com.github.ayastrebov.telegram.Bot.getMe]. */
@Serializable
public data class BotFullInfo(
    /** Unique identifier for this bot. This number may have more than 32 significant bits and some programming languages may have difficulty/silent defects in interpreting it. But it has at most 52 significant bits, so a 64-bit integer or double-precision float type is safe for storing this identifier. */
    val id: Long,

    /** Always True. */
    @SerialName("is_bot")
    val isBot: Boolean = true,

    /** Bot's first name. */
    @SerialName("first_name")
    val firstName: String,

    /** True, if the bot can be added to groups. */
    @SerialName("can_join_groups")
    val canJoinGroups: Boolean = false,

    /** True, if privacy mode is disabled for the bot. */
    @SerialName("can_read_all_group_messages")
    val canReadAllGroupMessages: Boolean = false,

    /** True, if the bot supports guest queries from chats it is not a member of. */
    @SerialName("supports_guest_queries")
    val supportsGuestQueries: Boolean = false,

    /** True, if the bot supports inline queries. */
    @SerialName("supports_inline_queries")
    val supportsInlineQueries: Boolean = false,

    /** True, if the bot requests the location of the user with every inline query. */
    @SerialName("needs_inline_query_location")
    val needsInlineQueryLocation: Boolean = false,

    /** True, if the bot can be connected to a user account to manage it. */
    @SerialName("can_connect_to_business")
    val canConnectToBusiness: Boolean = false,

    /** True, if the bot has a main Web App. */
    @SerialName("has_main_web_app")
    val hasMainWebApp: Boolean = false,

    /** True, if the bot has forum topic mode enabled in private chats. */
    @SerialName("has_topics_enabled")
    val hasTopicsEnabled: Boolean = false,

    /** True, if the bot allows users to create and delete topics in private chats. */
    @SerialName("allows_users_to_create_topics")
    val allowsUsersToCreateTopics: Boolean = false,

    /** True, if topics in private chats with the bot are shown in a sidebar. */
    @SerialName("has_topic_sidebar")
    val hasTopicSidebar: Boolean = false,

    /** True, if other bots can be created to be controlled by the bot. */
    @SerialName("can_manage_bots")
    val canManageBots: Boolean = false,

    /** True, if the bot supports join request queries and can be assigned to process them. */
    @SerialName("supports_join_request_queries")
    val supportsJoinRequestQueries: Boolean = false,

    /** Bot's username. */
    val username: String? = null,

    /** If non-empty, the list of all active usernames of the bot. */
    @SerialName("active_usernames")
    val activeUsernames: List<String>? = null,

    /** Placeholder for inline queries, which is shown in the input field after the bot's username; omitted if the default placeholder is used. */
    @SerialName("inline_query_placeholder")
    val inlineQueryPlaceholder: String? = null,
)
