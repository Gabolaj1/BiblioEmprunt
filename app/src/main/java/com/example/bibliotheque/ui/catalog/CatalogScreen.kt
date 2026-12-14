@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.bibliotheque.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibliotheque.R
import com.example.bibliotheque.ui.AppViewModelProvider
import com.example.bibliotheque.ui.auth.UserSession
import com.example.bibliotheque.ui.components.BookCard
import com.example.bibliotheque.ui.components.EmptyState
import com.example.bibliotheque.ui.components.ErrorState
import com.example.bibliotheque.ui.components.NoWindowInsets

/** Version « branchée » au ViewModel. */
@Composable
fun CatalogRoute(
    onBookClick: (String) -> Unit,
    onAddBook: () -> Unit,
    viewModel: CatalogViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.search()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    CatalogContent(
        query = query,
        state = state,
        sortOrder = sortOrder,
        onQueryChange = viewModel::onQueryChange,
        onSortChange = viewModel::onSortChange,
        onSearch = viewModel::search,
        onBookClick = onBookClick,
        onAddBook = onAddBook
    )
}

/** Version sans état (facile à tester) : tout ce qu'elle affiche vient des paramètres. */
@Composable
fun CatalogContent(
    query: String,
    state: CatalogState,
    sortOrder: BookSortOrder,
    onQueryChange: (String) -> Unit,
    onSortChange: (BookSortOrder) -> Unit,
    onSearch: () -> Unit,
    onBookClick: (String) -> Unit,
    onAddBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_catalog)) },
                actions = {
                    IconButton(onClick = { UserSession.logout() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Déconnexion")
                    }
                }
            )
        },
        floatingActionButton = {
            if (UserSession.canAddBook) {
                FloatingActionButton(onClick = onAddBook) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter un livre")
                }
            }
        },
        contentWindowInsets = NoWindowInsets
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Effacer")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Options de tri
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Trier :", style = MaterialTheme.typography.bodyMedium)
                FilterChip(
                    selected = sortOrder == BookSortOrder.TITLE,
                    onClick = { onSortChange(BookSortOrder.TITLE) },
                    label = { Text("Titre") }
                )
                FilterChip(
                    selected = sortOrder == BookSortOrder.YEAR,
                    onClick = { onSortChange(BookSortOrder.YEAR) },
                    label = { Text("Année") }
                )
                FilterChip(
                    selected = sortOrder == BookSortOrder.PAGES,
                    onClick = { onSortChange(BookSortOrder.PAGES) },
                    label = { Text("Pages") }
                )
            }

            when (state) {
                CatalogState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                CatalogState.Error -> ErrorState(
                    message = stringResource(R.string.error_network),
                    onRetry = onSearch
                )

                is CatalogState.Success -> {
                    if (state.books.isEmpty()) {
                        EmptyState(stringResource(R.string.catalog_empty))
                    } else {
                        // Colonnes adaptatives : 2 sur téléphone, 4 à 6 sur tablette.
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 160.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.books, key = { it.id }) { book ->
                                BookCard(book = book, onClick = { onBookClick(book.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}
