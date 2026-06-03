package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FinanceViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    calcId: String,
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currency by viewModel.currencySymbol.collectAsState()

    val meta = remember(calcId) { CalculatorCatalog.getById(calcId) }

    // Sliding inputs
    var primaryVal by remember(calcId) { mutableFloatStateOf(meta.primaryDefault) }
    var secondaryVal by remember(calcId) { mutableFloatStateOf(meta.secondaryDefault) }
    var tertiaryVal by remember(calcId) { mutableFloatStateOf(meta.tertiaryDefault) }

    // Live calculations structures
    val calculations = remember(calcId, primaryVal, secondaryVal, tertiaryVal) {
        val p = primaryVal.toDouble()
        val s = secondaryVal.toDouble()
        val t = tertiaryVal.toDouble()

        when (calcId) {
            "sip" -> {
                val (invested, gain, total) = viewModel.calculateSip(p, s, t)
                val timelineInvested = List(10) { idx -> p * 12 * (t * (idx + 1) / 10) }
                val timelineTotal = List(10) { idx ->
                    val (it, gt, tt) = viewModel.calculateSip(p, s, t * (idx + 1) / 10)
                    tt
                }
                CalculatorResult(
                    labels = listOf("Total Invested", "Wealth Gained", "Maturity Worth"),
                    values = listOf(invested, gain, total),
                    timelineInvested = timelineInvested,
                    timelineTotal = timelineTotal,
                    profitPercentage = if (invested > 0) (gain / invested) * 100 else 0.0
                )
            }
            "emi", "loan" -> {
                val (emi, interest, total) = viewModel.calculateEmi(p, s, t)
                CalculatorResult(
                    labels = listOf("Loan Principal", "Total Interest", "Total Repayment"),
                    values = listOf(p, interest, total),
                    timelineInvested = listOf(p, p),
                    timelineTotal = listOf(emi * t * 12, emi * t * 12),
                    profitPercentage = 0.0,
                    customSubLabel = "Monthly EMI: ${CurrencyFormatter.formatINRFull(emi, currency)}"
                )
            }
            "fd" -> {
                val (total, gain) = viewModel.calculateFd(p, s, t)
                CalculatorResult(
                    labels = listOf("Principal Deposit", "Guaranteed Interest", "Maturity Value"),
                    values = listOf(p, gain, total),
                    timelineInvested = List(8) { idx -> p },
                    timelineTotal = List(8) { idx -> viewModel.calculateFd(p, s, t * (idx + 1) / 8).first },
                    profitPercentage = (gain / p) * 100
                )
            }
            "rd" -> {
                val (total, gain) = viewModel.calculateRd(p, s, t)
                val invested = p * t * 12
                CalculatorResult(
                    labels = listOf("Total Invested", "Acrrued Interest", "Maturity Value"),
                    values = listOf(invested, gain, total),
                    timelineInvested = List(8) { idx -> p * 12 * (t * (idx + 1) / 8) },
                    timelineTotal = List(8) { idx -> viewModel.calculateRd(p, s, t * (idx + 1) / 8).first },
                    profitPercentage = if (invested > 0) (gain / invested) * 100 else 0.0
                )
            }
            "mf" -> {
                val total = p * (1 + s / 100).pow(t)
                val gain = (total - p).coerceAtLeast(0.0)
                CalculatorResult(
                    labels = listOf("Lump Sum Invested", "Estimated Returns", "Maturity Worth"),
                    values = listOf(p, gain, total),
                    timelineInvested = List(8) { idx -> p },
                    timelineTotal = List(8) { idx -> p * (1 + s / 100).pow(t * (idx + 1) / 8) },
                    profitPercentage = (gain / p) * 100
                )
            }
            "swp" -> {
                val (corpus, withdrawn, left) = viewModel.calculateSwp(p, s, 12.0, t)
                CalculatorResult(
                    labels = listOf("Initial Corpus", "Total Withdrawn Amount", "Final Residual Worth"),
                    values = listOf(corpus, withdrawn, left),
                    timelineInvested = List(8) { idx -> corpus },
                    timelineTotal = List(8) { idx -> viewModel.calculateSwp(p, s, 12.0, t * (idx + 1) / 8).third },
                    profitPercentage = 0.0
                )
            }
            "ret" -> {
                val (corpus, pension) = viewModel.calculateRetirement(p, s, tertiaryVal.toDouble(), 12.0)
                val savingMonths = (s - p).coerceAtLeast(0.0) * 12
                val invested = tertiaryVal.toDouble() * savingMonths
                CalculatorResult(
                    labels = listOf("Total Saved Sump", "Retirement Nest Egg", "Est. Monthly Pension"),
                    values = listOf(invested, corpus, pension),
                    timelineInvested = emptyList(),
                    timelineTotal = emptyList(),
                    profitPercentage = if (invested > 0) ((corpus - invested) / invested) * 100 else 0.0
                )
            }
            "goal" -> {
                // Goal planner with 6% inflation
                val inflationRate = 0.06
                val futureGoalCost = p * (1 + inflationRate).pow(s)
                
                // Reversed SIP logic: we need to find monthly to hit futureGoalCost
                val rateMonthly = t / 12 / 100
                val totalMonths = s * 12
                val requiredMonthly = if (rateMonthly > 0) {
                    futureGoalCost / ((((1 + rateMonthly).pow(totalMonths) - 1) / rateMonthly) * (1 + rateMonthly))
                } else {
                    futureGoalCost / totalMonths
                }
                
                CalculatorResult(
                    labels = listOf("Future Goal Cost", "Required monthly investment", "Nominal Target"),
                    values = listOf(futureGoalCost, requiredMonthly, p),
                    timelineInvested = listOf(p, p),
                    timelineTotal = listOf(futureGoalCost, futureGoalCost),
                    profitPercentage = 0.0,
                    customSubLabel = "Goal adjusted for 6% annual inflation"
                )
            }
            "ci" -> {
                val (amount, gain) = viewModel.calculateCompoundInterest(p, s, t)
                CalculatorResult(
                    labels = listOf("Principal Deposit", "Compounded Wealth", "Future Value Amount"),
                    values = listOf(p, gain, amount),
                    timelineInvested = List(10) { p },
                    timelineTotal = List(10) { idx -> viewModel.calculateCompoundInterest(p, s, t * (idx + 1) / 10).first },
                    profitPercentage = (gain / p) * 100
                )
            }
            "si" -> {
                val interest = p * s * t / 100
                val amount = p + interest
                CalculatorResult(
                    labels = listOf("Principal Deposit", "Interest Earned", "Maturity Worth"),
                    values = listOf(p, interest, amount),
                    timelineInvested = List(5) { p },
                    timelineTotal = List(5) { idx -> p + (p * s * (t * (idx + 1) / 5) / 100) },
                    profitPercentage = (interest / p) * 100
                )
            }
            "inf" -> {
                val futureCost = p * (1 + s / 100).pow(t)
                val powerValue = p / (1 + s / 100).pow(t)
                CalculatorResult(
                    labels = listOf("Nominal Sum Value", "Inflationary Future Cost", "Real Purchasing Power"),
                    values = listOf(p, futureCost, powerValue),
                    timelineInvested = List(6) { idx -> p },
                    timelineTotal = List(6) { idx -> p * (1 + s / 100).pow(t * (idx + 1) / 6) },
                    profitPercentage = 0.0,
                    customSubLabel = "Severe power erosion of -${((1 - powerValue/p)*100).roundToInt()}%"
                )
            }
            "stock" -> {
                val totalBuy = p * t
                val totalSell = s * t
                val profit = totalSell - totalBuy
                CalculatorResult(
                    labels = listOf("Total Capital Invested", "Absolute Gain/Loss", "Maturity Worth Valuation"),
                    values = listOf(totalBuy, profit, totalSell),
                    timelineInvested = listOf(totalBuy, totalBuy),
                    timelineTotal = listOf(totalSell, totalSell),
                    profitPercentage = (profit / totalBuy) * 100
                )
            }
            "crypto" -> {
                val totalBuy = p * t
                val totalSell = s * t
                val grossProfit = totalSell - totalBuy
                val cryptoTax = if (grossProfit > 0) grossProfit * 0.30 else 0.0
                val netProfit = grossProfit - cryptoTax
                CalculatorResult(
                    labels = listOf("Capital Invested", "Net profit (30% Tax applied)", "Residual Return Valuation"),
                    values = listOf(totalBuy, netProfit, totalBuy + netProfit),
                    timelineInvested = listOf(totalBuy, totalBuy),
                    timelineTotal = listOf(totalSell, totalSell),
                    profitPercentage = (netProfit / totalBuy) * 100,
                    customSubLabel = if (cryptoTax > 0) "Flat 30% Flat Tax: ${CurrencyFormatter.formatINRFull(cryptoTax, currency)}" else ""
                )
            }
            "gst" -> {
                val isInclusive = t == 1.0
                val gstRate = s
                val price = p
                
                val (originalPrice, gstAmount, totalPrice) = if (isInclusive) {
                    val orig = price / (1 + gstRate / 100)
                    Triple(orig, price - orig, price)
                } else {
                    val gstVal = price * (gstRate / 100)
                    Triple(price, gstVal, price + gstVal)
                }
                
                CalculatorResult(
                    labels = listOf("Original Price", "GST Tax Amount", "Gross Invoice Price"),
                    values = listOf(originalPrice, gstAmount, totalPrice),
                    timelineInvested = listOf(originalPrice, originalPrice),
                    timelineTotal = listOf(totalPrice, totalPrice),
                    profitPercentage = 0.0,
                    customSubLabel = "Split: CGST = ${gstRate/2}%, SGST = ${gstRate/2}%"
                )
            }
            "tax" -> {
                val (tax, cess, net) = viewModel.calculateIndiaTax(p, s == 1.0)
                CalculatorResult(
                    labels = listOf("Gross Annual Pay", "Calculated Tax Liability", "Net Earned Take-home"),
                    values = listOf(p, tax, net),
                    timelineInvested = emptyList(),
                    timelineTotal = emptyList(),
                    profitPercentage = 0.0,
                    customSubLabel = "Education Cess 4%: ${CurrencyFormatter.formatINRFull(cess, currency)}"
                )
            }
            else -> {
                CalculatorResult(
                    labels = listOf("Input Size", "Delta", "Total sum"),
                    values = listOf(p, s, p + s),
                    timelineInvested = emptyList(),
                    timelineTotal = emptyList(),
                    profitPercentage = 0.0
                )
            }
        }
    }

    // Reaction memes selector
    val memeSticker = remember(calculations.profitPercentage, calcId) {
        val profit = calculations.profitPercentage
        val values = calculations.values
        val isLossType = (calcId == "stock" || calcId == "crypto") && calculations.values[1] < 0

        when {
            isLossType -> "Market testing your patience. Temporary setback, stay invested! Every veteran investor has seen this movie. 📉"
            profit > 100f -> "Compounding is your superpower! Your money is working harder than you. Investor mode activated! 🚀🌟"
            profit > 25f -> "Portfolio looking extremely healthy. Steady compounding on target. Active wealth builder! 📈🔥"
            profit > 0 -> "Wealth gains register safely. Compounding in motion. Stay invested and grow. 💎"
            calcId == "tax" && values[1] > 0 -> "Contributing to nation building. Keep tax efficiency optimized! 🏦"
            calcId == "inf" -> "Inflation is a quiet wealth tax. Beat it with strong asset growth! 🛡️"
            else -> "Simulating institutional financial structures. Compounding is the 8th wonder! 🏦📊"
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = meta.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = meta.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = FinPrimary
                            )
                        }
                    }

                    // Toggle Favorite icon
                    IconButton(
                        onClick = {
                            viewModel.saveCalculation(
                                calcType = meta.id,
                                title = meta.name,
                                inputs = "${meta.primaryInputLabel}: ${CurrencyFormatter.formatINRFull(primaryVal.toDouble(), currency)} | ${meta.secondaryInputLabel}: $secondaryVal | ${meta.tertiaryInputLabel}: $tertiaryVal",
                                outputs = "${calculations.labels[0]}: ${CurrencyFormatter.formatINR(calculations.values[0], currency)} | ${calculations.labels[1]}: ${CurrencyFormatter.formatINR(calculations.values[1], currency)} | ${calculations.labels[2]}: ${CurrencyFormatter.formatINR(calculations.values[2], currency)}"
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Calculation saved safely to History Logs!",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Save run",
                            tint = FinPrimary
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(FinBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- 1. Dynamic Variables Sliders inside Glassmorphism Board ---
            GlassCard {
                Text(
                    text = "ADJUST VARIABLES",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Input Slider 1
                PremiumSlider(
                    value = primaryVal,
                    onValueChange = { primaryVal = it },
                    valueRange = meta.primaryMin..meta.primaryMax,
                    label = meta.primaryInputLabel,
                    formattedValue = if (meta.primaryInputLabel.lowercase().contains("rate") || meta.primaryInputLabel.lowercase().contains("age")) {
                        String.format("%.1f", primaryVal)
                    } else {
                        CurrencyFormatter.formatINRFull(primaryVal.toDouble(), currency)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Input Slider 2
                PremiumSlider(
                    value = secondaryVal,
                    onValueChange = { secondaryVal = it },
                    valueRange = meta.secondaryMin..meta.secondaryMax,
                    label = meta.secondaryInputLabel,
                    formattedValue = if (meta.secondaryInputLabel.lowercase().contains("regime") || meta.secondaryInputLabel.contains("inclusive")) {
                        if (secondaryVal >= 0.5f) "Yes" else "No"
                    } else if (meta.secondaryInputLabel.lowercase().contains("rate") || meta.secondaryInputLabel.lowercase().contains("years") || meta.secondaryInputLabel.lowercase().contains("age")) {
                        String.format("%.1f", secondaryVal)
                    } else {
                        CurrencyFormatter.formatINRFull(secondaryVal.toDouble(), currency)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Input Slider 3 (Optional or customized based on calculation)
                PremiumSlider(
                    value = tertiaryVal,
                    onValueChange = { tertiaryVal = it },
                    valueRange = meta.tertiaryMin..meta.tertiaryMax,
                    label = meta.tertiaryInputLabel,
                    formattedValue = if (meta.tertiaryInputLabel.lowercase().contains("inclusive") || meta.tertiaryInputLabel.contains("regime")) {
                        if (tertiaryVal >= 0.5f) "Yes" else "No"
                    } else if (meta.tertiaryInputLabel.lowercase().contains("quantity") || meta.tertiaryInputLabel.lowercase().contains("token")) {
                        String.format("%.3f", tertiaryVal)
                    } else if (meta.tertiaryInputLabel.lowercase().contains("years") || meta.tertiaryInputLabel.lowercase().contains("age") || meta.tertiaryInputLabel.lowercase().contains("duration")) {
                        String.format("%.0f", tertiaryVal)
                    } else {
                        CurrencyFormatter.formatINRFull(tertiaryVal.toDouble(), currency)
                    }
                )
            }

            // --- 2. Live Outputs display ---
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VALUATION REPORT",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (calculations.customSubLabel.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(FinSecondary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = calculations.customSubLabel,
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    calculations.labels.forEachIndexed { idx, label ->
                        val value = calculations.values[idx]
                        val isDestructive = label.lowercase().contains("tax") || label.lowercase().contains("interest") || label.lowercase().contains("loss")
                        val displayColor = if (idx == 2) FinGold else if (isDestructive) FinLossRedLight else FinPrimary

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(FinBackground.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = CurrencyFormatter.formatINRFull(value, currency),
                                color = displayColor,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // --- 3. Dynamic Real-time Canvas Graph ---
            if (calculations.timelineTotal.isNotEmpty() && calculations.timelineTotal.size > 2) {
                GlassCard {
                    Text(
                        text = "GROWTH PROJECTION TRAJECTORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    InvestmentLineChart(
                        investedTimeline = calculations.timelineInvested,
                        growthTimeline = calculations.timelineTotal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .padding(vertical = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Start Hour",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Target Maturity",
                            style = MaterialTheme.typography.labelSmall,
                            color = FinPrimary
                        )
                    }
                }
            } else {
                // Pie Chart / Circle for loan allocations
                val pieSlices = remember(calculations.values, calcId) {
                    if (calcId == "emi" || calcId == "loan") {
                        listOf(
                            PieSlice("Principal", calculations.values[0], FinPrimary),
                            PieSlice("Interest", calculations.values[1], FinLossRedLight)
                        )
                    } else {
                        emptyList()
                    }
                }

                if (pieSlices.isNotEmpty()) {
                    GlassCard {
                        Text(
                            text = "AMORTIZATION ALLOCATION BREAKDOWN",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            InteractivePieChart(
                                slices = pieSlices,
                                modifier = Modifier.size(100.dp)
                            )

                            Column {
                                pieSlices.forEach { slice ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(slice.color)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${slice.label}: ${CurrencyFormatter.formatINR(slice.value, currency)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- 4. Celebration & Fun Reaction System Meme block ---
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + expandVertically()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (calculations.profitPercentage > 100f) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF2E7D32).copy(alpha = 0.25f),
                                        Color(0xFF00C853).copy(alpha = 0.05f)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        FinSecondary,
                                        FinSurface
                                    )
                                )
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (calculations.profitPercentage > 100f) FinPrimary.copy(alpha = 0.3f) else GlassBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (calculations.profitPercentage > 100f) Icons.Default.Celebration else Icons.Default.ChatBubbleOutline,
                                contentDescription = null,
                                tint = if (calculations.profitPercentage > 100f) FinGoldLight else FinPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FINCALC STICKER SYSTEM",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = memeSticker,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // --- 5. Sharing / Export and Save actions ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FinButton(
                    text = "Share run details",
                    onClick = {
                        val shareBody = """
                            *${meta.name} Report (via FinCalc Pro AI)*
                            ------------------------------------
                            Inputs Model:
                            - ${meta.primaryInputLabel}: ${CurrencyFormatter.formatINRFull(primaryVal.toDouble(), currency)}
                            - ${meta.secondaryInputLabel}: ${if (meta.secondaryInputLabel.lowercase().contains("regime")) if (secondaryVal>=0.5f) "Yes" else "No" else secondaryVal}
                            - ${meta.tertiaryInputLabel}: ${tertiaryVal}
                            
                            Calculated Pro-Valuations:
                            - ${calculations.labels[0]}: ${CurrencyFormatter.formatINRFull(calculations.values[0], currency)}
                            - ${calculations.labels[1]}: ${CurrencyFormatter.formatINRFull(calculations.values[1], currency)}
                            - ${calculations.labels[2]}: ${CurrencyFormatter.formatINRFull(calculations.values[2], currency)}
                            
                            "${memeSticker}"
                            ------------------------------------
                            Power your compounding. Download FinCalc Pro AI.
                        """.trimIndent()
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Export Report via:")
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier.weight(1f),
                    isSecondary = true,
                    icon = Icons.Default.Share
                )

                FinButton(
                    text = "AI Advice Match",
                    onClick = {
                        viewModel.clearChat()
                        viewModel.sendAiMessage(
                            "Compile an advisor evaluation on my ${meta.name} modeling: ${meta.primaryInputLabel} is ${primaryVal}, with return rate ${secondaryVal}% and holding term ${tertiaryVal}. Highlight compound returns or loan safety recommendations!"
                        )
                        // Trigger AI Tab navigation - wait, handled gracefully in MainActivity mapping
                        scope.launch {
                            snackbarHostState.showSnackbar("Setup transferred to AI Finance Chat!")
                        }
                    },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.AutoAwesome
                )
            }
        }
    }
}

data class CalculatorResult(
    val labels: List<String>,
    val values: List<Double>,
    val timelineInvested: List<Double>,
    val timelineTotal: List<Double>,
    val profitPercentage: Double,
    val customSubLabel: String = ""
)

// Kotlin standard library already includes built-in Double.pow(Double) and Double.pow(Int) extensions
