<h1 align="center">KTelegram</h1>

<p align="center">
  <strong>Kotlin Multiplatform client for the Telegram Bot API</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5.0"/>
  <img src="https://img.shields.io/badge/JDK-21-orange" alt="JDK 21"/>
  <img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License MIT"/>
  <img src="https://img.shields.io/badge/Platforms-Android%20%7C%20JVM%20%7C%20iOS%20%7C%20macOS%20%7C%20Linux%20%7C%20Windows%20%7C%20JS%20%7C%20Wasm-lightgrey" alt="Platforms"/>
</p>

KTelegram is a Kotlin Multiplatform client for the Telegram Bot API. One codebase runs on Android, JVM, iOS, macOS, Linux, Windows, JS and WebAssembly. HTTP goes through Ktor, JSON through kotlinx-serialization, and every call is a suspend function. The public API uses `explicitApi()` and is checked for binary compatibility on every build.

## Installation

The library is published to GitHub Packages, which needs a token even for public packages. Add the repository, the library, and a Ktor engine:

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/ayastrebov/ktelegram")
        credentials {
            username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
            password = providers.gradleProperty("gpr.token").orNull ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation("com.github.ayastrebov.telegram:telegram-api-client:0.7.0")
    // KTelegram does not bundle an HTTP engine; add the Ktor engine for your platform, e.g.:
    implementation("io.ktor:ktor-client-cio:3.6.2")      // JVM / Android / Native
    // implementation("io.ktor:ktor-client-js:3.6.2")    // JS / WasmJS
    // implementation("io.ktor:ktor-client-darwin:3.6.2") // iOS / macOS
}
```

Since 0.7.0, the library publishes every non-JVM target as a single [Kotlin archive](https://kotlinlang.org/docs/multiplatform/multiplatform-publish-lib-setup.html#publication-format) (`.kar.xz`), so multiplatform, Native, JS and Wasm projects need Kotlin 2.5.0 or newer.

KTelegram does not ship an HTTP engine. Without one on the classpath, `TelegramBot(...)` fails at construction with `Failed to find HTTP client engine implementation`. You can also pass one in: `TelegramBot(token, engine = CIO.create())`.

## Quick start

```kotlin
val bot = TelegramBot("YOUR_BOT_TOKEN")

// Verify the connection
val me = bot.getMe().getOrThrow()
println("Bot: ${me.firstName} (@${me.username})")

// Send a message
bot.sendMessage(SendMessageRequest(
    chatId = "123456",
    text = "Hello from KTelegram!"
)).getOrThrow()

// Don't forget to close when done
bot.close()
```

## Supported platforms

| Platform | Target |
|----------|--------|
| Android | `android` |
| JVM | `jvm` |
| iOS | `iosArm64`, `iosSimulatorArm64` |
| macOS | `macosArm64` |
| Linux | `linuxX64` |
| Windows | `mingwX64` |
| JavaScript | `js` (Node.js) |
| WebAssembly | `wasmJs` |

## Polling

```kotlin
val bot = TelegramBot("YOUR_BOT_TOKEN")
var offset = 0L

while (true) {
    val updates = bot.getUpdates(GetUpdatesRequest(offset = offset, timeout = 30)).getOrThrow()
    for (update in updates) {
        offset = update.updateId + 1
        container.processUpdate(update)
    }
}
```

## Webhooks

If you run an HTTPS server (Ktor, Spring, anything), register a webhook and Telegram will push updates to it:

```kotlin
val bot = TelegramBot("YOUR_BOT_TOKEN")

// Register the webhook
bot.setWebhook(SetWebhookRequest(
    url = "https://your-server.com/webhook"
)).getOrThrow()

// In your HTTP handler, deserialize the incoming JSON
val json = Json { ignoreUnknownKeys = true }
val update = json.decodeFromString<Update>(requestBody)

// Process it
container.processUpdate(update)

// When shutting down
bot.deleteWebhook(DeleteWebhookRequest()).getOrThrow()
bot.close()
```

For long polling, `getUpdates` raises the HTTP request timeout to the poll `timeout` plus 10 seconds, so the engine does not cut the poll short. Every other call uses the engine's default timeout. Change it in the `configure` block: `TelegramBot(token) { install(HttpTimeout) { requestTimeoutMillis = 30_000 } }`.

Polling and webhooks cannot be used together. While a webhook is set, Telegram returns nothing from `getUpdates`.

## Handlers

Updates go through a chain of handlers in registration order. The first handler that returns `true` stops the chain, so register specific handlers before general ones.

### Commands

```kotlin
val commandHandler = CommandHandler(botName = "my_bot")
commandHandler.registerCommands {
    register("start") { update ->
        bot.sendMessage(SendMessageRequest(
            chatId = update.message!!.chat.id.toString(),
            text = "Welcome!"
        ))
    }
    register("help") { update ->
        bot.sendMessage(SendMessageRequest(
            chatId = update.message!!.chat.id.toString(),
            text = "Available commands: /start, /help"
        ))
    }
}
```

### Messages

```kotlin
val messageHandler = MessageHandler()
messageHandler.registerActions {
    register(
        filter = { it.contains("hello", ignoreCase = true) },
        action = { update ->
            bot.sendMessage(SendMessageRequest(
                chatId = update.message!!.chat.id.toString(),
                text = "Hello to you too!"
            ))
            true
        }
    )
}
```

### Callback queries (inline keyboards)

```kotlin
val callbackHandler = CallbackQueryHandler()
callbackHandler.registerCallbacks {
    onData("approve") { query ->
        bot.answerCallbackQuery(AnswerCallbackQueryRequest(
            callbackQueryId = query.id,
            text = "Approved!"
        ))
    }
    onPrefix("page_") { query ->
        // Handle pagination: query.data is "page_1", "page_2", etc.
    }
}
```

### Wiring it together

```kotlin
val container = HandlersContainer()
container.registerHandlers {
    register(commandHandler)
    register(callbackHandler)
    register(messageHandler) // catch-all last
}
```

## Error handling

Every API method returns a `Response<T>`. Pick how strict you want to be:

```kotlin
// Throw on error
val user = bot.getMe().getOrThrow()

// Null on error
val user = bot.getMe().getOrNull()

// Check manually
val response = bot.sendMessage(request)
if (response.isError) {
    println("Error ${response.errorCode}: ${response.description}")
}
```

## Testing with MockEngine

Pass a Ktor `MockEngine` to test against canned responses instead of the real API:

```kotlin
val mockEngine = MockEngine { request ->
    respond(
        content = """{"ok": true, "result": {"id": 1, "is_bot": true, "first_name": "Test"}}""",
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )
}

val bot = TelegramBot("test-token", engine = mockEngine)
val me = bot.getMe().getOrThrow()
assertEquals("Test", me.firstName)
```

## API coverage

Models and methods follow [Bot API 10.5](https://core.telegram.org/bots/api) from November 2026.

| Category | Methods |
|----------|---------|
| Updates | `getUpdates`, `getMe` |
| Messages | `sendMessage`, `sendMessageDraft`, `sendPhoto`, `sendAudio`, `sendDocument`, `sendVideo`, `sendAnimation`, `sendVoice`, `sendVideoNote`, `sendLocation`, `sendVenue`, `sendContact`, `sendDice`, `sendSticker`, `sendPoll`, `sendMediaGroup`, `forwardMessage`, `forwardMessages`, `copyMessage`, `copyMessages`, `deleteMessages`, `sendChatAction` |
| Editing | `editMessageText`, `editMessageCaption`, `editMessageMedia`, `editMessageReplyMarkup`, `editMessageLiveLocation`, `stopMessageLiveLocation`, `setMessageReaction`, `stopPoll`, `deleteMessage` |
| Chat | `getChat`, `getChatMemberCount`, `getChatMember`, `getChatAdministrators`, `banChatMember`, `unbanChatMember`, `restrictChatMember`, `promoteChatMember`, `setChatAdministratorCustomTitle`, `banChatSenderChat`, `unbanChatSenderChat`, `setChatPermissions`, `leaveChat`, `setChatTitle`, `setChatDescription`, `deleteChatPhoto`, `pinChatMessage`, `unpinChatMessage`, `unpinAllChatMessages`, `setChatMemberTag`, `exportChatInviteLink`, `createChatInviteLink`, `editChatInviteLink`, `revokeChatInviteLink`, `approveChatJoinRequest`, `declineChatJoinRequest`, `getUserProfilePhotos`, `getUserChatBoosts`, `getBusinessConnection` |
| Forum topics | `createForumTopic`, `editForumTopic`, `closeForumTopic`, `reopenForumTopic`, `deleteForumTopic`, `unpinAllForumTopicMessages` |
| Callbacks | `answerCallbackQuery` |
| Inline | `answerInlineQuery` |
| Payments | `answerPreCheckoutQuery`, `answerShippingQuery` |
| Widgets | `sendWidget`, `sendSharedWidget`, `answerWidgetQuery`, `editMessageWidgetData`, `editSharedWidgetData` |
| Gifts | `getUniqueGift`, `deleteBusinessAccountGift` |
| Verification | `verifyUser`, `verifyChat` |
| Files | `getFile` |
| Webhooks | `setWebhook`, `getWebhookInfo`, `deleteWebhook` |
| Commands & bot info | `setMySettings`, `setMyCommands`, `getMyCommands`, `deleteMyCommands`, `setMyName`, `getMyName`, `setMyDescription`, `getMyDescription`, `setMyShortDescription`, `getMyShortDescription`, `setMyDefaultAdministratorRights`, `getMyDefaultAdministratorRights`, `setChatMenuButton`, `getChatMenuButton` |
| Managed bots | `getManagedBotToken`, `replaceManagedBotToken`, `savePreparedKeyboardButton` |
| Profile | `setMyProfilePhoto`, `removeMyProfilePhoto`, `getChatShareThemeBackdrops` |
| Bot session | `logOut`, `closeBot` |

Still missing: stickers, invoices and Stars (`sendInvoice`, `createInvoiceLink`, `refundStarPayment` and friends), most gift methods, business account management, stories, editing ephemeral messages, rich messages, checklists, paid media, games, passport, and multipart file uploads. Pull requests for any of these are welcome.

## Documentation

API docs are generated with [Dokka](https://kotlinlang.org/docs/dokka-get-started.html) and deployed to GitHub Pages on each release. To build them locally, run `./gradlew dokkaGenerate`; the output lands in `build/dokka/html/`.

## Testing

```bash
./gradlew allTests   # all platforms
./gradlew jvmTest    # JVM only (fastest)
```

<details>
<summary>Publishing</summary>

Push a tag and the release workflow does the rest:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

The workflow runs the tests, publishes to GitHub Packages, creates a GitHub Release and deploys the docs.

Non-JVM targets are published in the `.kar` format (`kotlin.publicationFormat` in `gradle.properties`). To publish one module per target instead, pass `-Pkotlin.publicationFormat=LEGACY_MULTIPLE_PUBLICATIONS`.

To try a publish locally, run `./gradlew publishToMavenLocal`. To publish under a specific version, run `./gradlew publish -PKtelegramDeployVersion=1.0.0`.

</details>

## Artifact verification

Published artifacts are signed with GPG key `1F12E3B9547A1895`. Import it with:

```bash
curl -s https://github.com/AYastrebov.gpg | gpg --import
```

Then check a downloaded artifact against its `.asc` file:

```bash
gpg --verify telegram-api-client-0.7.0.kar.xz.asc telegram-api-client-0.7.0.kar.xz
```

<details>
<summary>Full public key</summary>

```
Fingerprint: 2CE6 896C 1EEB F87A CE39  FA80 1F12 E3B9 547A 1895
```

```bash
gpg --import <<'EOF'
-----BEGIN PGP PUBLIC KEY BLOCK-----

mDMEZqdsIhYJKwYBBAHaRw8BAQdAS6rlwMlFPFqmkiTEJmOHyEKGmRN14sVOfYDc
Hs2IbUq0QkFuZHJleSBZYXN0cmVib3YgKEdpdGh1YiBtYXZlbiBzaWduaW5nIGtl
eSkgPGF5YXN0cmVib3ZAZ21haWwuY29tPoiTBBMWCgA7FiEELOaJbB7r+HrOOfqA
HxLjuVR6GJUFAmanbCICGwMFCwkIBwICIgIGFQoJCAsCBBYCAwECHgcCF4AACgkQ
HxLjuVR6GJWf8AD/eyzPmVhWPoY1XR4A7ZHAVUWlSYTwuCunF2VL+tOdOPkBANoZ
WXuxjns+0VYvi8zHqtW6S01aCvIL3SOUOz6SFQQLuDgEZqdsIhIKKwYBBAGXVQEF
AQEHQOTSeVeGY9Ka6ysGL04wbDBbzExEL5YB6LfOf3Z93NM9AwEIB4h4BBgWCgAg
FiEELOaJbB7r+HrOOfqAHxLjuVR6GJUFAmanbCICGwwACgkQHxLjuVR6GJU6FQD/
WR9O11meCZ1KvrSmw6pm//5oBNFzUgw3ETo60/ohX/gBAK2qneb3yofoOuwB9ayM
GFtCIFc1VNn7Zz6rheJZu44D
=TcAg
-----END PGP PUBLIC KEY BLOCK-----
EOF
```

</details>

## Contributing

Fork the repository, branch from `master`, and open a pull request against `master`. You need JDK 21, and the Android target needs an SDK (`ANDROID_HOME` or `sdk.dir` in `local.properties`). Run `./gradlew build` before you submit; CI runs the same command.

The conventions for models, request DTOs, Bot methods and tests are in [`AGENTS.md`](AGENTS.md). That file is written for AI coding agents (Claude Code, Gemini in Android Studio, Codex, Junie and others read it automatically), and it is the single source of truth for humans too. Step-by-step procedures for adding Telegram types and methods live in `.claude/skills/ktelegram/SKILL.md`.

If you change the public API, run `./gradlew apiDump` and commit the updated `api/` files. If you add Bot methods, add them to the coverage table above.

### Releasing

Push a `v*` tag such as `v1.2.0`. The publish workflow uploads to GitHub Packages, creates a GitHub Release, and deploys the docs to GitHub Pages.

## License

MIT
