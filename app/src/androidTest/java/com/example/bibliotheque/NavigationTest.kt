package com.example.bibliotheque

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.platform.app.InstrumentationRegistry
import com.example.bibliotheque.ui.auth.UserSession
import com.example.bibliotheque.ui.navigation.BiblioApp
import com.example.bibliotheque.ui.navigation.Routes
import com.example.bibliotheque.ui.theme.BibliothequeTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Tests de navigation : on vérifie la route courante du NavController après chaque action. */
class NavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    private fun str(@StringRes id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    @Before
    fun setUp() {
        // S'assurer qu'on est connecté en Admin pour afficher tous les onglets dans le test
        UserSession.loginAsAdmin("Admin")

        composeTestRule.setContent {
            BibliothequeTheme {
                navController = TestNavHostController(LocalContext.current).apply {
                    navigatorProvider.addNavigator(ComposeNavigator())
                }
                BiblioApp(WindowWidthSizeClass.Compact, navController)
            }
        }
    }

    private fun assertRoute(expected: String) {
        assertEquals(expected, navController.currentBackStackEntry?.destination?.route)
    }

    @Test
    fun startDestination_isCatalog() {
        assertRoute(Routes.CATALOG)
    }

    @Test
    fun clickLoansTab_navigatesToLoans() {
        composeTestRule.onNodeWithText(str(R.string.nav_loans)).performClick()

        composeTestRule.waitForIdle()
        assertRoute(Routes.LOANS)
    }

    @Test
    fun clickProfilesTab_navigatesToProfiles() {
        composeTestRule.onNodeWithText(str(R.string.nav_profiles)).performClick()

        composeTestRule.waitForIdle()
        assertRoute(Routes.PROFILES)
    }

    @Test
    fun addProfileButton_opensForm_andBackReturnsToProfiles() {
        composeTestRule.onNodeWithText(str(R.string.nav_profiles)).performClick()
        composeTestRule.onNodeWithContentDescription(str(R.string.profile_add)).performClick()

        composeTestRule.waitForIdle()
        assertRoute(Routes.PROFILE_FORM)

        composeTestRule.onNodeWithContentDescription(str(R.string.back)).performClick()

        composeTestRule.waitForIdle()
        assertRoute(Routes.PROFILES)
    }

    @Test
    fun bottomBar_isHiddenOnFormScreen() {
        composeTestRule.onNodeWithText(str(R.string.nav_profiles)).performClick()
        composeTestRule.onNodeWithContentDescription(str(R.string.profile_add)).performClick()

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(str(R.string.nav_loans)).assertDoesNotExist()
    }
}
