package com.lehman.bookshelf.ui.view.component

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun BookCover(url: String?, title: String) {
    AsyncImage(
        model = url,
        contentDescription = "Cover of $title",
        contentScale = ContentScale.Crop,
        modifier = Modifier.width(64.dp).height(96.dp)
    )
}