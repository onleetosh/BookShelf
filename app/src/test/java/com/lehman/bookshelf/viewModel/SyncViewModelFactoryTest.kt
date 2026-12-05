package com.lehman.bookshelf.viewModel

import androidx.lifecycle.ViewModel
import com.lehman.bookshelf.repository.FakeRepository
import com.lehman.bookshelf.ui.viewmodel.SyncViewModelFactory
import com.lehman.bookshelf.ui.viewmodel.search.UiStateBrowse
import com.lehman.bookshelf.ui.viewmodel.search.ViewModelBrowse
import com.lehman.bookshelf.ui.viewmodel.shelf.ViewModelCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncViewModelFactoryTest {
    private class ViewModelInvalid : ViewModel()
    private val factory = SyncViewModelFactory(FakeRepository())

    @Test
    fun createsViewModelBrowse() {
        val vm = factory.create(ViewModelBrowse::class.java)
        assertEquals(UiStateBrowse.Idle, vm.uiState.value)
    }

    @Test
    fun createsViewModelCatalog() {
        val vm = factory.create(ViewModelCatalog::class.java)
        assertTrue(vm.bookList.value.isEmpty())
    }

    @Test
    fun checkViewModelInvalid() {
        assertThrows(IllegalArgumentException::class.java) {
            factory.create(ViewModelInvalid::class.java)
        }
    }
}