package com.prokodev.trava.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.prokodev.trava.R
import com.prokodev.trava.domain.MediaType

@Composable
fun mediaTypeLabel(type: MediaType): String =
    stringResource(if (type == MediaType.MOVIE) R.string.media_movie else R.string.media_tv)
