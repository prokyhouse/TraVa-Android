package com.prokodev.trava.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prokodev.trava.R
import com.prokodev.trava.core.UiError
import com.prokodev.trava.ui.theme.Space

@Composable
fun ErrorState(error: UiError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageState(painterResource(R.drawable.ic_cloud_off), stringResource(error.message), modifier) {
        Button(onClick = onRetry) {
            Icon(Icons.Filled.Refresh, null, Modifier.size(18.dp))
            Spacer(Modifier.width(Space.small))
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
fun MessageState(
    icon: Painter, title: String, modifier: Modifier = Modifier,
    message: String? = null, action: (@Composable () -> Unit)? = null,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val content = if (constraints.hasBoundedHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier
        Column(
            content.padding(Space.section), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.small),
        ) {
            Icon(icon, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            if (message != null) Text(message, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            action?.invoke()
        }
    }
}

@Composable
internal fun LoadingState(modifier: Modifier = Modifier) {
    val label = stringResource(R.string.design_loading)
    Box(modifier.padding(Space.section), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(32.dp).semantics { contentDescription = label })
    }
}

@Composable
fun LoadMoreFooter(failed: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    if (failed) {
        InlineRetry(stringResource(R.string.error_load_more), onRetry, modifier)
    } else LoadingState(modifier.fillMaxWidth())
}

@Composable
internal fun InlineRetry(label: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = catalogMargin(), vertical = Space.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center)
        TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}
