package com.example.mobdevvk.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class StringListConverterTest {

    private val converter = StringListConverter()

    @Test
    fun roundTrip_keepsListAndOrder() {
        val urls = listOf("https://example.com/b.png", "https://example.com/a.png")

        assertEquals(urls, converter.toList(converter.fromList(urls)))
    }

    @Test
    fun roundTrip_emptyList() {
        assertEquals(emptyList<String>(), converter.toList(converter.fromList(emptyList())))
    }

    @Test
    fun roundTrip_specialCharacters() {
        val values = listOf("a,b", "\"quoted\"", "кириллица", "")

        assertEquals(values, converter.toList(converter.fromList(values)))
    }
}
