package com.example.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class CalculatorMeta(
    val id: String,
    val name: String,
    val category: String, // "GROWTH", "DEBT", "TAX", "SAVINGS"
    val description: String,
    val primaryInputLabel: String,
    val primaryMin: Float,
    val primaryMax: Float,
    val primaryDefault: Float,
    val secondaryInputLabel: String,
    val secondaryMin: Float,
    val secondaryMax: Float,
    val secondaryDefault: Float,
    val tertiaryInputLabel: String,
    val tertiaryMin: Float,
    val tertiaryMax: Float,
    val tertiaryDefault: Float
) {
    // Dynamically assign standard Material Icons
    val icon: ImageVector
        get() = when (id) {
            "sip" -> Icons.Default.TrendingUp
            "emi" -> Icons.Default.AccountBalanceWallet
            "fd" -> Icons.Default.Lock
            "rd" -> Icons.Default.DateRange
            "mf" -> Icons.Default.Analytics
            "swp" -> Icons.Default.ArrowOutward
            "ret" -> Icons.Default.FilterList
            "goal" -> Icons.Default.Flag
            "ci" -> Icons.Default.ShowChart
            "si" -> Icons.Default.Percent
            "inf" -> Icons.Default.Waves
            "stock" -> Icons.Default.SignalCellularAlt
            "crypto" -> Icons.Default.CurrencyBitcoin
            "loan" -> Icons.Default.CreditCard
            "gst" -> Icons.Default.ReceiptLong
            "tax" -> Icons.Default.Domain
            else -> Icons.Default.Calculate
        }
}

object CalculatorCatalog {
    val calculators = listOf(
        CalculatorMeta(
            id = "sip",
            name = "SIP Calculator",
            category = "GROWTH",
            description = "Calculate regular systematic investment planning returns.",
            primaryInputLabel = "Monthly SIP Investment",
            primaryMin = 500f,
            primaryMax = 1000000f,
            primaryDefault = 10000f,
            secondaryInputLabel = "Expected Annual Return (p.a.)",
            secondaryMin = 1f,
            secondaryMax = 30f,
            secondaryDefault = 12f,
            tertiaryInputLabel = "Tenure duration (Years)",
            tertiaryMin = 1f,
            tertiaryMax = 40f,
            tertiaryDefault = 10f
        ),
        CalculatorMeta(
            id = "emi",
            name = "EMI Calculator",
            category = "DEBT",
            description = "Examine equated monthly installments for loans.",
            primaryInputLabel = "Total Loan Principal Amount",
            primaryMin = 10000f,
            primaryMax = 100000000f,
            primaryDefault = 2500000f,
            secondaryInputLabel = "Annual Rate of Interest",
            secondaryMin = 3f,
            secondaryMax = 24f,
            secondaryDefault = 8.5f,
            tertiaryInputLabel = "Repayment Loan Tenure",
            tertiaryMin = 1f,
            tertiaryMax = 30f,
            tertiaryDefault = 15f
        ),
        CalculatorMeta(
            id = "fd",
            name = "Fixed Deposit (FD)",
            category = "SAVINGS",
            description = "Calculate guaranteed fixed deposit maturity amounts.",
            primaryInputLabel = "Fixed Deposit Principal",
            primaryMin = 1000f,
            primaryMax = 50000000f,
            primaryDefault = 100000f,
            secondaryInputLabel = "Expected Annual Rate",
            secondaryMin = 2f,
            secondaryMax = 12f,
            secondaryDefault = 7.1f,
            tertiaryInputLabel = "Duration (Years)",
            tertiaryMin = 1f,
            tertiaryMax = 25f,
            tertiaryDefault = 5f
        ),
        CalculatorMeta(
            id = "rd",
            name = "Recurring Deposit (RD)",
            category = "SAVINGS",
            description = "Calculate maturity returns with recurring monthly deposits.",
            primaryInputLabel = "Monthly Recurring Deposit",
            primaryMin = 100f,
            primaryMax = 500000f,
            primaryDefault = 5000f,
            secondaryInputLabel = "Annual Interest Rate",
            secondaryMin = 2f,
            secondaryMax = 15f,
            secondaryDefault = 6.8f,
            tertiaryInputLabel = "Deposit Tenure (Years)",
            tertiaryMin = 1f,
            tertiaryMax = 20f,
            tertiaryDefault = 5f
        ),
        CalculatorMeta(
            id = "mf",
            name = "Mutual Fund returns",
            category = "GROWTH",
            description = "See estimated growth in one-time lump sum mutual funds.",
            primaryInputLabel = "Lump Sum Initial Principal",
            primaryMin = 1000f,
            primaryMax = 10000000f,
            primaryDefault = 50000f,
            secondaryInputLabel = "Expected Growth Return Rate",
            secondaryMin = 2f,
            secondaryMax = 35f,
            secondaryDefault = 15f,
            tertiaryInputLabel = "Holding Period (Years)",
            tertiaryMin = 1f,
            tertiaryMax = 35f,
            tertiaryDefault = 10f
        ),
        CalculatorMeta(
            id = "swp",
            name = "SWP Calculator",
            category = "GROWTH",
            description = "Examine regular payouts using Systematic Withdrawal Plan.",
            primaryInputLabel = "Initial Investment Corpus",
            primaryMin = 100000f,
            primaryMax = 500000000f,
            primaryDefault = 5000000f,
            secondaryInputLabel = "Monthly Systematic Withdrawal",
            secondaryMin = 1000f,
            secondaryMax = 100000f,
            secondaryDefault = 25000f,
            tertiaryInputLabel = "Annuity Horizon Period (Years)",
            tertiaryMin = 1f,
            tertiaryMax = 35f,
            tertiaryDefault = 15f
        ),
        CalculatorMeta(
            id = "ret",
            name = "Retirement Planner",
            category = "SAVINGS",
            description = "Estimate your required pension corpus and passive safety.",
            primaryInputLabel = "Current Age (In Years)",
            primaryMin = 18f,
            primaryMax = 59f,
            primaryDefault = 28f,
            secondaryInputLabel = "Target Retirement Age",
            secondaryMin = 40f,
            secondaryMax = 75f,
            secondaryDefault = 60f,
            tertiaryInputLabel = "Monthly Potential Savings",
            tertiaryMin = 1000f,
            tertiaryMax = 500000f,
            tertiaryDefault = 15000f
        ),
        CalculatorMeta(
            id = "goal",
            name = "Goal Planner",
            category = "SAVINGS",
            description = "Ensure targets for House, Car, Travel or Wedlock are funded.",
            primaryInputLabel = "Estimated Goal Price (Current)",
            primaryMin = 50000f,
            primaryMax = 500000000f,
            primaryDefault = 1500000f, // e.g. Car or Education
            secondaryInputLabel = "Time to target Goal (Years)",
            secondaryMin = 1f,
            secondaryMax = 25f,
            secondaryDefault = 5f,
            tertiaryInputLabel = "Compound Interest (Expected Rate %)",
            tertiaryMin = 3f,
            tertiaryMax = 25f,
            tertiaryDefault = 12f
        ),
        CalculatorMeta(
            id = "ci",
            name = "Compound Interest",
            category = "GROWTH",
            description = "Explore power of compounding with multiple frequencies.",
            primaryInputLabel = "Initial Principal Amount",
            primaryMin = 1000f,
            primaryMax = 100000000f,
            primaryDefault = 100000f,
            secondaryInputLabel = "Interest Rate per Annum",
            secondaryMin = 1f,
            secondaryMax = 30f,
            secondaryDefault = 10f,
            tertiaryInputLabel = "Time Investment Horizon (Yrs)",
            tertiaryMin = 1f,
            tertiaryMax = 45f,
            tertiaryDefault = 8f
        ),
        CalculatorMeta(
            id = "si",
            name = "Simple Interest",
            category = "SAVINGS",
            description = "A swift lookup tool for standard simple interest calculations.",
            primaryInputLabel = "Flat Principal Sum",
            primaryMin = 500f,
            primaryMax = 10000000f,
            primaryDefault = 50000f,
            secondaryInputLabel = "Rate of Interest",
            secondaryMin = 0.5f,
            secondaryMax = 24f,
            secondaryDefault = 8f,
            tertiaryInputLabel = "Yearly Term (Duration)",
            tertiaryMin = 1f,
            tertiaryMax = 20f,
            tertiaryDefault = 5f
        ),
        CalculatorMeta(
            id = "inf",
            name = "Inflation Calculator",
            category = "TAX",
            description = "Check raw purchasing power impact under nominal inflation.",
            primaryInputLabel = "Target Capital Sum",
            primaryMin = 1000f,
            primaryMax = 100000000f,
            primaryDefault = 100000f,
            secondaryInputLabel = "Average Inflation Rate %",
            secondaryMin = 1f,
            secondaryMax = 18f,
            secondaryDefault = 6f,
            tertiaryInputLabel = "Time Tenure Frame (Years)",
            tertiaryMin = 1f,
            tertiaryMax = 30f,
            tertiaryDefault = 10f
        ),
        CalculatorMeta(
            id = "stock",
            name = "Stock Capital Gains",
            category = "GROWTH",
            description = "Track share profits details, with simple tax metrics.",
            primaryInputLabel = "Purchase Buying Price",
            primaryMin = 1f,
            primaryMax = 50000f,
            primaryDefault = 250f,
            secondaryInputLabel = "Target Sales Selling Price",
            secondaryMin = 1f,
            secondaryMax = 60000f,
            secondaryDefault = 350f,
            tertiaryInputLabel = "Quantity of Shares",
            tertiaryMin = 1f,
            tertiaryMax = 10000f,
            tertiaryDefault = 500f
        ),
        CalculatorMeta(
            id = "crypto",
            name = "Crypto returns",
            category = "GROWTH",
            description = "Analyze returns with tax deductions (Flat 30% local tax on gains).",
            primaryInputLabel = "Buy Execution price",
            primaryMin = 10f,
            primaryMax = 15000000f,
            primaryDefault = 5000000f,
            secondaryInputLabel = "Sell execution Price",
            secondaryMin = 10f,
            secondaryMax = 20000000f,
            secondaryDefault = 6500000f,
            tertiaryInputLabel = "Crypto Token quantity",
            tertiaryMin = 0.001f,
            tertiaryMax = 100f,
            tertiaryDefault = 0.5f
        ),
        CalculatorMeta(
            id = "loan",
            name = "Loan Planner & Slabs",
            category = "DEBT",
            description = "Verify total interest vs principal breakdown payouts.",
            primaryInputLabel = "Total Debt Loan Principal",
            primaryMin = 5000f,
            primaryMax = 50000000f,
            primaryDefault = 500000f,
            secondaryInputLabel = "Interest Rate per Year",
            secondaryMin = 2f,
            secondaryMax = 22f,
            secondaryDefault = 9.5f,
            tertiaryInputLabel = "Year duration duration (Yrs)",
            tertiaryMin = 1f,
            tertiaryMax = 25f,
            tertiaryDefault = 5f
        ),
        CalculatorMeta(
            id = "gst",
            name = "GST Tax Calculator",
            category = "TAX",
            description = "Calculate CGST and SGST inclusive or exclusive amounts.",
            primaryInputLabel = "Invoice Base Value",
            primaryMin = 100f,
            primaryMax = 10000000f,
            primaryDefault = 25000f,
            secondaryInputLabel = "GST Slabs Rate %",
            secondaryMin = 5f,
            secondaryMax = 28f,
            secondaryDefault = 18f,
            tertiaryInputLabel = "Is Tax Inclusive? (1 = Yes, 0 = No)",
            tertiaryMin = 0f,
            tertiaryMax = 1f,
            tertiaryDefault = 0f
        ),
        CalculatorMeta(
            id = "tax",
            name = "New vs Old regime Tax",
            category = "TAX",
            description = "Comprehensive income-tax calculator for Indian tax files.",
            primaryInputLabel = "Gross Annual Income Amount",
            primaryMin = 250000f,
            primaryMax = 50000000f,
            primaryDefault = 1200000f,
            secondaryInputLabel = "Old Regime Comparison? (1 = Yes, 0 = No)",
            secondaryMin = 0f,
            secondaryMax = 1f,
            secondaryDefault = 0f,
            tertiaryInputLabel = "Other Deductions (for Old Regime)",
            tertiaryMin = 0f,
            tertiaryMax = 1000000f,
            tertiaryDefault = 150000f
        )
    )

    fun getById(id: String): CalculatorMeta {
        return calculators.firstOrNull { it.id == id } ?: calculators.first()
    }
}
