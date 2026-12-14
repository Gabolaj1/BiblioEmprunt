@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.bibliotheque.ui.loans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibliotheque.R
import com.example.bibliotheque.data.local.LoanEntity
import com.example.bibliotheque.data.local.LoanWithBorrower
import com.example.bibliotheque.ui.AppViewModelProvider
import com.example.bibliotheque.ui.components.BookCover
import com.example.bibliotheque.ui.components.EmptyState
import com.example.bibliotheque.ui.components.NoWindowInsets
import com.example.bibliotheque.ui.util.formatDate

@Composable
fun LoansRoute(viewModel: LoansViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val loans by viewModel.loans.collectAsStateWithLifecycle()
    LoansContent(
        loans = loans,
        onReturn = viewModel::giveBack,
        onDelete = viewModel::delete
    )
}

@Composable
fun LoansContent(
    loans: List<LoanWithBorrower>,
    onReturn: (LoanEntity) -> Unit,
    onDelete: (LoanEntity) -> Unit,
    modifier: Modifier = Modifier,
    nowMillis: Long = System.currentTimeMillis()
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.nav_loans)) }) },
        contentWindowInsets = NoWindowInsets
    ) { padding ->
        if (loans.isEmpty()) {
            EmptyState(stringResource(R.string.loans_empty), Modifier.padding(padding))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 360.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(loans, key = { it.loan.id }) { item ->
                    LoanCard(item, nowMillis, onReturn, onDelete)
                }
            }
        }
    }
}

@Composable
private fun LoanCard(
    item: LoanWithBorrower,
    nowMillis: Long,
    onReturn: (LoanEntity) -> Unit,
    onDelete: (LoanEntity) -> Unit
) {
    val loan = item.loan
    val overdue = !loan.returned && loan.dueDate < nowMillis

    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BookCover(
                url = loan.thumbnailUrl,
                modifier = Modifier
                    .width(56.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column(Modifier.weight(1f)) {
                Text(
                    loan.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    loan.authors,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    stringResource(R.string.loan_borrowed_by, item.borrowerName),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (loan.returned) {
                    Text(
                        stringResource(R.string.loan_returned),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        stringResource(R.string.loan_due, formatDate(loan.dueDate)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (overdue) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (overdue) {
                    Text(
                        stringResource(R.string.loan_overdue),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (loan.returned) {
                IconButton(onClick = { onDelete(loan) }) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                }
            } else {
                Button(onClick = { onReturn(loan) }) { Text(stringResource(R.string.loan_return)) }
            }
        }
    }
}
