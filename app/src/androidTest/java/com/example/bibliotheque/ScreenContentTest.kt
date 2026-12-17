package com.example.bibliotheque

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.example.bibliotheque.data.Book
import com.example.bibliotheque.data.Role
import com.example.bibliotheque.data.local.LoanEntity
import com.example.bibliotheque.data.local.LoanWithBorrower
import com.example.bibliotheque.data.local.ProfileEntity
import com.example.bibliotheque.ui.catalog.BookSortOrder
import com.example.bibliotheque.ui.catalog.CatalogContent
import com.example.bibliotheque.ui.catalog.CatalogState
import com.example.bibliotheque.ui.components.BookCard
import com.example.bibliotheque.ui.loans.LoansContent
import com.example.bibliotheque.ui.profiles.ProfileFormContent
import com.example.bibliotheque.ui.profiles.ProfileFormState
import com.example.bibliotheque.ui.profiles.ProfilesContent
import com.example.bibliotheque.ui.theme.BibliothequeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Tests du contenu des écrans : on donne un état à l'écran et on vérifie ce qui est affiché. */
class ScreenContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun str(@StringRes id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    private val dune = Book("b1", "Dune", "Frank Herbert", "Desc", null, "1965", 412)

    private val day = 86_400_000L

    private fun loan(returned: Boolean, dueDate: Long) = LoanWithBorrower(
        LoanEntity(
            id = 1, profileId = 1, bookId = "b1", title = "Dune", authors = "Frank Herbert",
            thumbnailUrl = null, loanDate = 0L, dueDate = dueDate, returned = returned
        ),
        borrowerName = "Alice"
    )

    // ---------- Catalogue ----------

    @Test
    fun bookCard_showsTitleAndAuthor_andIsClickable() {
        var clicked = false
        composeTestRule.setContent {
            BibliothequeTheme { BookCard(book = dune, onClick = { clicked = true }) }
        }

        composeTestRule.onNodeWithText("Dune").assertExists()
        composeTestRule.onNodeWithText("Frank Herbert").assertExists()
        composeTestRule.onNodeWithText("Dune").performClick()
        assertTrue(clicked)
    }

    @Test
    fun catalog_successState_listsBooks() {
        composeTestRule.setContent {
            BibliothequeTheme {
                CatalogContent("", CatalogState.Success(listOf(dune)), BookSortOrder.TITLE, {}, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText("Dune").assertExists()
    }

    @Test
    fun catalog_errorState_showsMessageAndRetry() {
        var retried = false
        composeTestRule.setContent {
            BibliothequeTheme {
                CatalogContent("", CatalogState.Error, BookSortOrder.TITLE, {}, {}, { retried = true }, {}, {})
            }
        }

        composeTestRule.onNodeWithText(str(R.string.error_network)).assertExists()
        composeTestRule.onNodeWithText(str(R.string.retry)).performClick()
        assertTrue(retried)
    }

    @Test
    fun catalog_emptyResult_showsEmptyMessage() {
        composeTestRule.setContent {
            BibliothequeTheme {
                CatalogContent("zzz", CatalogState.Success(emptyList()), BookSortOrder.TITLE, {}, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText(str(R.string.catalog_empty)).assertExists()
    }

    // ---------- Emprunts ----------

    @Test
    fun loans_activeLoan_showsBorrowerAndReturnButton() {
        var returned = false
        composeTestRule.setContent {
            BibliothequeTheme {
                LoansContent(
                    loans = listOf(loan(returned = false, dueDate = 10 * day)),
                    onReturn = { returned = true },
                    onDelete = {},
                    nowMillis = 1 * day
                )
            }
        }

        composeTestRule.onNodeWithText("Dune").assertExists()
        composeTestRule.onNodeWithText(str(R.string.loan_borrowed_by, "Alice")).assertExists()
        composeTestRule.onNodeWithText(str(R.string.loan_return)).performClick()
        assertTrue(returned)
    }

    @Test
    fun loans_overdueLoan_showsLateLabel() {
        composeTestRule.setContent {
            BibliothequeTheme {
                LoansContent(
                    loans = listOf(loan(returned = false, dueDate = 5 * day)),
                    onReturn = {},
                    onDelete = {},
                    nowMillis = 20 * day
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.loan_overdue)).assertExists()
    }

    @Test
    fun loans_empty_showsEmptyMessage() {
        composeTestRule.setContent {
            BibliothequeTheme { LoansContent(emptyList(), {}, {}) }
        }

        composeTestRule.onNodeWithText(str(R.string.loans_empty)).assertExists()
    }

    // ---------- Profils ----------

    @Test
    fun profiles_showsNameAndRole() {
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfilesContent(
                    profiles = listOf(ProfileEntity(1, "Alice", "12345", null, Role.ADMIN.name)),
                    onAdd = {},
                    onEdit = {},
                    onDelete = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Alice").assertExists()
        composeTestRule.onNodeWithText(str(R.string.role_admin)).assertExists()
    }

    @Test
    fun profiles_editButton_passesProfileId() {
        var editedId = -1
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfilesContent(
                    profiles = listOf(ProfileEntity(7, "Alice", "12345", null, Role.LECTEUR.name)),
                    onAdd = {},
                    onEdit = { editedId = it },
                    onDelete = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription(str(R.string.profile_edit_named, "Alice")).performClick()
        assertEquals(7, editedId)
    }

    @Test
    fun profiles_deleteAsksForConfirmation() {
        var deleted: ProfileEntity? = null
        val alice = ProfileEntity(1, "Alice", "12345", null, Role.LECTEUR.name)
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfilesContent(listOf(alice), onAdd = {}, onEdit = {}, onDelete = { deleted = it })
            }
        }

        composeTestRule.onNodeWithContentDescription(str(R.string.profile_delete_named, "Alice")).performClick()
        composeTestRule.onNodeWithText(str(R.string.profile_delete_title)).assertExists()
        composeTestRule.onNodeWithText(str(R.string.delete)).performClick()

        assertEquals(alice, deleted)
    }

    @Test
    fun profiles_empty_showsEmptyMessage() {
        composeTestRule.setContent {
            BibliothequeTheme { ProfilesContent(emptyList(), {}, {}, {}) }
        }

        composeTestRule.onNodeWithText(str(R.string.profiles_empty)).assertExists()
    }

    // ---------- Formulaire de profil ----------

    @Test
    fun profileForm_saveDisabledWhileNameBlank() {
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfileFormContent(ProfileFormState(), {}, {}, {}, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText(str(R.string.save)).assertIsNotEnabled()
    }

    @Test
    fun profileForm_saveEnabledWhenNameFilled() {
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfileFormContent(ProfileFormState(name = "Léa"), {}, {}, {}, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText(str(R.string.save)).assertIsEnabled()
    }

    @Test
    fun profileForm_showsAllRoles_andReportsSelection() {
        var chosen: Role? = null
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfileFormContent(ProfileFormState(name = "Léa"), {}, {}, { chosen = it }, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText(str(R.string.role_reader)).assertExists()
        composeTestRule.onNodeWithText(str(R.string.role_librarian)).assertExists()
        composeTestRule.onNodeWithText(str(R.string.role_admin)).performClick()
        assertEquals(Role.ADMIN, chosen)
    }

    @Test
    fun profileForm_typingReportsNameChange() {
        var typed = ""
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfileFormContent(ProfileFormState(), { typed = it }, {}, {}, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText(str(R.string.profile_name)).performTextInput("Léa")
        assertEquals("Léa", typed)
    }

    @Test
    fun profileForm_editMode_showsEditTitle() {
        composeTestRule.setContent {
            BibliothequeTheme {
                ProfileFormContent(ProfileFormState(name = "Léa", isEdit = true), {}, {}, {}, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText(str(R.string.profile_edit)).assertExists()
    }
}
