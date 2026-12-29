package com.kalata.groceries.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.kalata.groceries.KalataApplication
import com.kalata.groceries.MainActivity
import com.kalata.groceries.di.AppContainer
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Never calls Beeceptor, so test runs do not use up its daily limit. */
class OfflineKalataApplication : KalataApplication() {
    override val container by lazy { AppContainer(this, baseUrl = "") }
}

/** Drives the real activity from the list to the details and back, on the bundled mock JSON. */
@RunWith(RobolectricTestRunner::class)
@Config(application = OfflineKalataApplication::class, sdk = [35], qualifiers = "w393dp-h852dp-xhdpi")
class NavigationTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun `list opens details and basket count follows`() {
        waitForText("Ripe Bananas")
        compose.onNodeWithText("Ripe Bananas").performClick()

        waitForText("About this product")
        compose.onNodeWithContentDescription("Increase quantity").performClick()
        compose.onNodeWithText("$4.80").assertIsDisplayed()
        compose.onNodeWithText("Add to basket").performClick()

        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Fill your basket")
        compose.onNodeWithContentDescription("2 items in basket").assertIsDisplayed()
    }

    @Test
    fun `clearing a category filter returns to the top of the list`() {
        waitForText("Ripe Bananas")
        compose.onNodeWithText("Vegetables").performClick()
        waitForText("Vine Tomatoes")
        compose.onNodeWithText("All").performClick()
        waitForText("Ripe Bananas")
        compose.onNodeWithText("Ripe Bananas").assertIsDisplayed()
    }

    private fun waitForText(text: String) = compose.waitUntil(timeoutMillis = 10_000) {
        compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
}
