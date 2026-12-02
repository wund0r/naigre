// SPDX-License-Identifier: AGPL-3.0-or-later

package wund0r.naigre.reader.table

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.json.JSONObject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class BookLibraryRepositoryTest {
    private lateinit var directory: File
    private lateinit var catalog: File
    private lateinit var indexDirectory: File
    private lateinit var repository: BookLibraryRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        directory = File(context.cacheDir, "library-test-${UUID.randomUUID()}").apply { mkdirs() }
        catalog = File(directory, "catalog.json")
        indexDirectory = File(directory, "indexes")
        repository = BookLibraryRepository(catalog, indexDirectory)
    }

    @After
    fun tearDown() {
        directory.deleteRecursively()
    }

    @Test
    fun missingAndMalformedCatalogsRemainDistinctAndMalformedBytesSurvive() {
        assertTrue(repository.readCatalog() is BookCatalogState.Missing)

        val malformed = "{ definitely-not-json"
        catalog.writeText(malformed)
        val result = repository.readCatalog()

        assertTrue(result is BookCatalogState.Failed)
        assertEquals(CatalogFailureKind.INVALID, (result as BookCatalogState.Failed).failure.kind)
        assertEquals(malformed, catalog.readText())

        val truncated = """{"version":$CURRENT_LIBRARY_CATALOG_VERSION}"""
        catalog.writeText(truncated)
        val truncatedResult = repository.readCatalog()
        assertTrue(truncatedResult is BookCatalogState.Failed)
        assertEquals(truncated, catalog.readText())
    }

    @Test
    fun unsupportedCatalogVersionIsRecoverableInsteadOfLoadedAsEmpty() {
        catalog.writeText("""{"version":999,"books":[],"selected":[]}""")

        val result = repository.readCatalog()

        assertTrue(result is BookCatalogState.Failed)
        assertEquals(
            CatalogFailureKind.UNSUPPORTED_VERSION,
            (result as BookCatalogState.Failed).failure.kind,
        )
        assertTrue(catalog.isFile)
    }

    @Test
    fun corruptBookIndexDoesNotPreventOtherCatalogItemsFromLoading() {
        val first = book("first")
        val second = book("second")
        repository.saveIndex(first)
        repository.saveIndex(second)
        repository.saveCatalog(
            BookLibraryState(
                books = listOf(first, second),
                selectedBookIds = linkedSetOf(first.id, second.id),
                folders = emptyList(),
                tags = emptyList(),
            ),
        )
        File(indexDirectory, "${first.id}.json").writeText("not-json")

        val catalogResult = repository.readCatalog() as BookCatalogState.Loaded
        val summaries = catalogResult.library.books

        assertEquals(2, summaries.size)
        assertTrue(summaries.none { it.indexLoaded })
        assertTrue(repository.readIndex(summaries.first { it.id == first.id }) is BookIndexLoadResult.Failed)
        assertTrue(repository.readIndex(summaries.first { it.id == second.id }) is BookIndexLoadResult.Loaded)
    }

    @Test
    fun relativePathsRoundTripAndOlderCatalogsRemainReadable() {
        val book = book("path").copy(kind = LibraryItemKind.MARKDOWN, sourceRelativePath = "notes/campaign.md")
        repository.saveCatalog(BookLibraryState(listOf(book), linkedSetOf(book.id), emptyList(), emptyList()))
        val restored = (repository.readCatalog() as BookCatalogState.Loaded).library.books.single()
        assertEquals(book.sourceRelativePath, restored.sourceRelativePath)
        assertEquals(book.markdownContentVersion, restored.markdownContentVersion)
        val legacy = JSONObject(catalog.readText())
        legacy.getJSONArray("books").getJSONObject(0).remove("sourceRelativePath")
        legacy.getJSONArray("books").getJSONObject(0).remove("markdownContentVersion")
        catalog.writeText(legacy.toString())
        assertNull((repository.readCatalog() as BookCatalogState.Loaded).library.books.single().sourceRelativePath)
        assertEquals(0, (repository.readCatalog() as BookCatalogState.Loaded).library.books.single().markdownContentVersion)
    }

    @Test
    fun legacyAndCustomColorsThatShareRgbKeepTheirIdentityThroughSaveAndReload() {
        val rgb = BookColor.Preset.BLUE.catalogRgb
        val books = listOf(
            book("legacy").copy(color = BookColor.Custom(rgb)),
            book("custom").copy(color = BookColor.Custom(rgb)),
            book("named").copy(color = BookColor.Preset.TEAL),
            book("other").copy(color = BookColor.Custom(0xff123abc.toInt())),
            book("legacy olive").copy(color = BookColor.Preset.OLIVE),
            book("red").copy(color = BookColor.Preset.RED),
            book("legacy custom red").copy(color = BookColor.Custom(BookColor.Preset.RED.catalogRgb)),
        )
        repository.saveCatalog(BookLibraryState(books, linkedSetOf(), emptyList(), emptyList()))
        val json = JSONObject(catalog.readText())
        val items = json.getJSONArray("books")
        items.getJSONObject(0).remove("colorPreset")
        for (i in listOf(3, 4, 6)) items.getJSONObject(i).remove("colorPreset")
        catalog.writeText(json.toString())

        val loaded = (repository.readCatalog() as BookCatalogState.Loaded).library
        val expected = listOf(BookColor.Preset.BLUE) + books.drop(1).map { it.color }
        assertEquals(expected, loaded.books.map { it.color })
        repository.saveCatalog(loaded)
        assertEquals(expected, (repository.readCatalog() as BookCatalogState.Loaded).library.books.map { it.color })
    }

    private fun book(id: String) = BookRecord(
        id = id,
        title = id,
        uri = "content://$id",
        color = BookColor.Custom(0x112233),
        pageCount = 10,
        pdfBookmarks = emptyList(),
    )
}
