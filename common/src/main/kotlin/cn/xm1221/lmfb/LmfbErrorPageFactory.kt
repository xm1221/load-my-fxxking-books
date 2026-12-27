package cn.xm1221.lmfb

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import vazkii.patchouli.client.book.BookContentsBuilder
import vazkii.patchouli.client.book.BookEntry
import vazkii.patchouli.client.book.BookPage
import vazkii.patchouli.client.book.ClientBookRegistry
import vazkii.patchouli.client.book.page.PageText
import vazkii.patchouli.common.book.Book
import vazkii.patchouli.common.book.BookFolderLoader
import vazkii.patchouli.common.book.BookRegistry
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

/**
 * Builds a fallback Patchouli [BookPage] from JSON in strict priority order:
 * 1. Per-book override (localized, then `en_us`):
 *    - Resource-pack books: `assets/<bookNs>/patchouli_books/<bookPath>/<lang>/error_page.json`
 *    - External books: `patchouli_books/<bookPath>/<lang>/error_page.json`
 * 2. Built-in (resource-pack-overridable) fallback:
 *    - `assets/lmfb/patchouli/<lang>/error_page.json`
 *    - `assets/lmfb/patchouli/en_us/error_page.json`
 * 3. Minimal hardcoded [PageText] if all JSON candidates fail or are missing.
 *
 * Placeholders (`{{book}}`, `{{entry}}`, `{{page}}`, `{{page_index}}`,
 * `{{error_type}}`, `{{error_message}}`) are replaced on the parsed Gson AST
 * so quotes/backslashes/newlines inside exception messages can never break JSON syntax.
 */
object LmfbErrorPageFactory {
    private const val DEFAULT_LANG = "en_us"
    private const val ERROR_PAGE_FILE = "error_page.json"
    private const val MAX_MESSAGE_LENGTH = 220

    @JvmStatic
    fun create(
        book: Book,
        entryId: ResourceLocation,
        pageNum: Int,
        error: Throwable,
        level: Level,
        entry: BookEntry,
        builder: BookContentsBuilder,
    ): BookPage {
        val root = unwrapRootCause(error)
        val errorType = sanitizeForPatchouli(root.javaClass.simpleName.ifBlank { "Exception" })
        val rawMessage = root.message?.takeIf { it.isNotBlank() } ?: errorType
        val errorMessage = sanitizeForPatchouli(truncate(rawMessage, MAX_MESSAGE_LENGTH))

        val placeholders = mapOf(
            "{{book}}" to book.id.toString(),
            "{{entry}}" to entryId.toString(),
            "{{page}}" to (pageNum + 1).toString(),
            "{{page_index}}" to pageNum.toString(),
            "{{error_type}}" to errorType,
            "{{error_message}}" to errorMessage,
        )

        val candidates = collectTemplateCandidates(book)
        for ((sourceLabel, json) in candidates) {
            try {
                val patchedJson = applyPlaceholders(json, placeholders)
                val page = ClientBookRegistry.INSTANCE.gson.fromJson(patchedJson, BookPage::class.java)
                    ?: error("Patchouli deserialized error page JSON as null")
                page.build(level, entry, builder, pageNum)
                return page
            } catch (t: Throwable) {
                LmfbMod.LOGGER.warn(
                    "Failed to build fallback page from {} for {} {}#{}; trying next fallback",
                    sourceLabel,
                    book.id,
                    entryId,
                    pageNum,
                    t,
                )
            }
        }

        LmfbMod.LOGGER.error(
            "All JSON fallback pages failed for {} {}#{}; using minimal PageText",
            book.id,
            entryId,
            pageNum,
        )
        return createMinimalFallback(pageNum, errorType, errorMessage, level, entry, builder)
    }

    private fun collectTemplateCandidates(book: Book): Sequence<Pair<String, JsonElement>> = sequence {
        val currentLang = (ClientBookRegistry.INSTANCE.currentLang?.takeIf { it.isNotBlank() }
            ?: Minecraft.getInstance().languageManager.selected).lowercase()
        val langs = linkedSetOf(currentLang, DEFAULT_LANG)
        val resourceManager = Minecraft.getInstance().resourceManager

        // 1. Same-book error_page.json (localized -> en_us)
        if (book.isExternal) {
            val loadDir = BookFolderLoader.loadDir
            if (loadDir != null) {
                for (lang in langs) {
                    val file = File(loadDir, "${book.id.path}/$lang/$ERROR_PAGE_FILE")
                    if (!file.isFile) continue
                    val json = readFileJson(file) ?: continue
                    yield(file.path to json)
                }
            }
        } else {
            for (lang in langs) {
                val location = ResourceLocation(
                    book.id.namespace,
                    "${BookRegistry.BOOKS_LOCATION}/${book.id.path}/$lang/$ERROR_PAGE_FILE",
                )
                val json = readResourceJson(resourceManager, location) ?: continue
                yield(location.toString() to json)
            }
        }

        // 2. Built-in LMFB fallback (overridable via resource pack, localized -> en_us)
        for (lang in langs) {
            val location = ResourceLocation(LmfbMod.MOD_ID, "patchouli/$lang/$ERROR_PAGE_FILE")
            val json = readResourceJson(resourceManager, location) ?: continue
            yield(location.toString() to json)
        }
    }

    private fun readFileJson(file: File): JsonElement? {
        return try {
            file.inputStream().use { stream ->
                InputStreamReader(stream, StandardCharsets.UTF_8).use { reader ->
                    JsonParser.parseReader(reader)
                }
            }
        } catch (t: Throwable) {
            LmfbMod.LOGGER.warn("Failed to parse fallback page JSON file {}", file.path, t)
            null
        }
    }

    private fun readResourceJson(
        resourceManager: net.minecraft.server.packs.resources.ResourceManager,
        location: ResourceLocation,
    ): JsonElement? {
        val resource = resourceManager.getResource(location).orElse(null) ?: return null
        return try {
            resource.open().use { stream ->
                InputStreamReader(stream, StandardCharsets.UTF_8).use { reader ->
                    JsonParser.parseReader(reader)
                }
            }
        } catch (t: Throwable) {
            LmfbMod.LOGGER.warn("Failed to parse fallback page JSON resource {}", location, t)
            null
        }
    }

    private fun applyPlaceholders(element: JsonElement, placeholders: Map<String, String>): JsonElement {
        return when {
            element.isJsonObject -> {
                val copy = JsonObject()
                for ((key, value) in element.asJsonObject.entrySet()) {
                    copy.add(key, applyPlaceholders(value, placeholders))
                }
                copy
            }
            element.isJsonArray -> {
                val copy = JsonArray()
                for (item in element.asJsonArray) {
                    copy.add(applyPlaceholders(item, placeholders))
                }
                copy
            }
            element.isJsonPrimitive && element.asJsonPrimitive.isString -> {
                var value = element.asString
                for ((token, replacement) in placeholders) {
                    value = value.replace(token, replacement)
                }
                JsonPrimitive(value)
            }
            else -> element.deepCopy()
        }
    }

    private fun createMinimalFallback(
        pageNum: Int,
        errorType: String,
        errorMessage: String,
        level: Level,
        entry: BookEntry,
        builder: BookContentsBuilder,
    ): BookPage {
        val fallback = PageText()
        fallback.setText("Page ${pageNum + 1} failed: $errorType - $errorMessage")
        fallback.build(level, entry, builder, pageNum)
        return fallback
    }

    private fun sanitizeForPatchouli(input: String): String {
        return input
            .replace("$(", "$ (")
            .replace("\r\n", "\n")
            .replace('\r', '\n')
    }

    private fun truncate(input: String, maxLength: Int): String {
        return if (input.length <= maxLength) input else input.take(maxLength - 3) + "..."
    }

    private fun unwrapRootCause(error: Throwable): Throwable {
        var current = error
        var depth = 0
        while (depth < 5) {
            val next = current.cause ?: break
            if (next === current) break
            current = next
            depth++
        }
        return current
    }
}
