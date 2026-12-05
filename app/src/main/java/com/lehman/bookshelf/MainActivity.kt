package com.lehman.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.lehman.bookshelf.model.data.db.BookDatabase
import com.lehman.bookshelf.model.network.api.ApiService
import com.lehman.bookshelf.model.repository.DefaultRepository
import com.lehman.bookshelf.ui.navigation.AppNavSystem
import com.lehman.bookshelf.ui.theme.BookShelfTheme
import com.lehman.bookshelf.ui.viewmodel.SyncViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModelFactory: ViewModelProvider.Factory by lazy {
        val db = BookDatabase.getDatabase(applicationContext)
        val repo = DefaultRepository(api = ApiService.clientApp(), dao = db.bookDao())
        SyncViewModelFactory(repo)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BookShelfTheme {
                AppNavSystem(viewModelFactory = viewModelFactory)
            }
        }
    }
}