package com.example.bibliotheque

import androidx.lifecycle.SavedStateHandle
import com.example.bibliotheque.data.Role
import com.example.bibliotheque.data.local.ProfileEntity
import com.example.bibliotheque.ui.profiles.ProfileFormViewModel
import com.example.bibliotheque.ui.profiles.ProfilesViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelsTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val zoe = ProfileEntity(1, "Zoé", "12345", null, Role.LECTEUR.name)
    private val alice = ProfileEntity(2, "Alice", "12345", "file:///photo.jpg", Role.ADMIN.name)

    // ---------- Liste + suppression (Read / Delete) ----------

    @Test
    fun profiles_areSortedByName() = runTest {
        val vm = ProfilesViewModel(FakeProfileRepository(listOf(zoe, alice)))

        val list = vm.profiles.first { it.isNotEmpty() }

        assertEquals(listOf("Alice", "Zoé"), list.map { it.name })
    }

    @Test
    fun delete_removesProfile() = runTest {
        val repo = FakeProfileRepository(listOf(zoe, alice))
        val vm = ProfilesViewModel(repo)

        vm.delete(zoe)

        val list = vm.profiles.first { it.size == 1 }
        assertEquals("Alice", list.single().name)
    }

    // ---------- Formulaire (Create / Update) ----------

    @Test
    fun create_insertsTrimmedProfileAndMarksSaved() {
        val repo = FakeProfileRepository()
        val vm = ProfileFormViewModel(SavedStateHandle(mapOf("profileId" to 0)), repo)

        vm.onNameChange("  Léa ")
        vm.onRoleChange(Role.BIBLIOTHECAIRE)
        vm.onPhotoChange("file:///lea.jpg")
        vm.save()

        val saved = repo.items.value.single()
        assertEquals("Léa", saved.name)
        assertEquals(Role.BIBLIOTHECAIRE.name, saved.role)
        assertEquals("file:///lea.jpg", saved.photoUri)
        assertTrue(vm.state.value.saved)
    }

    @Test
    fun create_withBlankName_doesNothing() {
        val repo = FakeProfileRepository()
        val vm = ProfileFormViewModel(SavedStateHandle(mapOf("profileId" to 0)), repo)

        vm.onNameChange("   ")
        vm.save()

        assertTrue(repo.items.value.isEmpty())
        assertFalse(vm.state.value.saved)
        assertFalse(vm.state.value.isValid)
    }

    @Test
    fun edit_loadsExistingProfileThenUpdatesIt() {
        val repo = FakeProfileRepository(listOf(zoe, alice))
        val vm = ProfileFormViewModel(SavedStateHandle(mapOf("profileId" to 2)), repo)

        // Les champs sont préremplis.
        assertTrue(vm.state.value.isEdit)
        assertEquals("Alice", vm.state.value.name)
        assertEquals(Role.ADMIN, vm.state.value.role)
        assertEquals("file:///photo.jpg", vm.state.value.photoUri)

        vm.onNameChange("Alice B.")
        vm.onPhotoChange(null)
        vm.save()

        assertEquals(2, repo.items.value.size)
        val updated = repo.items.value.first { it.id == 2 }
        assertEquals("Alice B.", updated.name)
        assertEquals(null, updated.photoUri)
    }
}
