package com.prokodev.trava.feature.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prokodev.trava.BuildConfig
import com.prokodev.trava.R
import com.prokodev.trava.ui.components.MetadataGroup
import com.prokodev.trava.ui.components.TravaAppBar
import com.prokodev.trava.ui.components.catalogMargin
import com.prokodev.trava.ui.theme.Space
import com.prokodev.trava.ui.theme.TraVaTheme

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(topBar = { TravaAppBar(stringResource(R.string.action_about), onBack) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = catalogMargin(), vertical = Space.section),
                verticalArrangement = Arrangement.spacedBy(Space.margin),
            ) {
                Image(painterResource(R.drawable.logo_circle), null, Modifier.size(80.dp))
                Column(verticalArrangement = Arrangement.spacedBy(Space.tight)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                    MetadataGroup(stringResource(R.string.about_version, BuildConfig.VERSION_NAME))
                }
                Text(stringResource(R.string.about_description), style = MaterialTheme.typography.bodyLarge)
                Surface(shape = MaterialTheme.shapes.medium, color = Color.White) {
                    Image(painterResource(R.drawable.powered_tmdb), stringResource(R.string.about_tmdb),
                        Modifier.padding(Space.item).width(132.dp).aspectRatio(408f / 161f))
                }
                MetadataGroup(stringResource(R.string.about_tmdb_attribution))
            }
        }
    }
}

@Preview(name = "About · 200%", locale = "ru", widthDp = 360, heightDp = 720, fontScale = 2f)
@Composable
private fun AboutPreview() {
    TraVaTheme { AboutScreen {} }
}

