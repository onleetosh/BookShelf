package com.lehman.bookshelf.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.lehman.bookshelf.R
import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.ui.view.component.BookCover
import com.lehman.bookshelf.ui.viewmodel.search.UiStateBrowse
import com.lehman.bookshelf.ui.viewmodel.search.ViewModelBrowse

@Composable
fun BrowseView(
    viewModel: ViewModelBrowse,
    modifier: Modifier = Modifier
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedIds by viewModel.bookIds.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val onQueryChange = viewModel::onQueryChange
    val onSearch = {
        focusManager.clearFocus()
        viewModel.lookup()
    }
    Column(modifier = modifier.fillMaxSize()) {
        BrowseField(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = onSearch
        )
        BrowseStateContent(
            state = uiState,
            savedIds = savedIds,
            onAdd = viewModel::addBook,
            onLoadMore = viewModel::loadMore,
            onRetry = viewModel::retry
        )
    }
}

@Composable
private fun BrowseStateContent(
    state: UiStateBrowse,
    savedIds: Set<String>,
    onAdd: (Book) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    when (val state = state) {
        UiStateBrowse.Idle -> CenteredMessage(stringResource(R.string.center_msg_idle))
        UiStateBrowse.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is UiStateBrowse.Success -> if (state.catalog.isEmpty()) {
            CenteredMessage(stringResource(R.string.center_msg_res))
        } else {
            BrowseResults(
                state = state,
                savedIds = savedIds,
                onAdd = onAdd,
                onLoadMore = onLoadMore,
            )
        }
        is UiStateBrowse.Error -> ErrorBanner(state.msg, onRetry = onRetry)
    }
}

@Composable
private fun BrowseResults(
    state: UiStateBrowse.Success,
    savedIds: Set<String>,
    onAdd: (Book) -> Unit,
    onLoadMore: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = pluralStringResource(
                id= R.plurals.result_count,
                count = state.count,
                1,
                state.catalog.size,
                state.count),
            fontSize = 22.sp,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = state.catalog, key = { it.id }) { book ->
                BrowseResultsCard(book, isSaved = book.id in savedIds, onAdd = { onAdd(book) })
            }
            if (state.canLoadMore || state.isLoadingMore || state.loadMoreError != null) {
                item(key = "load_more") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (state.isLoadingMore) {
                            CircularProgressIndicator()
                        } else {
                            state.loadMoreError?.let {
                                Text(it,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Button(onClick = onLoadMore) {
                                Text(
                                    if (state.loadMoreError == null) stringResource(R.string.load_more)
                                    else stringResource(R.string.retry)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowseResultsCard(book: Book, isSaved: Boolean, onAdd: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            BookCover(book.coverUrl, book.title)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 22.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                if (isSaved) {
                    FilledTonalButton(onClick = {}, enabled = false) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.save_to), fontSize = 15.sp)
                    }
                } else {
                    Button(onClick = onAdd) { Text(stringResource(R.string.add_to), fontSize = 15.sp) }
                }
            }
        }
    }
}

@Composable
private fun BrowseField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(stringResource(R.string.search_prompt), fontSize = 20.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        trailingIcon = {
            IconButton(onClick = onSearch) {
                Icon(Icons.Filled.Search,
                    contentDescription = stringResource(R.string.search_icon)
                )
            }
        },
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    )
}
@Composable
fun CenteredMessage(msg: String) {
    Box(
        Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            msg,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorBanner(msg: String, onRetry: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(msg, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    }
}
