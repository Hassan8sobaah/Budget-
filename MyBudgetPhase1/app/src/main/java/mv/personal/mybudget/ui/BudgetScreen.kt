package mv.personal.mybudget.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import mv.personal.mybudget.data.*
import mv.personal.mybudget.domain.Calculations
import java.text.NumberFormat
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max

private val Ink = Color(0xFF2E3B4E)
private val Muted = Color(0xFF7A8899)
private val Mint = Color(0xFFDDF3E8)
private val Sky = Color(0xFFDCEBFA)
private val Pink = Color(0xFFFFE4EC)
private val Lavender = Color(0xFFEDE4FF)
private val Green = Color(0xFF2F7D5B)
private val Blue = Color(0xFF34699A)
private val DateFormat =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun money(value: Long): String =
    NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(value / 100.0)

@Composable
fun BudgetScreen(
    vm: BudgetViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    val budget by vm.budget.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val categories by vm.categories.collectAsState()
    val shops by vm.shops.collectAsState()
    val month by vm.selectedMonth.collectAsState()

    var dialog by remember { mutableStateOf("") }
    var selected by remember {
        mutableStateOf<TransactionEntity?>(null)
    }

    val today = LocalDate.now()
    val effectiveDay =
        if (YearMonth.from(today) == month) {
            today
        } else {
            month.atEndOfMonth()
        }

    val spent = transactions.sumOf { it.amount }
    val budgetAmount = budget?.amount ?: 0L

    val stats = Calculations.calculate(
        budgetAmount,
        spent,
        effectiveDay
    )

    val dark = isSystemInDarkTheme()

    val background = if (dark) {
        Color(0xFF14222B)
    } else {
        Color(0xFFF1FBF6)
    }

    val surface = if (dark) {
        Color(0xFF1B2A35)
    } else {
        Color.White.copy(alpha = 0.88f)
    }

    val textColor = if (dark) {
        Color(0xFFE8F1F7)
    } else {
        Ink
    }

    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                background = background,
                surface = surface,
                onSurface = textColor,
                primary = Color(0xFF8FD6B4)
            )
        } else {
            lightColorScheme(
                background = background,
                surface = surface,
                onSurface = textColor,
                primary = Green
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        if (dark) {
                            listOf(
                                Color(0xFF14222B),
                                Color(0xFF1A2640)
                            )
                        } else {
                            listOf(
                                Color(0xFFF1FBF6),
                                Color(0xFFF6FAFF),
                                Color(0xFFFDF4F8)
                            )
                        }
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 26.dp,
                    bottom = 110.dp
                ),
                verticalArrangement =
                    Arrangement.spacedBy(20.dp)
            ) {

                // HEADER
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "My Budget",
                                style = MaterialTheme
                                    .typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                month.format(
                                    DateTimeFormatter.ofPattern(
                                        "MMMM yyyy"
                                    )
                                ),
                                color = Muted
                            )
                        }

                        Surface(
                            onClick = { dialog = "budget" },
                            shape = RoundedCornerShape(24.dp),
                            color = Mint,
                            border = BorderStroke(
                                1.dp,
                                Green.copy(alpha = 0.20f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 10.dp
                                ),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Text(
                                    "Budget: ${money(budgetAmount)} MVR",
                                    color = Green,
                                    fontSize = 12.sp
                                )

                                Spacer(Modifier.width(6.dp))

                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription =
                                        "Edit budget",
                                    tint = Green,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // MAIN BUDGET CARD
                item {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 5.dp
                        )
           
