package com.example.mobdevvk.data

import com.example.mobdevvk.data.local.AppDetailsEntityMapper
import com.example.mobdevvk.domain.AppDetails
import com.example.mobdevvk.domain.Category
import com.example.mobdevvk.testutil.FakeAppApi
import com.example.mobdevvk.testutil.FakeAppDetailsDao
import com.example.mobdevvk.testutil.appDetailsDto
import com.example.mobdevvk.testutil.assertFailsWith
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AppDetailsRepositoryImplTest {

    private val api = FakeAppApi()
    private val dao = FakeAppDetailsDao()
    private val repository = AppDetailsRepositoryImpl(api, dao, AppMapper(), AppDetailsEntityMapper())

    @Test
    fun loadAppDetails_savesMappedDetailsToDb() = runTest {
        api.details = mapOf("a" to appDetailsDto("a", developer = "Dev", category = "Музыка", size = 5.5))

        repository.loadAppDetails("a")

        val entity = dao.entities.value.getValue("a")
        assertEquals("Dev", entity.developer)
        assertEquals("MUSIC", entity.category)
        assertEquals(5.5f, entity.size, 0.0001f)
        assertFalse(entity.isInWishlist)
    }

    @Test
    fun loadAppDetails_keepsWishlistStatus() = runTest {
        api.details = mapOf("a" to appDetailsDto("a", name = "Old"))
        repository.loadAppDetails("a")
        repository.toggleWishlist("a")

        api.details = mapOf("a" to appDetailsDto("a", name = "New"))
        repository.loadAppDetails("a")

        val entity = dao.entities.value.getValue("a")
        assertEquals("New", entity.name)
        assertTrue(entity.isInWishlist)
    }

    @Test
    fun loadAppDetails_apiError_propagatesAndSavesNothing() = runTest {
        api.error = IOException("no network")

        assertFailsWith<IOException> { repository.loadAppDetails("a") }

        assertTrue(dao.entities.value.isEmpty())
    }

    @Test
    fun observeAppDetails_emitsDomainModel() = runTest {
        api.details = mapOf("a" to appDetailsDto("a", developer = "Dev", category = "Игры"))
        repository.loadAppDetails("a")

        val details = repository.observeAppDetails("a").first()

        assertEquals("a", details.id)
        assertEquals("Dev", details.developer)
        assertEquals(Category.GAME, details.category)
    }

    @Test
    fun observeAppDetails_emitsUpdatesAfterToggle() = runTest {
        api.details = mapOf("a" to appDetailsDto("a"))
        repository.loadAppDetails("a")
        val emitted = mutableListOf<AppDetails>()
        repository.observeAppDetails("a")
            .onEach { emitted += it }
            .launchIn(backgroundScope)
        testScheduler.runCurrent()

        repository.toggleWishlist("a")
        testScheduler.runCurrent()
        repository.toggleWishlist("a")
        testScheduler.runCurrent()

        assertEquals(listOf(false, true, false), emitted.map { it.isInWishlist })
    }

    @Test
    fun observeAppDetails_waitsUntilDetailsAreSaved() = runTest(UnconfinedTestDispatcher()) {
        api.details = mapOf("a" to appDetailsDto("a"))
        val emitted = mutableListOf<AppDetails>()
        repository.observeAppDetails("a").onEach { emitted += it }.launchIn(backgroundScope)

        assertTrue(emitted.isEmpty())

        repository.loadAppDetails("a")

        assertEquals(listOf("a"), emitted.map { it.id })
    }

    @Test
    fun toggleWishlist_flipsStatus() = runTest {
        api.details = mapOf("a" to appDetailsDto("a"))
        repository.loadAppDetails("a")

        repository.toggleWishlist("a")
        assertTrue(dao.entities.value.getValue("a").isInWishlist)

        repository.toggleWishlist("a")
        assertFalse(dao.entities.value.getValue("a").isInWishlist)
    }

    @Test
    fun toggleWishlist_unknownId_doesNothing() = runTest {
        repository.toggleWishlist("missing")

        assertTrue(dao.entities.value.isEmpty())
    }

    @Test
    fun toggleWishlist_changesOnlyGivenApp() = runTest {
        api.details = mapOf("a" to appDetailsDto("a"), "b" to appDetailsDto("b"))
        repository.loadAppDetails("a")
        repository.loadAppDetails("b")

        repository.toggleWishlist("b")

        assertFalse(dao.entities.value.getValue("a").isInWishlist)
        assertTrue(dao.entities.value.getValue("b").isInWishlist)
    }
}
