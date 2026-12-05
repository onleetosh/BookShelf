package com.lehman.bookshelf.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lehman.bookshelf.model.repository.BookRepository
import com.lehman.bookshelf.ui.viewmodel.shelf.ViewModelCatalog
import com.lehman.bookshelf.ui.viewmodel.search.ViewModelBrowse

class SyncViewModelFactory(private val repo: BookRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModelFactory = when {
            modelClass.isAssignableFrom(ViewModelBrowse::class.java) -> ViewModelBrowse(repo)
            modelClass.isAssignableFrom(ViewModelCatalog::class.java) -> ViewModelCatalog(repo)
            else -> throw IllegalArgumentException("Unknow ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return viewModelFactory as T
    }
}