package com.example.bibliotheque

import com.example.bibliotheque.ui.catalog.CatalogState
import com.example.bibliotheque.ui.catalog.CatalogViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CatalogViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun init_loadsFullCatalog() {
        val repo = FakeBooksRepository()
        val vm = CatalogViewModel(repo)

        val state = vm.state.value
        assertTrue(state is CatalogState.Success)
        assertEquals(2, (state as CatalogState.Success).books.size)
        assertEquals("", repo.lastQuery)
    }

    @Test
    fun blankQuery_loadsFullCatalog() {
        val repo = FakeBooksRepository()
        val vm = CatalogViewModel(repo)

        vm.onQueryChange("   ")
        vm.search()

        assertEquals("", repo.lastQuery)
    }

    @Test
    fun networkFailure_producesErrorState() {
        val vm = CatalogViewModel(FakeBooksRepository(fail = true))

        assertEquals(CatalogState.Error, vm.state.value)
    }

    @Test
    fun search_usesTrimmedQuery() {
        val repo = FakeBooksRepository()
        val vm = CatalogViewModel(repo)

        vm.onQueryChange("  asimov ")
        vm.search()

        assertEquals("asimov", repo.lastQuery)
        assertTrue(vm.state.value is CatalogState.Success)
    }

    @Test
    fun blankQuery_fallsBackToDefaultCatalog() {
        val repo = FakeBooksRepository()
        val vm = CatalogViewModel(repo)

        vm.onQueryChange("   ")
        vm.search()

        assertEquals("", repo.lastQuery)
    }

    @Test
    fun retryAfterFailure_recovers() {
        val repo = FakeBooksRepository(fail = true)
        val vm = CatalogViewModel(repo)
        assertEquals(CatalogState.Error, vm.state.value)

        repo.fail = false
        vm.search()

        assertTrue(vm.state.value is CatalogState.Success)
    }
}
