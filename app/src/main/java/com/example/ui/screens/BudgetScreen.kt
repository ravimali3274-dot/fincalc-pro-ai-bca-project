package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.BudgetEntity
import com.example.ui.FinanceViewModel
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.FinButton
import com.example.ui.components.GlassCard
import com.example.ui.components.AppLogo
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.budgetTransactions.collectAsState()
    val currency by viewModel.currencySymbol.collectAsState()
    val categoryBudgets by viewModel.categoryBudgets.collectAsState()
    val budgetAlerts by viewModel.budgetAlerts.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Ledger Recs, 1: Budget Planner & Trends
    var showAddDialog by remember { mutableStateOf(false) }
    var showAdjustLimitDialog by remember { mutableStateOf<String?>(null) } // category name if open

    // Aggregate values
    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense
    val savingsRate = if (totalIncome > 0) ((totalIncome - totalExpense) / totalIncome) * 100 else 0.0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FinBackground)
            .padding(16.dp)
    ) {
        // Budget & Ledger Title Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                AppLogo(size = 38.dp)
                Column {
                    Text(
                        text = "Financial Ledger & Budgets",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Set limit ceilings & track outflows in real time",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            IconButton(
                onClick = { showAddDialog = true },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = FinPrimary,
                    contentColor = Color.Black
                ),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add ledger item"
                )
            }
        }

        // Cash flow summary metrics
        GlassCard(modifier = Modifier.padding(bottom = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ESTIMATED LIQUID BUDGET",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = CurrencyFormatter.formatINRFull(netBalance, currency),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (netBalance >= 0) FinPrimary else FinLossRedLight
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(FinSecondary)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Savings: ${savingsRate.toInt()}%",
                        color = FinGoldLight,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = DividerColor)
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(FinPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TOTAL INFLOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatINR(totalIncome, currency),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(FinLossRedLight)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TOTAL EXPENSES",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatINR(totalExpense, currency),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }

        // Standard Navigation Tab Headers
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = FinSecondary,
            contentColor = FinPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(10.dp)),
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = FinPrimary
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Ledger Recs", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Budget Planner", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            )
        }

        if (selectedTab == 0) {
            // LEDGER RECS LIST
            Text(
                text = "RECENT TRANSACTION RECORDS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (transactions.isEmpty()) {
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
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = TextSecondary.copy(alpha = 0.3f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Ledger list empty",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap + to index income/expenses to update health scores.",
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
                    items(transactions) { item ->
                        TransactionItemRow(
                            item = item,
                            currency = currency,
                            onDelete = { viewModel.deleteBudgetTransaction(item) }
                        )
                    }
                }
            }
        } else {
            // BUDGET PLANNER & TRENDS LIST
            Text(
                text = "CATEGORY LIMIT METRIC MONITOR",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Warning Alert Banners
                if (budgetAlerts.isNotEmpty()) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "ACTIVE BUDGET ALERTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = FinLossRedLight,
                                fontWeight = FontWeight.Bold
                            )
                            budgetAlerts.forEach { alert ->
                                val bannerColor = if (alert.isExceeded) FinLossRedLight else FinGoldLight
                                val alertLabel = if (alert.isExceeded) "LIMIT VIOLATION" else "APPROACHING CEILING"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(bannerColor.copy(alpha = 0.1f))
                                        .border(1.dp, bannerColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(
                                            imageVector = if (alert.isExceeded) Icons.Default.Warning else Icons.Default.Info,
                                            contentDescription = null,
                                            tint = bannerColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "${alert.category}: $alertLabel",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = bannerColor
                                            )
                                            Text(
                                                text = "Spent ${CurrencyFormatter.formatINRFull(alert.spent, currency)} containing threshold ${CurrencyFormatter.formatINR(alert.limit, currency)}",
                                                fontSize = 11.sp,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bannerColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${alert.percentage}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = bannerColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Listing category sliders and visual meters
                val expenseByCategory = transactions.filter { it.type == "EXPENSE" }
                    .groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }

                items(viewModel.expenseCategories) { category ->
                    val spent = expenseByCategory[category] ?: 0.0
                    val limit = categoryBudgets[category] ?: 0.0
                    val fraction = if (limit > 0.0) (spent / limit).toFloat() else 0f
                    val spendPct = (fraction * 100).toInt()

                    val barColor = when {
                        fraction > 1f -> FinLossRedLight
                        fraction >= 0.85f -> FinGoldLight
                        else -> FinPrimary
                    }

                    GlassCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Spent: ${CurrencyFormatter.formatINRFull(spent, currency)}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "•",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Limit: ${CurrencyFormatter.formatINRFull(limit, currency)}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { showAdjustLimitDialog = category },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(FinSecondary)
                                        .size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Adjust category limit",
                                        tint = FinPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Custom designed high-fidelity progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(FinSecondary)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction = fraction.coerceIn(0f, 1f))
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(barColor)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (fraction > 1f) "Over Limit value!" else "${100 - spendPct.coerceAtMost(100)}% remaining limit",
                                    fontSize = 11.sp,
                                    color = if (fraction > 1f) FinLossRedLight else TextSecondary,
                                    fontWeight = if (fraction > 1f) FontWeight.Bold else FontWeight.Normal
                                )

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(barColor.copy(alpha = 0.1f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$spendPct% USED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = barColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Adjust Limit Dialogue
    showAdjustLimitDialog?.let { currentCategory ->
        var limitInput by remember { mutableStateOf(categoryBudgets[currentCategory]?.toInt()?.toString() ?: "") }

        AlertDialog(
            onDismissRequest = { showAdjustLimitDialog = null },
            title = {
                Text(
                    text = "Adjust Monthly Budget Limit",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Set the maximum monthly expenditure limit for $currentCategory category:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = limitInput,
                        onValueChange = { limitInput = it },
                        label = { Text("Limit Threshold ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FinPrimary,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                FinButton(
                    text = "Commit Limit",
                    onClick = {
                        val num = limitInput.toDoubleOrNull() ?: 0.0
                        if (num >= 0.0) {
                            viewModel.setCategoryBudget(currentCategory, num)
                            showAdjustLimitDialog = null
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAdjustLimitDialog = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = FinSurface
        )
    }

    // Add Income/Expense Modal Dialog
    if (showAddDialog) {
        var txType by remember { mutableStateOf("EXPENSE") }
        var category by remember { mutableStateOf("Groceries") }
        var amountStr by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        val incomeCategories = listOf("Salary/Inflow", "Investment Return", "Others")
        val activeCategories = if (txType == "INCOME") incomeCategories else viewModel.expenseCategories

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "Add Ledger transaction",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Type selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { 
                                txType = "INCOME"
                                category = "Salary/Inflow"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (txType == "INCOME") FinPrimary else FinSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("INFLOW", color = if (txType == "INCOME") Color.Black else TextPrimary)
                        }
                        Button(
                            onClick = { 
                                txType = "EXPENSE"
                                category = "Groceries"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (txType == "EXPENSE") FinLossRedLight else FinSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("OUTFLOW", color = if (txType == "EXPENSE") Color.Black else TextPrimary)
                        }
                    }

                    // Amount input
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount value ($currency)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FinPrimary,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category dropdown list simulation
                    Column {
                        Text("Category selection:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeCategories.forEach { cat ->
                                val sel = category == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (sel) FinGoldLight else FinSecondary)
                                        .clickable { category = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(cat, color = if (sel) Color.Black else TextPrimary, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    // Notes text
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Short description note", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FinPrimary,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                FinButton(
                    text = "Index record",
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            viewModel.addBudgetTransaction(txType, category, amt, notes)
                            showAddDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Dismiss", color = TextSecondary)
                }
            },
            containerColor = FinSurface
        )
    }
}

@Composable
fun TransactionItemRow(
    item: BudgetEntity,
    currency: String,
    onDelete: () -> Unit
) {
    val isInflow = item.type == "INCOME"
    val colorAccent = if (isInflow) FinPrimary else FinLossRedLight
    val symbol = if (isInflow) "+" else "-"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FinSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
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
                    .background(colorAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isInflow) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = colorAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (item.notes.isNotEmpty()) {
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$symbol${CurrencyFormatter.formatINRFull(item.amount, currency)}",
                color = colorAccent,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(12.dp))
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete record",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
