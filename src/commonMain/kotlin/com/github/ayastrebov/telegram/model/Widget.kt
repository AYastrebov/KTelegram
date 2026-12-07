package com.github.ayastrebov.telegram.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** This object describes an HTML widget. */
@Serializable
public data class Widget(
    /** HTML code of the widget. */
    val html: String,

    /** Unique identifier of the shared widget, which can be used to send the widget again using the method sendSharedWidget; omitted if the widget isn't shared. */
    val id: String? = null,

    /** Width of the widget in logical pixels; omitted if the widget must occupy the whole width of the message bubble. */
    val width: Int? = null,

    /** Height of the widget in logical pixels; omitted if the height of the widget isn't fixed. */
    val height: Int? = null,

    /** Public data of the widget, which is available wherever the widget is shown. All messages with a shared widget have the same public data. */
    @SerialName("public_data")
    val publicData: String? = null,

    /** Data of the widget, which is specific to the message. */
    @SerialName("chat_data")
    val chatData: String? = null,
)

/** This object represents an incoming query from a widget in a message sent by the bot or via the bot. Use answerWidgetQuery to answer the query. Each user can send at most 5 queries per 5 seconds to the bot from all its widgets. */
@Serializable
public data class WidgetQuery(
    /** Unique identifier for this query. */
    val id: String,

    /** Sender. */
    val from: User,

    /** Global identifier, uniquely corresponding to the chat to which the message with the widget was sent. */
    @SerialName("chat_instance")
    val chatInstance: String,

    /** Type of the query. */
    val type: WidgetQueryType,

    /** Data of the query, 1-64 bytes. */
    val data: String,

    /** Chat with the message containing the widget; omitted if the widget is in an inline message. */
    val chat: Chat? = null,

    /** Identifier of the message containing the widget; omitted if the widget is in an inline message. */
    @SerialName("message_id")
    val messageId: Long? = null,

    /** Identifier of the inline message containing the widget. */
    @SerialName("inline_message_id")
    val inlineMessageId: String? = null,

    /** For widgets in inline messages, type of the chat to which the message was sent. Can be either “sender” for a private chat with the inline query sender, “private”, “group”, “supergroup”, or “channel”. */
    @SerialName("chat_type")
    val chatType: String? = null,

    /** Unique identifier of the shared widget, which sent the query; omitted if the widget isn't shared. */
    @SerialName("widget_id")
    val widgetId: String? = null,
)

/** This object represents an incoming query from a forwarded message with a shared widget created by the bot. Use answerWidgetQuery to answer the query. Each user can send at most 5 queries per 5 seconds to the bot from all its widgets. */
@Serializable
public data class SharedWidgetQuery(
    /** Unique identifier for this query. */
    val id: String,

    /** Sender. */
    val from: User,

    /** Type of the query. */
    val type: WidgetQueryType,

    /** Data of the query, 1-64 bytes. */
    val data: String,

    /** Unique identifier of the shared widget, which sent the query. */
    @SerialName("widget_id")
    val widgetId: String,
)

/** This object describes the type of a query from a widget. */
@Serializable
public sealed class WidgetQueryType

/** The query contains data for the bot. */
@Serializable
@SerialName("data")
public data class WidgetQueryTypeData(
    /** TON wallet card of the user who sent the query, if it was sent to the bot along with the query. */
    @SerialName("wallet_card")
    val walletCard: TonWalletCard? = null,
) : WidgetQueryType()

/** The query contains data signed by a TON wallet of the user who sent the query. The data is signed for the domain bot<bot_id>, where <bot_id> is the identifier of the bot. */
@Serializable
@SerialName("sign_data")
public data class WidgetQueryTypeSignData(
    /** The wallet that signed the data. */
    val wallet: WidgetQueryWallet,

    /** JSON-serialized signed data. */
    @SerialName("sign_data")
    val signData: String,
) : WidgetQueryType()

/** The query notifies the bot about a transaction sent from a TON wallet of the user who sent the query. */
@Serializable
@SerialName("sent_transaction")
public data class WidgetQueryTypeSentTransaction(
    /** The wallet from which the transaction was sent. */
    val wallet: WidgetQueryWallet,

    /** Value of msg_hash of the transaction. */
    @SerialName("msg_hash")
    val msgHash: String,
) : WidgetQueryType()

/** This object describes a TON wallet of the user, which is used in a query from a widget. */
@Serializable
public data class WidgetQueryWallet(
    /** Address of the wallet. */
    val address: String,

    /** Balance of the wallet, in the smallest units of the cryptocurrency, as a decimal number. */
    val amount: String,

    /** Hex-encoded public key of the wallet; omitted if unknown. */
    @SerialName("public_key")
    val publicKey: String? = null,

    /** Base64-encoded serialized StateInit of the wallet contract; omitted if and only if public_key is omitted. */
    @SerialName("state_init")
    val stateInit: String? = null,
)
