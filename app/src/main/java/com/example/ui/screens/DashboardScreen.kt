package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FinanceViewModel
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.GlassCard
import com.example.ui.components.AppLogo
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    onNavigateToCalculator: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalWealth by viewModel.totalWealth.collectAsState()
    val monthlyInvestment by viewModel.monthlyInvestment.collectAsState()
    val futureValue by viewModel.estimatedFutureValue.collectAsState()
    val healthScore by viewModel.financialHealthScore.collectAsState()
    val currency by viewModel.currencySymbol.collectAsState()
    val categoryBudgets by viewModel.categoryBudgets.collectAsState()
    val budgetTransactions by viewModel.budgetTransactions.collectAsState()
    val budgetAlerts by viewModel.budgetAlerts.collectAsState()
    val aiBudgetSuggestion by viewModel.aiBudgetSuggestion.collectAsState()

    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

    val categories = listOf("ALL", "GROWTH", "SAVINGS", "TAX", "DEBT")

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FinBackground)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- 1. Immersive UI Brand Banner ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "WELCOME BACK",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary.copy(alpha = 0.8f),
                    letterSpacing = 1.8.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "FinCalc ",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Pro AI",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = FinPrimary
                    )
                }
            }

            // Reusable fintech branding logo applied as header visual indicator
            AppLogo(size = 46.dp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- 2. Premium Rotating Dashboard Wealth Showcase ---
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Total Net Worth",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = CurrencyFormatter.formatINRFull(totalWealth, currency),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    
                    // Immersive UI Green Pulsar badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(FinPrimary.copy(alpha = 0.10f))
                            .border(1.dp, FinPrimary.copy(alpha = 0.20f), RoundedCornerShape(100.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(FinPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+12.4%",
                            color = FinPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Future Value sub-label with Gold accent highlighting
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Estimate future value: ",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = CurrencyFormatter.formatINR(futureValue, currency),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FinGoldLight
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Immersive UI dual dark cards layout (bg-black/20 p-3 rounded-2xl border border-white/5)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Item 1: Monthly Invest Box
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Monthly Invest",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.formatINR(monthlyInvestment, currency),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }

                    // Item 2: Health Score Box
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Health Score",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$healthScore",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FinPrimary
                                )
                                Text(
                                    text = " /100",
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(bottom = 1.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Financial Health Indicator Bar ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val (healthLabel, healthColor) = when {
                        healthScore < 45 -> "Poor" to FinLossRedLight
                        healthScore < 65 -> "Average" to FinGoldLight
                        healthScore < 85 -> "Good" to FinPrimary
                        else -> "Excellent" to FinPrimaryVariant
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Financial Health: ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = healthLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = healthColor
                        )
                    }
                    
                    Text(
                        text = "$healthScore/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Drawing actual scale line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(FinSecondary)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = healthScore / 100f)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(FinLossRedLight, FinGoldLight, FinPrimary)
                                )
                            )
                    )
                }
            }
        }

        // --- Smart Suggestion AI Banner ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            FinPrimary.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = FinPrimary.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Glow "AI" Bubble
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(FinPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0D1117)
                    )
                }
                
                Column {
                    Text(
                        text = "Smart Suggestion",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "\"$aiBudgetSuggestion\"",
                        fontSize = 10.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = TextSecondary
                    )
                }
            }
        }

        // --- Monthly Budget Status Tracker ---
        val totalBudgetLimit = categoryBudgets.values.sum()
        val totalSpentExpense = budgetTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val overallBudgetUsageFraction = if (totalBudgetLimit > 0) (totalSpentExpense / totalBudgetLimit).toFloat() else 0f

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MONTHLY BUDGET PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = CurrencyFormatter.formatINRFull(totalSpentExpense, currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (totalSpentExpense > totalBudgetLimit) FinLossRedLight else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = " / " + CurrencyFormatter.formatINR(totalBudgetLimit, currency),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                    
                    val budgetPct = if (totalBudgetLimit > 0) ((totalSpentExpense / totalBudgetLimit) * 100).toInt() else 0
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (budgetPct > 100) FinLossRedLight.copy(alpha = 0.15f)
                                else if (budgetPct >= 85) FinGoldLight.copy(alpha = 0.15f)
                                else FinPrimary.copy(alpha = 0.15f)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$budgetPct% USED",
                            color = if (budgetPct > 100) FinLossRedLight else if (budgetPct >= 85) FinGoldLight else FinPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Beautiful multi-color gradient track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(FinSecondary)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = overallBudgetUsageFraction.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (overallBudgetUsageFraction > 1f) FinLossRedLight
                                else if (overallBudgetUsageFraction >= 0.85f) FinGoldLight
                                else FinPrimary
                            )
                    )
                }
                
                // Show category warning alerts dynamically right here!
                if (budgetAlerts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "BUDGET RECTIFICATION ALERTS:",
                        fontSize = 9.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Simple, responsive layout showing the top alerts
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        budgetAlerts.take(3).forEach { alert ->
                            val iconColor = if (alert.isExceeded) FinLossRedLight else FinGoldLight
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .border(1.dp, iconColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .padding(vertical = 6.dp, horizontal = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = if (alert.isExceeded) Icons.Default.Warning else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = iconColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = alert.category,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = CurrencyFormatter.formatINR(alert.spent, currency) + " spent",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(iconColor.copy(alpha = 0.1f))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${alert.percentage}%",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = iconColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. Filter Categories bar ---
        Text(
            text = "CALCULATOR SUITE",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategoryFilter == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) FinPrimary else FinSecondary)
                        .clickable { selectedCategoryFilter = cat }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.Black else TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // --- 4. Responsive 16 Calculator Grid View ---
        val filteredCalculators = remember(selectedCategoryFilter) {
            if (selectedCategoryFilter == "ALL") {
                CalculatorCatalog.calculators
            } else {
                CalculatorCatalog.calculators.filter { it.category == selectedCategoryFilter }
            }
        }

        // Since nesting lists inside ScrollState is tricky, we can render the grid using standard FlowRow (flow layouts)
        // or Column chunking, ensuring clean, scrolling, and flawless Material 3 rendering!
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            filteredCalculators.chunked(2).forEach { rowCalculators ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowCalculators.forEach { calc ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                        ) {
                            CalculatorCard(
                                calc = calc,
                                onClick = { onNavigateToCalculator(calc.id) }
                            )
                        }
                    }
                    if (rowCalculators.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorCard(
    calc: CalculatorMeta,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = FinSurface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(FinSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = calc.icon,
                        contentDescription = null,
                        tint = FinPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = TextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = calc.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = calc.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
