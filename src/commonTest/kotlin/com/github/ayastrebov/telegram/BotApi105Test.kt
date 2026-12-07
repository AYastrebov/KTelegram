package com.github.ayastrebov.telegram

import com.github.ayastrebov.telegram.model.*
import com.github.ayastrebov.telegram.request.*
import io.ktor.client.request.*
import io.ktor.content.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlin.test.*

/** Covers the types and methods added in Bot API 10.4 and 10.5. */
class BotApi105Test {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** Calls [block] against a mock bot and returns the request's JSON body with whitespace normalized. */
    private suspend fun bodyOf(endpoint: String, response: String = OK_TRUE_JSON, block: suspend (Bot) -> Unit): String {
        var request: HttpRequestData? = null
        val bot = createTestBot(response, assertRequest = { request = it })
        block(bot)
        bot.close()
        assertEquals(HttpMethod.Post, request!!.method, endpoint)
        assertTrue(request!!.url.encodedPath.endsWith("/$endpoint"), "$endpoint -> ${request!!.url.encodedPath}")
        val text = (request!!.body as? TextContent)?.text ?: return ""
        return json.parseToJsonElement(text).toString()
    }

    private val messageResponse = """{"ok": true, "result": $MESSAGE_JSON}"""

    private val giftJson = """
    {
        "gift_id": "g", "base_name": "Cap", "name": "Cap-1", "number": 1,
        "model": {"name": "m", "sticker": $STICKER_JSON, "rarity_per_mille": 5, "rarity": "epic"},
        "symbol": {"name": "s", "sticker": $STICKER_JSON, "rarity_per_mille": 6},
        "backdrop": {"name": "b", "rarity_per_mille": 7, "colors": {"center_color": 1, "edge_color": 2, "symbol_color": 3, "text_color": 16777215}},
        "is_from_blockchain": true,
        "publisher_chat": $CHAT_JSON,
        "future_field": {}
    }
    """

    // --- Bot settings ---

    @Test
    fun getMeReturnsBotFullInfo() = runTest {
        val bot = createTestBot(
            """{"ok": true, "result": {"id": 1, "is_bot": true, "first_name": "B", "username": "b_bot",
                "active_usernames": ["b_bot", "b_app"], "can_join_groups": true, "needs_inline_query_location": true,
                "inline_query_placeholder": "Search", "has_topic_sidebar": true, "future_field": 1}}""",
        )
        val me = bot.getMe().getOrThrow()
        bot.close()
        assertEquals(listOf("b_bot", "b_app"), me.activeUsernames)
        assertEquals("Search", me.inlineQueryPlaceholder)
        assertTrue(me.canJoinGroups && me.needsInlineQueryLocation && me.hasTopicSidebar)
        assertFalse(me.canManageBots)
    }

    @Test
    fun setMySettingsSendsOnlySpecifiedSettings() = runTest {
        val body = bodyOf("setMySettings") {
            it.setMySettings(
                SetMySettingsRequest(
                    inlineQueryPlaceholder = "",
                    canJoinGroups = false,
                    inlineFeedbackShareDenominator = 0,
                    callbackQueryMode = CallbackQueryMode.Inline,
                ),
            ).getOrThrow()
        }
        assertEquals(
            """{"inline_query_placeholder":"","inline_feedback_share_denominator":0,"can_join_groups":false,"callback_query_mode":"inline"}""",
            body,
        )
    }

    // --- Ephemeral replies ---

    @Test
    fun ephemeralReplyNeedsOnlyCallbackQueryId() = runTest {
        val body = bodyOf("sendMessage", messageResponse) {
            it.sendMessage(
                SendMessageRequest(text = "hi", ephemeralMessageParameters = EphemeralMessageParameters(callbackQueryId = "q")),
            ).getOrThrow()
        }
        assertEquals("""{"text":"hi","ephemeral_message_parameters":{"callback_query_id":"q"}}""", body)
    }

    @Test
    fun replyToEphemeralMessageOmitsMessageId() = runTest {
        val body = bodyOf("sendMessage", messageResponse) {
            it.sendMessage(
                SendMessageRequest(
                    chatId = "1",
                    text = "hi",
                    replyParameters = ReplyParameters(ephemeralMessageId = 9),
                    ephemeralMessageParameters = EphemeralMessageParameters(receiverUserId = 5),
                ),
            ).getOrThrow()
        }
        assertEquals(
            """{"chat_id":"1","text":"hi","reply_parameters":{"ephemeral_message_id":9},"ephemeral_message_parameters":{"receiver_user_id":5}}""",
            body,
        )
    }

    // --- Widgets ---

    @Test
    fun widgetMethodsEncodeRequests() = runTest {
        assertEquals(
            """{"chat_id":"1","html":"<b>x</b>","public_data":"p","allow_queries":true,"is_shared":true}""",
            bodyOf("sendWidget", messageResponse) {
                it.sendWidget(SendWidgetRequest("1", "<b>x</b>", publicData = "p", allowQueries = true, isShared = true)).getOrThrow()
            },
        )
        assertEquals(
            """{"chat_id":"1","widget_id":"w","parse_mode":"HTML"}""",
            bodyOf("sendSharedWidget", messageResponse) {
                it.sendSharedWidget(SendSharedWidgetRequest("1", "w", parseMode = ParseMode.HTML)).getOrThrow()
            },
        )
        assertEquals(
            """{"widget_query_id":"q","data":"d"}""",
            bodyOf("answerWidgetQuery") { it.answerWidgetQuery(AnswerWidgetQueryRequest("q", "d")).getOrThrow() },
        )
        assertEquals(
            """{"chat_id":"1","message_id":2,"chat_data":""}""",
            bodyOf("editMessageWidgetData") {
                it.editMessageWidgetData(EditMessageWidgetDataRequest(chatId = "1", messageId = 2, chatData = "")).getOrThrow()
            },
        )
        assertEquals(
            """{"widget_id":"w","public_data":"p","cache_time":60}""",
            bodyOf("editSharedWidgetData") { it.editSharedWidgetData(EditSharedWidgetDataRequest("w", "p", 60)).getOrThrow() },
        )
    }

    @Test
    fun widgetQueryUpdatesDecodeEveryType() {
        val wallet = """{"address": "a", "amount": "10", "public_key": "k", "state_init": "s"}"""
        fun update(type: String) = json.decodeFromString<Update>(
            """{"update_id": 1, "widget_query": {"id": "q", "from": $USER_JSON, "chat": $CHAT_JSON, "message_id": 5,
                "chat_instance": "c", "type": $type, "data": "d", "future_field": 1}}""",
        ).widgetQuery!!

        val data = update("""{"type": "data", "wallet_card": {"address": "a", "amount": "1", "stickers": [{
            "position": {"x_percentage": 1.5, "y_percentage": 2, "width_percentage": 3, "height_percentage": 4, "rotation_angle": 0, "corner_radius_percentage": 0},
            "nft": {"address": "n", "index": "7", "name": "N", "description": "", "attributes": [{"trait_type": "t", "value": "v"}], "gift": $giftJson}}]}}""")
        assertEquals(5L, data.messageId)
        val sticker = assertIs<WidgetQueryTypeData>(data.type).walletCard!!.stickers.single()
        assertEquals(1.5, sticker.position.xPercentage)
        assertEquals("Cap-1", sticker.nft.gift?.name)

        assertEquals(WidgetQueryTypeData(), update("""{"type": "data"}""").type)
        assertEquals("{}", assertIs<WidgetQueryTypeSignData>(update("""{"type": "sign_data", "wallet": $wallet, "sign_data": "{}"}""").type).signData)
        assertEquals("k", assertIs<WidgetQueryTypeSentTransaction>(update("""{"type": "sent_transaction", "wallet": $wallet, "msg_hash": "h"}""").type).wallet.publicKey)
    }

    @Test
    fun sharedWidgetQueryUpdateDecodes() {
        val update = json.decodeFromString<Update>(
            """{"update_id": 1, "shared_widget_query": {"id": "q", "from": $USER_JSON, "type": {"type": "data"}, "data": "d", "widget_id": "w"}}""",
        )
        assertEquals("w", update.sharedWidgetQuery?.widgetId)
    }

    @Test
    fun widgetInlineContentHasNoDiscriminatorAndRoundTrips() {
        val contents = listOf(
            InputMessageContent.InputWidgetMessageContent(html = "<p>", isShared = true) to """{"html":"<p>","is_shared":true}""",
            InputMessageContent.InputSharedWidgetMessageContent(widgetId = "w", chatData = "c") to """{"widget_id":"w","chat_data":"c"}""",
        )
        for ((content, expected) in contents) {
            assertEquals(expected, json.encodeToString(InputMessageContentSerializer, content))
            val decoded = json.decodeFromString(InputMessageContentSerializer, expected)
            assertEquals(content::class, decoded::class)
            assertEquals(expected, json.encodeToString(InputMessageContentSerializer, decoded))
        }
    }

    // --- Messages and chats ---

    @Test
    fun messageDecodesNewFields() {
        val message = json.decodeFromString<Message>(
            """{"message_id": 1, "date": 1700000000, "chat": $CHAT_JSON,
                "widget": {"id": "w", "html": "<p>", "height": 100},
                "external_reply": {"origin": {"type": "hidden_user", "date": 1, "sender_user_name": "n"}, "widget": {"html": "<i>"}},
                "paid_messages_waived": {},
                "ton_wallet_transfer": {"transaction_id": "", "peer_address": "p", "amount": "-5"},
                "write_access_allowed": {"inviter": $USER_JSON}}""",
        )
        assertEquals(Widget(html = "<p>", id = "w", height = 100), message.widget)
        assertEquals("<i>", message.externalReply?.widget?.html)
        assertNotNull(message.paidMessagesWaived)
        assertEquals("-5", message.tonWalletTransfer?.amount)
        assertEquals(123456L, message.writeAccessAllowed?.inviter?.id)
        assertNull(json.decodeFromString<Message>(MESSAGE_JSON).widget)
    }

    @Test
    fun chatDecodesShareThemeAndWalletCard() {
        fun chat(theme: String) = json.decodeFromString<Chat>(
            """{"id": 1, "type": "private", "share_theme": $theme, "ton_wallet_card": {"address": "a", "amount": "1", "stickers": []}}""",
        )
        val emoji = chat("""{"type": "emoji", "background_backdrop_id": 3, "emojis": [{"type": "emoji", "emoji": "🔥"}, {"type": "custom_emoji", "custom_emoji_id": "9"}]}""")
        assertEquals(
            ChatShareThemeEmoji(listOf(EmojiTypeEmoji("🔥"), EmojiTypeCustomEmoji("9")), backgroundBackdropId = 3),
            emoji.shareTheme,
        )
        assertEquals("a", emoji.tonWalletCard?.address)
        assertEquals("Cap-1", assertIs<ChatShareThemeUniqueGift>(chat("""{"type": "unique_gift", "gift": $giftJson}""").shareTheme).gift.name)
    }

    // --- Rich text quotes ---

    @Test
    fun richTextRoundTripsStringsArraysAndObjects() {
        val wire = """["plain",["a",{"type":"bold","text":["b",{"type":"italic","text":"c"}]}],""" +
            """{"type":"date_time","text":"now","unix_time":1700000000,"date_time_format":"f"},""" +
            """{"type":"ton_address","text":"t","address":"EQ"},{"type":"mathematical_expression","expression":"x^2"},""" +
            """{"type":"button","button":{"text":"go","callback_data":"d"}}]"""
        val serializer = ListSerializer(RichTextSerializer)
        val texts = json.decodeFromString(serializer, wire)
        assertEquals(RichTextPlain("plain"), texts[0])
        assertEquals(
            RichTextList(
                listOf(
                    RichTextPlain("a"),
                    RichTextBold(RichTextList(listOf(RichTextPlain("b"), RichTextItalic(RichTextPlain("c"))))),
                ),
            ),
            texts[1],
        )
        assertEquals(1700000000L, assertIs<RichTextDateTime>(texts[2]).unixTime.epochSeconds)
        assertEquals("EQ", assertIs<RichTextTonAddress>(texts[3]).address)
        assertEquals(wire, json.encodeToString(serializer, texts))
    }

    @Test
    fun replyCanQuoteRichMessage() = runTest {
        val body = bodyOf("sendMessage", messageResponse) {
            it.sendMessage(
                SendMessageRequest(
                    chatId = "1",
                    text = "hi",
                    replyParameters = ReplyParameters(7, quoteRichTexts = listOf(RichTextPlain("a"), RichTextBold(RichTextPlain("b")))),
                ),
            ).getOrThrow()
        }
        assertTrue(body.contains(""""quote_rich_texts":["a",{"type":"bold","text":"b"}]"""), body)

        val quote = json.decodeFromString<TextQuote>("""{"text": "", "position": 0, "rich_texts": [{"type": "spoiler", "text": "x"}]}""")
        assertEquals(listOf<RichText>(RichTextSpoiler(RichTextPlain("x"))), quote.richTexts)
    }

    // --- Gifts, themes, verification ---

    @Test
    fun giftMethods() = runTest {
        val body = bodyOf("getUniqueGift", """{"ok": true, "result": $giftJson}""") {
            val gift = it.getUniqueGift(GetUniqueGiftRequest("Cap-1")).getOrThrow()
            assertEquals("epic", gift.model.rarity)
            assertEquals(16777215, gift.backdrop.colors.textColor)
            assertEquals(true, gift.isFromBlockchain)
            assertEquals(-100123L, gift.publisherChat?.id)
            assertNull(gift.colors)
        }
        assertEquals("""{"name":"Cap-1"}""", body)
        assertEquals(
            """{"business_connection_id":"b","owned_gift_id":"g"}""",
            bodyOf("deleteBusinessAccountGift") { it.deleteBusinessAccountGift(DeleteBusinessAccountGiftRequest("b", "g")).getOrThrow() },
        )
    }

    @Test
    fun getChatShareThemeBackdropsDecodes() = runTest {
        val response = """{"ok": true, "result": {"backdrops": [{"id": 3, "name": "n", "colors": {"center_color": 1, "edge_color": 2, "symbol_color": 3, "text_color": 4}}]}}"""
        bodyOf("getChatShareThemeBackdrops", response) {
            assertEquals(
                listOf(ChatShareThemeBackdrop(3, "n", UniqueGiftBackdropColors(1, 2, 3, 4))),
                it.getChatShareThemeBackdrops().getOrThrow().backdrops,
            )
        }
    }

    @Test
    fun verificationMethods() = runTest {
        assertEquals(
            """{"user_id":5,"custom_description":"d","custom_description_parse_mode":"HTML"}""",
            bodyOf("verifyUser") {
                it.verifyUser(VerifyUserRequest(5, customDescription = "d", customDescriptionParseMode = ParseMode.HTML)).getOrThrow()
            },
        )
        assertEquals("""{"chat_id":"@c"}""", bodyOf("verifyChat") { it.verifyChat(VerifyChatRequest("@c")).getOrThrow() })
    }

    private companion object {
        const val STICKER_JSON =
            """{"file_id": "f", "file_unique_id": "u", "type": "regular", "width": 1, "height": 1, "is_animated": false, "is_video": false}"""
    }
}
