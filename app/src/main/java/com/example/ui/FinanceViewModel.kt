package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.Content
import com.example.data.api.GeminiClient
import com.example.data.api.Part
import com.example.data.db.AppDatabase
import com.example.data.db.BudgetEntity
import com.example.data.db.HistoryEntity
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.pow

// Represent unified ChatMessage for the UI
data class ChatMessage(
    val sender: String, // "user" or "ai" or "system"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class FinanceViewModel(
    application: Application,
    private val repository: FinanceRepository
) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("fincalc_settings", Context.MODE_PRIVATE)

    // --- State Observables ---
    val allHistory: StateFlow<List<HistoryEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteHistory: StateFlow<List<HistoryEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgetTransactions: StateFlow<List<BudgetEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Expense Categories & Budgets State ---
    val expenseCategories = listOf(
        "Groceries",
        "Entertainment",
        "Utilities",
        "Rent",
        "Transportation",
        "Shopping",
        "Dining Out",
        "Health/Medical",
        "Investments",
        "Others"
    )

    private val _categoryBudgets = MutableStateFlow<Map<String, Double>>(emptyMap())
    val categoryBudgets: StateFlow<Map<String, Double>> = _categoryBudgets.asStateFlow()

    data class BudgetAlert(
        val category: String,
        val spent: Double,
        val limit: Double,
        val isExceeded: Boolean,
        val isApproaching: Boolean,
        val percentage: Int
    )

    val budgetAlerts: StateFlow<List<BudgetAlert>> = combine(budgetTransactions, categoryBudgets) { list, budgets ->
        val expenseByCategory = list.filter { it.type == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val alerts = mutableListOf<BudgetAlert>()
        budgets.forEach { (cat, limit) ->
            val spent = expenseByCategory[cat] ?: 0.0
            val percentage = if (limit > 0.0) ((spent / limit) * 100).toInt() else 0
            if (limit > 0.0) {
                val isExceeded = spent > limit
                val isApproaching = spent >= limit * 0.85 && spent <= limit
                if (isExceeded || isApproaching) {
                    alerts.add(BudgetAlert(cat, spent, limit, isExceeded, isApproaching, percentage))
                }
            }
        }
        alerts.sortedByDescending { it.percentage }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiBudgetSuggestion: StateFlow<String> = combine(budgetTransactions, categoryBudgets) { list, budgets ->
        val exceeded = list.filter { it.type == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .filter { (cat, spent) -> spent > (budgets[cat] ?: 0.0) }
            .keys

        if (exceeded.isNotEmpty()) {
            "Budget Alert: Exceeded monthly limit for ${exceeded.joinToString(", ")}. Trim discretionary expenditures to restore your credit health score."
        } else {
            "Bravo! All of your expense categories are fully compliant with set budgets. Your compounding superpower is active!"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Track category limits to maintain institutional-grade credit score.")

    private fun loadCategoryBudgets() {
        val budgets = mutableMapOf<String, Double>()
        val defaults = mapOf(
            "Groceries" to 12000.0,
            "Entertainment" to 6000.0,
            "Utilities" to 8000.0,
            "Rent" to 30000.0,
            "Transportation" to 5000.0,
            "Shopping" to 10000.0,
            "Dining Out" to 7000.0,
            "Health/Medical" to 5000.0,
            "Investments" to 25000.0,
            "Others" to 5000.0
        )
        defaults.forEach { (cat, defaultLimit) ->
            val saved = sharedPrefs.getString("budget_limit_$cat", null)
            if (saved != null) {
                budgets[cat] = saved.toDoubleOrNull() ?: defaultLimit
            } else {
                budgets[cat] = defaultLimit
                sharedPrefs.edit().putString("budget_limit_$cat", defaultLimit.toString()).apply()
            }
        }
        _categoryBudgets.value = budgets
    }

    fun setCategoryBudget(category: String, limit: Double) {
        sharedPrefs.edit().putString("budget_limit_$category", limit.toString()).apply()
        val updated = _categoryBudgets.value.toMutableMap()
        updated[category] = limit
        _categoryBudgets.value = updated
    }

    init {
        loadCategoryBudgets()
    }

    // --- Configuration State ---
    val isDarkMode = MutableStateFlow(sharedPrefs.getBoolean("dark_mode", true))
    val currencySymbol = MutableStateFlow(sharedPrefs.getString("currency", "₹") ?: "₹")
    val notificationsEnabled = MutableStateFlow(sharedPrefs.getBoolean("notifications", true))

    // --- AI Chat State ---
    val chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("ai", "Hello! I am your premium AI Financial Assistant. Ask me how to maximize your investments, structure a systematic retirement fund, calculate difficult taxes, or budget your income!")
        )
    )
    val isAiLoading = MutableStateFlow(false)

    // --- Aggregated Financial States for Premium Dashboard ---
    val totalWealth = budgetTransactions.map { list ->
        val incomes = list.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expenses = list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val balance = incomes - expenses
        // Fallback to high-end default so dashboard looks premium on first open
        if (list.isEmpty()) 735000.0 else balance
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 735000.0)

    val monthlyInvestment = budgetTransactions.map { list ->
        val investments = list.filter { it.category == "Investment" || it.category == "Mutual Fund" || it.category == "SIP" }.sumOf { it.amount }
        if (list.isEmpty()) 25000.0 else investments
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25000.0)

    val estimatedFutureValue = combine(totalWealth, monthlyInvestment) { wealth, monthly ->
        // Project 15 years at 12% compounding rate
        val years = 15
        val rate = 0.12
        val months = years * 12
        val monthlyRate = rate / 12
        val sipPart = monthly * (((1 + monthlyRate).pow(months) - 1) / monthlyRate) * (1 + monthlyRate)
        val principalPart = wealth * (1 + monthlyRate).pow(months)
        sipPart + principalPart
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 16428000.0)

    val financialHealthScore = combine(budgetTransactions, categoryBudgets) { list, budgets ->
        if (list.isEmpty()) {
            82 // Standard default premium score
        } else {
            val totalIncome = list.filter { it.type == "INCOME" }.sumOf { it.amount }
            val totalExpense = list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
            if (totalIncome <= 0) {
                35
            } else {
                val savingsRatio = (totalIncome - totalExpense) / totalIncome
                val investmentRatio = list.filter { it.category == "Investment" || it.category == "SIP" || it.category == "Investments" }.sumOf { it.amount } / totalIncome
                
                var score = 40 // Base floor
                score += (savingsRatio * 40).toInt().coerceIn(0, 40)
                score += (investmentRatio * 20).toInt().coerceIn(0, 20)
                
                // Subtract penalty for budget violations
                var budgetPenalty = 0
                val expenseByCategory = list.filter { it.type == "EXPENSE" }
                    .groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }

                expenseByCategory.forEach { (cat, spent) ->
                    val limit = budgets[cat] ?: 0.0
                    if (limit > 0.0) {
                        val ratio = spent / limit
                        if (ratio > 1.0) {
                            budgetPenalty += 8 // Exceeded limit is severe
                        } else if (ratio >= 0.85) {
                            budgetPenalty += 3 // Approaching limit warning
                        }
                    }
                }
                
                score = (score - budgetPenalty).coerceIn(10, 100)
                score
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 82)

    // --- Action Handlers ---

    fun toggleDarkMode() {
        val next = !isDarkMode.value
        isDarkMode.value = next
        sharedPrefs.edit().putBoolean("dark_mode", next).apply()
    }

    fun setCurrency(symbol: String) {
        currencySymbol.value = symbol
        sharedPrefs.edit().putString("currency", symbol).apply()
    }

    fun toggleNotifications() {
        val next = !notificationsEnabled.value
        notificationsEnabled.value = next
        sharedPrefs.edit().putBoolean("notifications", next).apply()
    }

    // --- Room Database Integrations ---

    fun saveCalculation(calcType: String, title: String, inputs: String, outputs: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertHistory(
                HistoryEntity(
                    calcType = calcType,
                    title = title,
                    inputs = inputs,
                    outputs = outputs,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleFavorite(historyItem: HistoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateHistory(historyItem.copy(isFavorite = !historyItem.isFavorite))
        }
    }

    fun renameHistory(historyItem: HistoryEntity, newTitle: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateHistory(historyItem.copy(title = newTitle))
        }
    }

    fun deleteHistory(historyItem: HistoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteHistory(historyItem)
        }
    }

    fun addBudgetTransaction(type: String, category: String, amount: Double, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTransaction(
                BudgetEntity(
                    type = type,
                    category = category,
                    amount = amount,
                    notes = notes,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteBudgetTransaction(item: BudgetEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(item)
        }
    }

    fun resetTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllTransactions()
        }
    }

    // --- AI Assistant Chat API ---

    fun sendAiMessage(message: String) {
        if (message.isBlank()) return
        
        // Append user chat message
        val updatedMessageList = chatMessages.value.toMutableList()
        updatedMessageList.add(ChatMessage("user", message))
        chatMessages.value = updatedMessageList
        isAiLoading.value = true

        viewModelScope.launch(Dispatchers.IO) {
            // Convert app history matches to network-friendly format
            val apiHistoryList = updatedMessageList.takeLast(10).map { msg ->
                Content(
                    role = if (msg.sender == "ai") "model" else "user",
                    parts = listOf(Part(text = msg.text))
                )
            }
            
            val response = GeminiClient.getFinancialAdvice(prompt = message, history = apiHistoryList)
            
            viewModelScope.launch(Dispatchers.Main) {
                val finalMessageList = chatMessages.value.toMutableList()
                finalMessageList.add(ChatMessage("ai", response))
                chatMessages.value = finalMessageList
                isAiLoading.value = false
            }
        }
    }

    fun clearChat() {
        chatMessages.value = listOf(
            ChatMessage("ai", "Hello! Let me know if you need investment guidance, tax slab comparisons, or compound interest advice!")
        )
    }

    // --- Calculator Mathematical Formulations ---

    // 1. SIP Formulations
    fun calculateSip(monthlyInvest: Double, rate: Double, years: Double): Triple<Double, Double, Double> {
        val months = (years * 12).toInt()
        val r = rate / 12 / 100
        val totalInvested = monthlyInvest * months
        val futureValue = if (r > 0) {
            monthlyInvest * (((1 + r).pow(months) - 1) / r) * (1 + r)
        } else {
            totalInvested
        }
        val wealthGained = (futureValue - totalInvested).coerceAtLeast(0.0)
        return Triple(totalInvested, wealthGained, futureValue)
    }

    // 2. EMI Formulations
    fun calculateEmi(loanAmount: Double, interestRate: Double, tenureYears: Double): Triple<Double, Double, Double> {
        val months = tenureYears * 12
        val r = interestRate / 12 / 100
        val emi = if (r > 0) {
            (loanAmount * r * (1 + r).pow(months)) / ((1 + r).pow(months) - 1)
        } else {
            loanAmount / months
        }
        val totalPayment = emi * months
        val totalInterest = (totalPayment - loanAmount).coerceAtLeast(0.0)
        return Triple(emi, totalInterest, totalPayment)
    }

    // 3. FD Formulations (India Quarterly Compounding)
    fun calculateFd(depositAmount: Double, interestRate: Double, durationYears: Double): Pair<Double, Double> {
        val compoundingPeriodsPerYear = 4 // Quarterly
        val maturityValue = depositAmount * (1 + (interestRate / 100 / compoundingPeriodsPerYear)).pow(compoundingPeriodsPerYear * durationYears)
        val interestEarned = (maturityValue - depositAmount).coerceAtLeast(0.0)
        return Pair(maturityValue, interestEarned)
    }

    // 4. RD Formulations (Monthly investments compounding quarterly)
    fun calculateRd(monthlyDeposit: Double, interestRate: Double, durationYears: Double): Pair<Double, Double> {
        val months = (durationYears * 12).toInt()
        val r = interestRate / 100
        var maturityValue = 0.0
        // standard post office RD compounding quarterly:
        for (i in 1..months) {
            val remainingMonths = months - i + 1
            val compoundingPower = remainingMonths / 3.0 // 4 times a year means each quarter is 3 months
            val futVal = monthlyDeposit * (1 + r / 4).pow(compoundingPower)
            maturityValue += futVal
        }
        val interestEarned = (maturityValue - (monthlyDeposit * months)).coerceAtLeast(0.0)
        return Pair(maturityValue, interestEarned)
    }

    // 5. SWP (Withdrawal) Formulations
    fun calculateSwp(totalCorpus: Double, withdrawalMonthly: Double, expectedReturn: Double, years: Double): Triple<Double, Double, Double> {
        val months = (years * 12).toInt()
        val r = expectedReturn / 12 / 100
        var remainingBalance = totalCorpus
        var totalWithdrawn = 0.0
        
        for (m in 1..months) {
            if (remainingBalance > 0) {
                // growth
                remainingBalance *= (1 + r)
                // deduct withdrawal
                if (remainingBalance >= withdrawalMonthly) {
                    remainingBalance -= withdrawalMonthly
                    totalWithdrawn += withdrawalMonthly
                } else {
                    totalWithdrawn += remainingBalance
                    remainingBalance = 0.0
                }
            }
        }
        return Triple(totalCorpus, totalWithdrawn, remainingBalance)
    }

    // 6. Retirement Planner
    fun calculateRetirement(currentAge: Double, retirementAge: Double, monthlySavings: Double, expectedReturn: Double): Pair<Double, Double> {
        val yearsToRetire = (retirementAge - currentAge).coerceAtLeast(0.0)
        val sipResult = calculateSip(monthlySavings, expectedReturn, yearsToRetire)
        val corpus = sipResult.third
        // Assume conservative 5% Safe Withdrawal Rate (SWR) on retirement to supply stable monthly annuity
        val monthlyAnnuity = (corpus * 0.05) / 12
        return Pair(corpus, monthlyAnnuity)
    }

    // 7. Compound Interest Formulations
    fun calculateCompoundInterest(principal: Double, rate: Double, timeYears: Double, frequency: Int = 12): Pair<Double, Double> {
        val amount = principal * (1 + (rate / 100 / frequency)).pow(frequency * timeYears)
        val totalGain = (amount - principal).coerceAtLeast(0.0)
        return Pair(amount, totalGain)
    }

    // 8. Tax Engine India FY 2024-25 (New Income Tax Regime details)
    fun calculateIndiaTax(annualIncome: Double, oldRegime: Boolean = false): Triple<Double, Double, Double> {
        val standardDeduction = 75000.0
        val taxableIncome = (annualIncome - standardDeduction).coerceAtLeast(0.0)
        var tax = 0.0
        
        if (oldRegime) {
            // Minimal simple slab simulation for comparison
            tax = when {
                taxableIncome <= 250000 -> 0.0
                taxableIncome <= 500000 -> (taxableIncome - 250000) * 0.05
                taxableIncome <= 1000000 -> 12500 + (taxableIncome - 500000) * 0.2
                else -> 112500 + (taxableIncome - 1000000) * 0.3
            }
        } else {
            // Budget 24-25 Slabs New Regime:
            // 0 - 3L: Nil
            // 3 - 7L: 5% (with rebate up to 7L, if taxable income <= 7L, tax rebate under 87A covers it!)
            // 7 - 10L: 10%
            // 10 - 12L: 15%
            // 12 - 15L: 20%
            // > 15L: 30%
            if (taxableIncome <= 700000) {
                tax = 0.0 // Full rebate under Section 87A New Regime!
            } else {
                val slabLimits = listOf(300000.0, 700000.0, 1000000.0, 1200000.0, 1500000.0)
                val slabRates = listOf(0.05, 0.10, 0.15, 0.20, 0.30)
                
                var prevLimit = 300000.0
                var remIncome = taxableIncome - 300000.0
                
                for (i in slabLimits.indices) {
                    val currentLimit = slabLimits[i]
                    val slabSize = currentLimit - prevLimit
                    val rate = slabRates[i]
                    
                    if (remIncome <= 0) break
                    
                    val incomeInSlab = if (i == slabLimits.lastIndex) remIncome else minOf(remIncome, slabSize)
                    tax += incomeInSlab * rate
                    remIncome -= incomeInSlab
                    prevLimit = currentLimit
                }
            }
        }
        val cess = tax * 0.04
        val totalTax = tax + cess
        val netTakeHome = (annualIncome - totalTax).coerceAtLeast(0.0)
        return Triple(totalTax, cess, netTakeHome)
    }
}

// --- Factory Provider with boilerplate elimination ---

class FinanceViewModelFactory(
    private val application: Application,
    private val repository: FinanceRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class representation")
    }
}
