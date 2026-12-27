// SPDX-License-Identifier: AGPL-3.0-or-later

package wund0r.naigre.reader.markdown

import wund0r.naigre.reader.navigation.BookmarkEntry
import wund0r.naigre.reader.navigation.BookmarkSource
import wund0r.naigre.reader.table.BookRecord
import wund0r.naigre.reader.table.LibraryItemKind
import java.util.Locale

/** Changes to visible Markdown also invalidate cached headings and extracted text. */
const val MARKDOWN_CONTENT_VERSION = 2

private val noteExtensions = setOf("md", "markdown")
private val imageExtensions = setOf("jpg", "jpeg", "png", "webp")

data class WikiLinkSpec(val target: String, val alias: String? = null) {
    val path = target.substringBefore('#')
    private val fragment = target.substringAfter('#', "")
    private val extension = path.substringAfterLast('/').substringAfterLast('.', "").lowercase(Locale.ROOT)
    val isNote = extension.isEmpty() || extension in noteExtensions
    val hasPage = extension == "pdf" && '#' in target
    val pageNumber = if (hasPage && fragment.startsWith("page=")) fragment.removePrefix("page=").toIntOrNull() else null
    val headings = if (isNote && '#' in target) fragment.split('#').map { it.trim() } else emptyList()
    val label = alias?.takeIf { it.isNotBlank() }
        ?: path.substringAfterLast('/') + if (headings.isEmpty()) "" else "#$fragment"

    private val relativeNote = isNote && (path.startsWith("./") || path.startsWith("../"))
    val valid: Boolean get() {
        if (path.isEmpty()) return headings.isNotEmpty() && validHeadings()
        val filePath = if (relativeNote) path.split('/').dropWhile { it == "." || it == ".." }.joinToString("/") else path
        if (normalizeWikiPath(filePath) == null) return false
        return when {
            isNote -> validHeadings()
            extension == "pdf" -> !hasPage || (pageNumber ?: 0) > 0
            else -> extension in imageExtensions && '#' !in target
        }
    }

    private fun validHeadings() = headings.none { it.isEmpty() || it.startsWith('^') }

    /** Compare only catalog paths. Explicit relative links stay inside the source import. */
    internal fun matchesNote(book: BookRecord, source: BookRecord?, allowShortPath: Boolean): Boolean {
        if (book.kind != LibraryItemKind.MARKDOWN) return false
        if (path.isEmpty()) return book.id == source?.id
        val sourcePath = source?.sourceRelativePath
        val fromDirectory = relativeNote && sourcePath != null
        val lookup = if (relativeNote && sourcePath != null) {
            val tree = source.uri.substringBefore("/document/", "")
            if (tree.isNotEmpty() && book.uri.substringBefore("/document/", "") != tree) return false
            val directory = sourcePath.split('/').dropLast(1).toMutableList()
            for (part in path.split('/')) {
                when (part) {
                    "." -> Unit
                    ".." -> if (directory.isEmpty()) return false else directory.removeAt(directory.lastIndex)
                    else -> directory.add(part)
                }
            }
            normalizeWikiPath(directory.joinToString("/"))
        } else normalizeWikiPath(path)
        if (lookup == null) return false
        val qualified = fromDirectory || '/' in lookup
        val candidate = if (qualified) book.sourceRelativePath ?: return false else book.fileName
        val normalized = normalizeWikiPath(candidate) ?: return false
        val name = if (extension.isEmpty() && normalized.substringAfterLast('.') in noteExtensions) {
            normalized.substringBeforeLast('.')
        } else normalized
        return name == lookup || allowShortPath && qualified && !relativeNote && name.endsWith("/$lookup")
    }

    companion object {
        fun parse(body: String): WikiLinkSpec? {
            val target = body.substringBefore('|').trim()
            if (target.isBlank() || body.any { it in "\r\n[]" }) return null
            return WikiLinkSpec(target, body.substringAfter('|', "").trim().takeIf { it.isNotEmpty() })
        }
    }
}

internal fun normalizeWikiPath(path: String): String? {
    val parts = path.removePrefix("./").split('/')
    if (path.startsWith('/') || ':' in path || parts.any { it.isBlank() || it == ".." || it == "." }) return null
    return parts.joinToString("/").lowercase(Locale.ROOT)
}

data class WikiLinkDestination(val bookId: String, val imageUri: String? = null) {
    /** Re-resolve the image's page index after an album refresh/reorder. */
    fun entry(book: BookRecord, spec: WikiLinkSpec): BookmarkEntry? {
        if (book.id != bookId || !spec.valid || spec.isNote && book.kind != LibraryItemKind.MARKDOWN) return null
        if (spec.headings.isNotEmpty()) {
            // A bare heading picks the first occurrence in document order. Parent headings
            // distinguish sections with the same title without relying on a generated slug.
            val parentsAndTitle = spec.headings.joinToString(" › ")
            val heading = book.pdfBookmarks.firstOrNull { entry ->
                val matchesPath = spec.headings.size == 1 || entry.path.equals(parentsAndTitle, ignoreCase = true) ||
                    entry.path.endsWith(" › $parentsAndTitle", ignoreCase = true)
                entry.source == BookmarkSource.MARKDOWN_HEADING && entry.pageIndex in 0 until book.pageCount &&
                    entry.title.equals(spec.headings.last(), ignoreCase = true) && matchesPath
            } ?: return null
            return heading.copy(title = spec.alias ?: heading.title)
        }
        val page = if (imageUri != null) book.imageFiles.indexOfFirst { it.uri == imageUri } else (spec.pageNumber ?: 1) - 1
        if (page !in 0 until book.pageCount || spec.hasPage && book.kind != LibraryItemKind.PDF) return null
        return BookmarkEntry(
            bookId = bookId,
            title = spec.label,
            pageIndex = page,
            source = if (imageUri != null) BookmarkSource.IMAGE_FILE else BookmarkSource.FILE_ROOT,
            stableKey = when {
                imageUri != null -> "image:$imageUri"
                spec.hasPage && page > 0 -> "wiki-page:$page"
                else -> "file-root"
            },
        )
    }
}

sealed interface WikiLinkResolution {
    data class Matches(val destinations: List<WikiLinkDestination>, val onTable: Boolean) : WikiLinkResolution
    data object Missing : WikiLinkResolution
    data object Invalid : WikiLinkResolution
}

/** Catalogue lookup only: never resolves a filesystem path or opens a document provider. */
object WikiLinkResolver {
    fun resolve(spec: WikiLinkSpec, books: List<BookRecord>, selectedIds: Set<String>, source: BookRecord? = null): WikiLinkResolution {
        if (!spec.valid) return WikiLinkResolution.Invalid
        val selected = candidates(spec, books.filter { it.id in selectedIds }, source)
        if (selected.isNotEmpty()) return WikiLinkResolution.Matches(selected, onTable = true)
        val library = candidates(spec, books.filter { it.id !in selectedIds }, source)
        return if (library.isEmpty()) WikiLinkResolution.Missing else WikiLinkResolution.Matches(library, onTable = false)
    }

    fun mayContain(spec: WikiLinkSpec, book: BookRecord, source: BookRecord? = null): Boolean {
        if (spec.isNote) return spec.matchesNote(book, source, allowShortPath = true)
        val path = normalizeWikiPath(spec.path) ?: return false
        if (book.kind != LibraryItemKind.IMAGE_COLLECTION) {
            return path == normalizeWikiPath(book.sourceRelativePath ?: book.fileName) ||
                '/' !in path && path == normalizeWikiPath(book.fileName)
        }
        if (spec.hasPage || path.substringAfterLast('.', "") !in imageExtensions) return false
        if ('/' !in path) return true
        val album = normalizeWikiPath(book.sourceRelativePath?.takeIf { it.isNotBlank() } ?: book.fileName) ?: return false
        return path.substringBeforeLast('/') == album
    }

    private fun candidates(spec: WikiLinkSpec, books: List<BookRecord>, source: BookRecord?): List<WikiLinkDestination> {
        if (spec.isNote) {
            val exact = books.filter { spec.matchesNote(it, source, allowShortPath = false) }
            val matches = if (exact.isEmpty() && '/' in spec.path) {
                books.filter { spec.matchesNote(it, source, allowShortPath = true) }
            } else exact
            return matches.map { WikiLinkDestination(it.id) }
        }
        val path = checkNotNull(normalizeWikiPath(spec.path))
        return books.flatMap { book ->
            when {
                !mayContain(spec, book, source) -> emptyList()
                book.kind != LibraryItemKind.IMAGE_COLLECTION -> listOf(WikiLinkDestination(book.id))
                spec.hasPage -> emptyList()
                else -> book.imageFiles.filter { image ->
                    val album = book.sourceRelativePath?.takeIf { it.isNotBlank() } ?: book.fileName
                    path == normalizeWikiPath("$album/${image.relativePath}") ||
                        '/' !in path && path == normalizeWikiPath(image.fileName)
                }.map { WikiLinkDestination(book.id, it.uri) }
            }
        }.distinct()
    }
}
