@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.bibliotheque.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibliotheque.R
import com.example.bibliotheque.data.Book
import com.example.bibliotheque.data.local.ProfileEntity
import com.example.bibliotheque.ui.AppViewModelProvider
import com.example.bibliotheque.ui.auth.UserSession
import com.example.bibliotheque.ui.components.Avatar
import com.example.bibliotheque.ui.components.BookCover
import com.example.bibliotheque.ui.components.ErrorState
import com.example.bibliotheque.ui.components.NoWindowInsets
import kotlinx.coroutines.launch

@Composable
fun BookDetailRoute(
    compact: Boolean,
    onBack: () -> Unit,
    onCreateProfile: () -> Unit,
    viewModel: BookDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val bookState by viewModel.bookState.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val isBorrowed by viewModel.isBorrowed.collectAsStateWithLifecycle()
    val event by viewModel.borrowEvent.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val successMessage = stringResource(R.string.borrow_success)
    val alreadyMessage = stringResource(R.string.borrow_already)
    val errorMessage = stringResource(R.string.borrow_error)

    LaunchedEffect(event) {
        event?.let {
            snackbarHostState.showSnackbar(
                when (it) {
                    BorrowEvent.SUCCESS -> successMessage
                    BorrowEvent.ALREADY_BORROWED -> alreadyMessage
                    BorrowEvent.ERROR -> errorMessage
                }
            )
            viewModel.consumeEvent()
        }
    }

    BookDetailContent(
        bookState = bookState,
        profiles = profiles,
        isBorrowed = isBorrowed,
        compact = compact,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::loadBook,
        onBorrow = viewModel::borrow,
        onDelete = { profileId ->
            viewModel.deleteBook(
                profileId = profileId,
                onDeleted = onBack,
                onError = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
            )
        },
        onCreateProfile = onCreateProfile
    )
}

@Composable
fun BookDetailContent(
    bookState: BookState,
    profiles: List<ProfileEntity>,
    isBorrowed: Boolean,
    compact: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onBorrow: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onCreateProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBorrowDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.book_details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        contentWindowInsets = NoWindowInsets
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (bookState) {
                BookState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                BookState.Error -> ErrorState(
                    message = stringResource(R.string.error_network),
                    onRetry = onRetry
                )

                is BookState.Success -> BookDetailBody(
                    book = bookState.book,
                    isBorrowed = isBorrowed,
                    compact = compact,
                    onBorrowClick = {
                        val sessionProfile = UserSession.currentProfile
                        if (sessionProfile != null) {
                            // Emprunt direct pour le profil connecté
                            onBorrow(sessionProfile.id)
                        } else if (UserSession.isAdminSession) {
                            // Admin (99999) choisit quel profil emprunte
                            showBorrowDialog = true
                        }
                    },
                    onDeleteClick = { showDeleteDialog = true }
                )
            }
        }
    }

    if (showBorrowDialog) {
        if (profiles.isEmpty()) {
            AlertDialog(
                onDismissRequest = { showBorrowDialog = false },
                title = { Text(stringResource(R.string.no_profile_title)) },
                text = { Text(stringResource(R.string.no_profile_message)) },
                confirmButton = {
                    TextButton(onClick = {
                        showBorrowDialog = false
                        onCreateProfile()
                    }) { Text(stringResource(R.string.create_profile)) }
                },
                dismissButton = {
                    TextButton(onClick = { showBorrowDialog = false }) { Text(stringResource(R.string.cancel)) }
                }
            )
        } else {
            ChooseProfileDialog(
                profiles = profiles,
                title = stringResource(R.string.borrow_dialog_title),
                confirmText = stringResource(R.string.borrow_confirm),
                onDismiss = { showBorrowDialog = false },
                onConfirm = { id ->
                    showBorrowDialog = false
                    onBorrow(id)
                }
            )
        }
    }

    if (showDeleteDialog) {
        if (profiles.isEmpty()) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Aucun profil") },
                text = { Text("Veuillez créer un profil administrateur pour supprimer ce livre.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        onCreateProfile()
                    }) { Text(stringResource(R.string.create_profile)) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.cancel)) }
                }
            )
        } else {
            ChooseProfileDialog(
                profiles = profiles,
                title = "Sélectionner un Administrateur",
                confirmText = "Supprimer",
                onDismiss = { showDeleteDialog = false },
                onConfirm = { id ->
                    showDeleteDialog = false
                    onDelete(id)
                }
            )
        }
    }
}

@Composable
private fun ChooseProfileDialog(
    profiles: List<ProfileEntity>,
    title: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var selectedId by rememberSaveable { mutableStateOf(profiles.first().id) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup()) {
                profiles.forEach { profile ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = profile.id == selectedId,
                                onClick = { selectedId = profile.id },
                                role = SemanticsRole.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = profile.id == selectedId, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Avatar(name = profile.name, photoUri = profile.photoUri, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("${profile.name} (${profile.role})")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedId) }) { Text(confirmText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
private fun BookDetailBody(
    book: Book,
    isBorrowed: Boolean,
    compact: Boolean,
    onBorrowClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    if (compact) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookCover(
                url = book.thumbnailUrl,
                modifier = Modifier
                    .width(180.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.height(16.dp))
            BookInfo(book, isBorrowed, onBorrowClick, onDeleteClick)
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            BookCover(
                url = book.thumbnailUrl,
                modifier = Modifier
                    .width(280.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                BookInfo(book, isBorrowed, onBorrowClick, onDeleteClick)
            }
        }
    }
}

@Composable
private fun BookInfo(
    book: Book,
    isBorrowed: Boolean,
    onBorrowClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Text(book.title, style = MaterialTheme.typography.headlineMedium)
        Text(
            book.authors,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(8.dp))
        book.publishedDate?.let {
            Text(
                stringResource(R.string.book_published, it),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        book.pageCount?.let {
            Text(
                stringResource(R.string.book_pages, it),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (UserSession.isVisitor) {
            Spacer(Modifier.height(16.dp))
            Text(
                "Mode Visiteur : Connectez-vous ou créez un compte pour emprunter ou gérer ce livre.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Button(
                onClick = onBorrowClick,
                enabled = !isBorrowed,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(stringResource(if (isBorrowed) R.string.book_already_borrowed else R.string.book_borrow))
            }

            if (UserSession.canDelete) {
                OutlinedButton(
                    onClick = onDeleteClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text("Supprimer le livre (Admin)")
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(book.description, style = MaterialTheme.typography.bodyLarge)
    }
}
