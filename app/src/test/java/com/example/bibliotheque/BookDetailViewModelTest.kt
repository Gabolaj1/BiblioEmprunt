package com.example.bibliotheque

import androidx.lifecycle.SavedStateHandle
import com.example.bibliotheque.ui.detail.BookDetailViewModel
import com.example.bibliotheque.ui.detail.BookState
import com.example.bibliotheque.ui.detail.BorrowEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BookDetailViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private fun viewModel(
        books: FakeBooksRepository = FakeBooksRepository(),
        loans: FakeLoanRepository = FakeLoanRepository()
    ) = BookDetailViewModel(
        SavedStateHandle(mapOf("bookId" to "b1")),
        books,
        loans,
        FakeProfileRepository()
    )

    @Test
    fun init_loadsBookFromArgument() {
        val vm = viewModel()

        val state = vm.bookState.value
        assertTrue(state is BookState.Success)
        assertEquals("Dune", (state as BookState.Success).book.title)
    }

    @Test
    fun loadFailure_producesErrorState() {
        val vm = viewModel(books = FakeBooksRepository(fail = true))

        assertEquals(BookState.Error, vm.bookState.value)
    }

    @Test
    fun borrow_createsLoanAndEmitsSuccess() {
        val loans = FakeLoanRepository()
        val vm = viewModel(loans = loans)

        vm.borrow(profileId = 1)

        assertEquals(BorrowEvent.SUCCESS, vm.borrowEvent.value)
        assertEquals(1, loans.loans.value.size)
        assertEquals("b1", loans.loans.value.single().bookId)
    }

    @Test
    fun borrow_whenAlreadyBorrowed_isRefused() {
        val loans = FakeLoanRepository()
        val vm = viewModel(loans = loans)
        vm.borrow(profileId = 1)
        vm.consumeEvent()

        vm.borrow(profileId = 2)

        assertEquals(BorrowEvent.ALREADY_BORROWED, vm.borrowEvent.value)
        assertEquals(1, loans.loans.value.size)
    }

    @Test
    fun consumeEvent_clearsEvent() {
        val vm = viewModel()
        vm.borrow(profileId = 1)

        vm.consumeEvent()

        assertNull(vm.borrowEvent.value)
    }

    @Test
    fun isBorrowed_followsLoanState() = runTest {
        val loans = FakeLoanRepository()
        val vm = viewModel(loans = loans)

        vm.borrow(profileId = 1)

        assertTrue(vm.isBorrowed.first { it })
    }
}
