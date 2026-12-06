package com.lehman.bookshelf.ui.view.component

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.lehman.bookshelf.R

@Composable
fun BookCover(url: String?, title: String) {
    AsyncImage(
        model = url,
        contentDescription = stringResource(R.string.cover, title),
        contentScale = ContentScale.Crop,
        modifier = Modifier.width(64.dp).height(96.dp)
    )
}