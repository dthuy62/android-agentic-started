package com.example.agenticstarter.feature.home.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.designsystem.theme.adaptiveContentWidth
import com.example.agenticstarter.core.ui.miniapp.MiniApp
import kotlinx.collections.immutable.ImmutableList

@Composable
fun HomeScreen(onOpen: (NavKey) -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    HomeContent(miniApps = viewModel.miniApps, onOpen = onOpen)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeContent(miniApps: ImmutableList<MiniApp>, onOpen: (NavKey) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.home_title)) }) }) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            modifier = Modifier.fillMaxSize().padding(padding).adaptiveContentWidth(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(miniApps, key = { it.title }) { MiniAppTile(it, onClick = { onOpen(it.route) }) }
        }
    }
}

@Composable
private fun MiniAppTile(miniApp: MiniApp, onClick: () -> Unit) {
    val title = stringResource(miniApp.title)
    Surface(onClick = onClick, shape = MaterialTheme.shapes.large, tonalElevation = 2.dp) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // The label below already names the tile, so the icon is decorative.
            Icon(miniApp.icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}
