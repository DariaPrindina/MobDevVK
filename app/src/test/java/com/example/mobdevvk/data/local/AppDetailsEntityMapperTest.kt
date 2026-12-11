package com.example.mobdevvk.data.local

import com.example.mobdevvk.domain.AppDetails
import com.example.mobdevvk.domain.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDetailsEntityMapperTest {

    private val mapper = AppDetailsEntityMapper()

    private val details = AppDetails(
        id = "id-1",
        name = "QuickNote",
        developer = "QuickSoft Inc.",
        category = Category.PRODUCTIVITY,
        ageRating = 3,
        size = 8.2f,
        iconUrl = "https://example.com/icon.png",
        screenshotUrlList = listOf("https://example.com/1.png", "https://example.com/2.png"),
        description = "Notes app",
        isInWishlist = true,
    )

    @Test
    fun toEntity_mapsAllFields() {
        val entity = mapper.toEntity(details)

        assertEquals("id-1", entity.id)
        assertEquals("QuickNote", entity.name)
        assertEquals("QuickSoft Inc.", entity.developer)
        assertEquals("PRODUCTIVITY", entity.category)
        assertEquals(3, entity.ageRating)
        assertEquals(8.2f, entity.size, 0.0001f)
        assertEquals("https://example.com/icon.png", entity.iconUrl)
        assertEquals(details.screenshotUrlList, entity.screenshotUrlList)
        assertEquals("Notes app", entity.description)
        assertTrue(entity.isInWishlist)
    }

    @Test
    fun toDomain_mapsAllFields() {
        val entity = AppDetailsEntity(
            id = "id-2",
            name = "Pixtrix",
            developer = "Pix Labs",
            category = "PHOTO_VIDEO",
            ageRating = 12,
            size = 42.5f,
            iconUrl = "https://example.com/p.png",
            screenshotUrlList = listOf("a", "b"),
            description = "Photo editor",
            isInWishlist = false,
        )

        val result = mapper.toDomain(entity)

        assertEquals("id-2", result.id)
        assertEquals("Pixtrix", result.name)
        assertEquals("Pix Labs", result.developer)
        assertEquals(Category.PHOTO_VIDEO, result.category)
        assertEquals(12, result.ageRating)
        assertEquals(42.5f, result.size, 0.0001f)
        assertEquals("https://example.com/p.png", result.iconUrl)
        assertEquals(listOf("a", "b"), result.screenshotUrlList)
        assertEquals("Photo editor", result.description)
        assertFalse(result.isInWishlist)
    }

    @Test
    fun roundTrip_keepsDetailsUnchanged() {
        assertEquals(details, mapper.toDomain(mapper.toEntity(details)))
    }

    @Test
    fun roundTrip_everyCategory() {
        Category.entries.forEach { category ->
            val restored = mapper.toDomain(mapper.toEntity(details.copy(category = category)))

            assertEquals(category, restored.category)
        }
    }

    @Test
    fun toDomain_unknownCategory_mapsToOther() {
        val entity = mapper.toEntity(details).copy(category = "REMOVED_CATEGORY")

        assertEquals(Category.OTHER, mapper.toDomain(entity).category)
    }

    @Test
    fun wishlistFlag_survivesRoundTrip() {
        listOf(true, false).forEach { flag ->
            val restored = mapper.toDomain(mapper.toEntity(details.copy(isInWishlist = flag)))

            assertEquals(flag, restored.isInWishlist)
        }
    }
}
