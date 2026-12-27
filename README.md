<div align="center">

<img src="common/src/main/resources/assets/lmfb/icon.png" alt="Load My Fxxking Books icon" width="160" />

# Load My Fxxking Books (`lmfb`)

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A?style=flat-square)
![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge-4A90E2?style=flat-square)
![Patchouli](https://img.shields.io/badge/Patchouli-1.20.1--84-8D6E63?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)

**Don't let one broken entry wipe an entire Patchouli book.**

English | [简体中文](README_zh.md)

</div>

By default, if any JSON file, category, entry, or page throws while Patchouli builds a book, the whole book turns blank. `lmfb` isolates each failure, keeps every valid entry and page readable, and replaces broken pages with a **resource-pack-customizable error page**.

> Client-side mod (Fabric & Forge). Not required on servers.

---

## How It Works

| Stage | Vanilla Patchouli | With `lmfb` |
| --- | --- | --- |
| JSON loading (categories / entries / templates) | Entire book emptied | Skips the broken file and logs it |
| Category build (e.g. missing `parent`) | Entire book emptied | Removes the broken category and logs it |
| Entry build | Entire book emptied | Removes the broken entry from both the registry and its category |
| Page build (e.g. missing item / entity ID) | Entire book emptied | Replaces only that page with an error page; other pages stay readable |

Full stack traces are written to `latest.log` under the `lmfb` logger.

---

## Custom Error Pages (Resource Pack / Per-Book)

Error pages are deserialized through Patchouli's own JSON pipeline, so any page type works (`patchouli:text`, `patchouli:image`, custom templates, etc.).

### Lookup Priority

1. **Per-book override** (current language → `en_us`)
   - Resource-pack books: `assets/<book_ns>/patchouli_books/<book_path>/<lang>/error_page.json`
   - External books: `patchouli_books/<book_path>/<lang>/error_page.json`
2. **Global override / built-in default** (current language → `en_us`; ships with `en_us` and `zh_cn`)
   - `assets/lmfb/patchouli/<lang>/error_page.json`
3. **Final fallback**: if every JSON candidate is missing or broken, falls back to a minimal `PageText` so the error page itself cannot crash the book.

### Placeholders

| Placeholder | Description |
| --- | --- |
| `{{book}}` | Book ID |
| `{{entry}}` | Entry ID |
| `{{page}}` | 1-based page number |
| `{{page_index}}` | 0-based page index |
| `{{error_type}}` | Root exception simple class name |
| `{{error_message}}` | Root exception message (truncated; full trace is in `latest.log`) |

### Example `error_page.json`

```json
{
  "type": "patchouli:text",
  "title": "Page Load Error",
  "text": "$(#9e2a2b)Page {{page}} failed to load.$()$(br2)$(bold){{error_type}}$()$(br){{error_message}}$(br2)$(#666666)Entry: {{entry}}$(br)See latest.log for full details.$()"
}
```

Placeholders are substituted on the parsed Gson AST, so quotes, backslashes, and newlines inside exception messages never break JSON syntax. `$(` is escaped to `$ (` to avoid accidental Patchouli formatting injection.

---

## Dependencies

| Loader | Required |
| --- | --- |
| **Fabric** | Fabric Loader `>=0.16.9`, Fabric API, Architectury API `>=9.2.14`, Fabric Language Kotlin `>=1.13.7+kotlin.2.2.21`, Patchouli |
| **Forge** | Forge `>=47`, Architectury API `>=9.2.14`, Kotlin for Forge `>=4`, Patchouli |

---

## Build & Run

Requires **JDK 17**.

```powershell
# Build common / fabric / forge
.\gradlew.bat :common:build :fabric:build :forge:build

# Launch dev client
.\gradlew.bat :fabric:runClient
.\gradlew.bat :forge:runClient
```

Release jars are written to `fabric/build/libs/lmfb-fabric-<version>.jar` and `forge/build/libs/lmfb-forge-<version>.jar`.

---

## Automated Releases

Pushing a `v*` tag (e.g. `v0.1.0`) triggers GitHub Actions to build both Fabric and Forge jars and publish a GitHub Release automatically.

---

## License

MIT
