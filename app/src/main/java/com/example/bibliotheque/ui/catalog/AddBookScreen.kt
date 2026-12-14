package com.example.bibliotheque.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibliotheque.ui.AppViewModelProvider

@Composable
fun AddBookRoute(
    onBack: () -> Unit,
    viewModel: AddBookViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    AddBookScreen(
        title = viewModel.title,
        authors = viewModel.authors,
        description = viewModel.description,
        pageCount = viewModel.pageCountStr,
        publishedDate = viewModel.publishedDate,
        errorMessage = viewModel.errorMessage,
        onTitleChange = viewModel::onTitleChange,
        onAuthorsChange = viewModel::onAuthorsChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onPageCountChange = viewModel::onPageCountChange,
        onPublishedDateChange = viewModel::onPublishedDateChange,
        onSave = { viewModel.saveBook(onBack) },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookScreen(
    title: String,
    authors: String,
    description: String,
    pageCount: String,
    publishedDate: String,
    errorMessage: String?,
    onTitleChange: (String) -> Unit,
    onAuthorsChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPageCountChange: (String) -> Unit,
    onPublishedDateChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter un livre") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorMessage != null) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Titre du livre *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = authors,
                onValueChange = onAuthorsChange,
                label = { Text("Auteur(s) *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            OutlinedTextField(
                value = pageCount,
                onValueChange = onPageCountChange,
                label = { Text("Nombre de pages") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = publishedDate,
                onValueChange = onPublishedDateChange,
                label = { Text("Année de publication (ex: 2023)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enregistrer le livre")
            }
        }
    }
}
