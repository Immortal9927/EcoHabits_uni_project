package com.ecohabits.ui.screens.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.R
import com.ecohabits.domain.model.Category
import com.ecohabits.ui.components.CategoryCard
import com.ecohabits.ui.components.EcoBottomBar
import com.ecohabits.ui.components.EcoTopBar
import com.ecohabits.ui.components.LoadingScreen
import com.ecohabits.ui.components.SectionHeader
import com.ecohabits.ui.navigation.Routes

@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onOpenCategory: (Category) -> Unit,
    onCreateCustom: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { EcoTopBar(title = stringResource(R.string.catalog_title)) },
        bottomBar = {
            EcoBottomBar(currentRoute = Routes.DISCOVER, onNavigate = onNavigate)
        }
    ) { padding ->
        val uiState = state
        if (uiState == null) {
            LoadingScreen(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.catalog_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(onClick = onCreateCustom) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.catalog_create_custom))
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.catalog_categories),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(uiState.categories, key = { it.category.name }) { overview ->
                CategoryCard(
                    category = overview.category,
                    total = overview.total,
                    completed = overview.completed,
                    active = overview.active,
                    available = overview.available,
                    onClick = { onOpenCategory(overview.category) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
