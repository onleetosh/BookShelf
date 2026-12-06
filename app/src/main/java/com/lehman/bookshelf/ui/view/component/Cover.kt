package com.lehman.bookshelf.ui.view.component

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.lehman.bookshelf.R

@Composable
fun BookCover(url: String?, title: String) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    val errorPainter = ColorPainter(MaterialTheme.colorScheme.errorContainer)
    AsyncImage(
        model = url,
        contentDescription = stringResource(R.string.cover, title),
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        error = errorPainter,
        fallback = placeholder,
        modifier = Modifier.width(64.dp).height(96.dp)
    )
}