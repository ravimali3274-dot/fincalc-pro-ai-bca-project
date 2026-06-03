package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.HistoryEntity
import com.example.ui.FinanceViewModel
import com.example.ui.components.FinButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    viewModel: FinanceViewModel,
    onNavigateToCalculator: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val history by viewModel.allHistory.collectAsState()
    val favorites by viewModel.favoriteHistory.collectAsState()

    var showOnlyFavorites by remember { mutableStateOf(false) }

    val activeList = if (showOnlyFavorites) favorites else history

    var editItemTarget by remember { mutableStateOf<HistoryEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FinBackground)
            .padding(16.dp)
    ) {
        // History Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Compounding Logs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Track sandbox calculations",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            // Toggle filter
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(FinSecondary)
                    .clickable { showOnlyFavorites = !showOnlyFavorites }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (showOnlyFavorites) Icons.Default.Star else Icons.Default.FilterList,
                    contentDescription = null,
                    tint = if (showOnlyFavorites) FinGoldLight else TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showOnlyFavorites) "Starred" else "All Runs",
                    color = TextPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // History list
        if (activeList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = if (showOnlyFavorites) Icons.Default.Star else Icons.Default.History,
                        contentDescription = null,
                        tint = TextSecondary.copy(alpha = 0.3f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (showOnlyFavorites) "No starred calculations" else "Logs history empty",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (showOnlyFavorites) "Tap the star icon on history items to keep calculations pinned here." else "Complete and save variables modeling runs to build a historical portfolio ledger.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(activeList, key = { it.id }) { item ->
                    HistoryItemRow(
                        item = item,
                        onFavoriteToggle = { viewModel.toggleFavorite(item) },
                        onRenameClick = { editItemTarget = item },
                        onDeleteClick = { viewModel.deleteHistory(item) },
                        onCardClick = { onNavigateToCalculator(item.calcType) }
                    )
                }
            }
        }
    }

    // Custom Named Renamer Dialog
    if (editItemTarget != null) {
        var newTitle by remember { mutableStateOf(editItemTarget?.title ?: "") }
        
        AlertDialog(
            onDismissRequest = { editItemTarget = null },
            title = {
                Text(
                    text = "Rename Portfolio Run",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Custom Title / Description tag", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FinPrimary,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                FinButton(
                    text = "Update",
                    onClick = {
                        editItemTarget?.let { item ->
                            viewModel.renameHistory(item, newTitle)
                        }
                        editItemTarget = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { editItemTarget = null }) {
                    Text("Dismiss", color = TextSecondary)
                }
            },
            containerColor = FinSurface
        )
    }
}

@Composable
fun HistoryItemRow(
    item: HistoryEntity,
    onFavoriteToggle: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCardClick: () -> Unit
) {
    val meta = remember(item.calcType) { CalculatorCatalog.getById(item.calcType) }
    val formattedDate = remember(item.date) {
        val sdf = SimpleDateFormat("dd MMM yyyy | hh:mm a", Locale.US)
        sdf.format(Date(item.date))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FinSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onCardClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(FinSecondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = meta.icon,
                    contentDescription = null,
                    tint = FinPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onRenameClick, modifier = Modifier.size(16.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit title",
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = item.inputs,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    lineHeight = 14.sp
                )
                Text(
                    text = item.outputs,
                    style = MaterialTheme.typography.bodySmall,
                    color = FinPrimary,
                    maxLines = 1,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = TextSecondary
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onFavoriteToggle, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Pin starred",
                    tint = if (item.isFavorite) FinGoldLight else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete run",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
