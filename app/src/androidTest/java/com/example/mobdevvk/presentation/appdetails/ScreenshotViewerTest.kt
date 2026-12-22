package com.example.mobdevvk.presentation.appdetails

import android.graphics.Bitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobdevvk.presentation.common.previewAppDetails
import com.example.mobdevvk.presentation.theme.MobDevVKTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class ScreenshotViewerTest {
    @get:Rule
    val compose = createComposeRule()

    private val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir

    private fun image(width: Int, height: Int): String {
        val file = File(cache, "test-$width-$height.png")
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.BLUE)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file.absolutePath
    }

    private fun showCard(vararg urls: String) {
        compose.setContent {
            MobDevVKTheme {
                AppDetailsContent(
                    appDetails = previewAppDetails.copy(iconUrl = "", screenshotUrlList = urls.toList()),
                    similarApps = emptyList(),
                    showcaseApps = emptyList(),
                    descriptionCollapsed = false,
                    installState = InstallState.NotInstalled,
                    isInWishlist = false,
                    onBackClick = {},
                    onWishlistClick = {},
                    onShareClick = {},
                    onInstallClick = {},
                    onReadMoreClick = {},
                    onDeveloperClick = {},
                    onSimilarAppDownloadClick = {},
                    onShowcaseAppClick = {},
                )
            }
        }
    }

    @Test
    fun emptyCardOmitsScreenshots() {
        showCard()
        compose.onNodeWithText("Скриншоты").assertDoesNotExist()
        compose.onNodeWithText("Описание приложения").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun singleImageDisablesBothDirectionsAndCloses() {
        showCard(image(80, 160))
        compose.onNodeWithContentDescription("Снимок 1").performScrollTo().performClick()
        compose.onNodeWithText("1 из 1").assertIsDisplayed()
        compose.onNodeWithText("Предыдущий").assertIsNotEnabled()
        compose.onNodeWithText("Следующий").assertIsNotEnabled()
        assertImageAspectRatio(1, 0.5f)
        compose.onNodeWithText("Закрыть").performClick()
        compose.onNode(isDialog()).assertDoesNotExist()
        compose.onNodeWithContentDescription("Снимок 1").assertIsDisplayed()
    }

    @Test
    fun opensTappedPageNavigatesWithinBoundsAndReturnsToCard() {
        showCard(image(80, 160), image(160, 80), File(cache, "missing.png").absolutePath)
        compose.onNodeWithContentDescription("Снимок 1").performScrollTo().performTouchInput { swipeLeft() }
        compose.onNodeWithContentDescription("Снимок 2").performClick()
        compose.onNodeWithText("2 из 3").assertIsDisplayed()
        assertImageAspectRatio(2, 2f)
        compose.onNodeWithText("Предыдущий").performClick()
        compose.onNodeWithText("1 из 3").assertIsDisplayed()
        compose.onNodeWithText("Предыдущий").assertIsNotEnabled()
        compose.onNodeWithText("Следующий").performClick().performClick()
        compose.onNodeWithText("3 из 3").assertIsDisplayed()
        compose.onNodeWithText("Следующий").assertIsNotEnabled()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Не удалось загрузить снимок").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Не удалось загрузить снимок").assertIsDisplayed()
        compose.onNodeWithText("Закрыть").assertIsEnabled()
        compose.onNodeWithText("Предыдущий").performClick()
        assertImageAspectRatio(2, 2f)
        compose.onNodeWithText("Следующий").performClick()
        pressBack()
        compose.onNode(isDialog()).assertDoesNotExist()
        compose.onNodeWithContentDescription("Снимок 2").assertIsDisplayed()
    }

    private fun assertImageAspectRatio(number: Int, expected: Float) {
        val image = hasContentDescription("Снимок $number") and hasAnyAncestor(isDialog())
        compose.waitUntil(5_000) { compose.onAllNodes(image).fetchSemanticsNodes().isNotEmpty() }
        val pixels = compose.onNode(image).assertIsDisplayed().captureToImage().toPixelMap()
        // Measure the solid blue fixture along both axes, excluding the black margins.
        val width = (0 until pixels.width).count { pixels[it, pixels.height / 2].blue > 0.8f }
        val height = (0 until pixels.height).count { pixels[pixels.width / 2, it].blue > 0.8f }
        assertEquals(expected, width.toFloat() / height, 0.02f)
    }
}
