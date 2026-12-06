package com.lehman.bookshelf.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lehman.bookshelf.R
import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.ui.view.component.BookCover
import com.lehman.bookshelf.ui.viewmodel.shelf.ViewModelCatalog

@Composable
fun CatalogView(viewModel: ViewModelCatalog, modifier: Modifier = Modifier) {
    val catalog by viewModel.bookList.collectAsStateWithLifecycle()

    if (catalog.isEmpty()) {
        CenteredMessage(stringResource(R.string.center_msg_emp))
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(catalog, key = { it.id }) { book ->
            CatalogCard(
                book = book,
                onToggleRead = { isCompleted ->
                    viewModel.setCompleted(book, isCompleted)
                },
                onDelete = { viewModel.deleteBook(book) }
            )
        }
    }
}

@Composable
private fun CatalogCard(book: Book, onToggleRead: (Boolean) -> Unit, onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(book.coverUrl, book.title)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                BookDetails(book)
                ToggleStatus(isCompleted = book.isCompleted, onToggleRead = onToggleRead)
            }
            RemoveBook(title = book.title, onDelete = onDelete)
        }
    }
}
@Composable
private fun BookDetails(book: Book) {
    Text(
        text = book.title,
        style = MaterialTheme.typography.titleMedium,
        fontSize = 22.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    Text(
        text = book.author,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 20.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
@Composable
private fun ToggleStatus(isCompleted: Boolean, onToggleRead: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Switch(checked = isCompleted, onCheckedChange = onToggleRead)
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(if (isCompleted) R.string.status_done else R.string.status_reading),
            fontSize = 20.sp,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
@Composable
private fun RemoveBook(title: String, onDelete:() -> Unit) {
    IconButton(onClick = onDelete) {
        Icon(Icons.Filled.Delete,
            contentDescription = stringResource(R.string.remove_book_desc, title)
        )
    }
}
