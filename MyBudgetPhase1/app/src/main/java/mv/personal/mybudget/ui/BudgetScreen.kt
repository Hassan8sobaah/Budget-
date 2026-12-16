package mv.personal.mybudget.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import mv.personal.mybudget.data.*
import mv.personal.mybudget.domain.Calculations
import java.text.NumberFormat
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max

// ---------- Palette (light only) ----------
private val Ink = Color(0xFF2E3B4E)
private val Muted = Color(0xFF7A8899)
private val Mint = Color(0xFFDDF3E8)
private val Sky = Color(0xFFDCEBFA)
private val Pink = Color(0xFFFFE4EC)
private val Lavender = Color(0xFFEDE4FF)
private val Green = Color(0xFF2F7D5B)
private val Blue = Color(0xFF34699A)
private val Rose = Color(0xFFB0476A)
private val Purple = Color(0xFF7851A9)
private val Warn = Color(0xFFB4531F)
private val GridLine = Color(0xFFE6EDF5)
private val CardWhite = Color.White.copy(alpha = 0.92f)

private val DateFormat =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun money(value: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(value / 100.0)
}

private fun moneyShort(value: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }.format(value / 100.0)
}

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

    // Always light, ignores phone dark mode
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onSurface = Ink,
            onBackground = Ink
        )
    ) {
        CompositionLocalProvider(LocalContentColor provides Ink) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFF1FBF6),
                                Color(0xFFF6FAFF),
                                Color(0xFFFDF4F8)
                            )
                        )
                    )
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 16.dp,
                        bottom = 120.dp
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "My Budget",
                                    style = MaterialTheme
                                        .typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink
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
                                        contentDescription = "Edit budget",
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
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = CardWhite,
                                contentColor = Ink
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 5.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Spent", color = Muted)
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "MVR ${money(spent)}",
                                            style = MaterialTheme
                                                .typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Ink
                                        )
                                    }

                                    Column(
                                        horizontalAlignment =
                                            Alignment.End
                                    ) {
                                        Text(
                                            "MVR ${money(stats.remaining)}",
                                            color = if (
                                                stats.remaining < 0
                                            ) Warn else Green,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Remains",
                                            color = Muted,
                                            fontSize = 12.sp
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Surface(
                                            color = if (
                                                stats.usedFraction >= 0.8f
                                            ) Color(0xFFFFEFE3) else Sky,
                                            shape =
                                                RoundedCornerShape(20.dp)
                                        ) {
                                            Text(
                                                "${(stats.percentRemaining * 100).toInt()}% Remaining",
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp
                                                ),
                                                fontSize = 11.sp,
                                                color = if (
                                                    stats.usedFraction >= 0.8f
                                                ) Warn else Blue
                                            )
                                        }
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { stats.usedFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    color = if (
                                        stats.usedFraction >= 0.8f
                                    ) Color(0xFFE9B188)
                                    else Color(0xFF9ED8BA),
                                    trackColor = Color(0xFFEEF9F3)
                                )

                                HorizontalDivider(color = GridLine)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween,
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Trend",
                                        fontWeight = FontWeight.Bold,
                                        color = Ink
                                    )
                                    Row(
                                        verticalAlignment =
                                            Alignment.CenterVertically,
                                        horizontalArrangement =
                                            Arrangement.spacedBy(12.dp)
                                    ) {
                                        LegendDot(
                                            "Spent",
                                            Color(0xFF7FD1AE)
                                        )
                                        LegendDot(
                                            "Forecast",
                                            Color(0xFF7FB6E8)
                                        )
                                    }
                                }

                                TrendChart(
                                    transactions = transactions,
                                    month = month,
                                    today = effectiveDay,
                                    forecast = stats.forecastEnd,
                                    budget = budgetAmount
                                )
                            }
                        }
                    }

                    // DAILY AVERAGE + RECOMMENDED (same height)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement =
                                Arrangement.spacedBy(14.dp)
                        ) {
                            StatTile(
                                label = "Daily Average",
                                value = stats.dailyAverage,
                                color = Mint,
                                accent = Green,
                                icon = Icons.Outlined.DateRange,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = "Daily Recommended",
                                value = stats.dailyRecommended,
                                color = Sky,
                                accent = Blue,
                                icon =
                                    Icons.Outlined.AccountBalanceWallet,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // QUICK ACTIONS (all tiles same size)
                    item {
                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "Quick Actions",
                                style = MaterialTheme
                                    .typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Ink
                            )

                            val actions = listOf(
                                listOf(
                                    "Add Spend",
                                    "Scan Bill",
                                    "Paid SMS"
                                ),
                                listOf(
                                    "Price Search",
                                    "Shopping List",
                                    "Budget"
                                ),
                                listOf("Report")
                            )

                            actions.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(10.dp)
                                ) {
                                    row.forEach { label ->
                                        ActionTile(
                                            label = label,
                                            modifier =
                                                Modifier.weight(1f),
                                            onClick = {
                                                when (label) {
                                                    "Add Spend" ->
                                                        dialog = "add"

                                                    "Budget" ->
                                                        dialog = "budget"

                                                    "Paid SMS" -> {
                                                        val opened =
                                                            runCatching {
                                                                val target =
                                                                    Class.forName(
                                                                        "mv.personal.mybudget.sms.PaidSmsActivity"
                                                                    )
                                                                context.startActivity(
                                                                    Intent(
                                                                        context,
                                                                        target
                                                                    )
                                                                )
                                                            }.isSuccess

                                                        if (!opened) {
                                                            dialog = "later"
                                                        }
                                                    }

                                                    else ->
                                                        dialog = "later"
                                                }
                                            }
                                        )
                                    }

                                    repeat(3 - row.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // CATEGORY HEADING
                    item {
                        Text(
                            "Spending by Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Ink
                        )
                    }

                    // CATEGORY CARD
                    item {
                        val totals = categories.map { category ->
                            category to transactions
                                .filter { it.categoryId == category.id }
                                .sumOf { it.amount }
                        }
                            .filter { it.second > 0L }
                            .sortedByDescending { it.second }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = CardWhite,
                                contentColor = Ink
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(14.dp)
                            ) {
                                if (totals.isEmpty()) {
                                    Text(
                                        "No category spending yet",
                                        color = Muted
                                    )
                                }

                                totals.forEach { (category, amount) ->
                                    val color =
                                        categoryColor(category.name)

                                    Row(
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .background(
                                                    color.copy(alpha = 0.20f),
                                                    CircleShape
                                                ),
                                            contentAlignment =
                                                Alignment.Center
                                        ) {
                                            Icon(
                                                categoryIcon(category.name),
                                                contentDescription = null,
                                                tint = color,
                                                modifier =
                                                    Modifier.size(18.dp)
                                            )
                                        }

                                        Spacer(Modifier.width(10.dp))

                                        Text(
                                            category.name,
                                            modifier = Modifier.weight(1f),
                                            color = Ink
                                        )

                                        Column(
                                            horizontalAlignment =
                                                Alignment.End
                                        ) {
                                            Text(
                                                "MVR ${money(amount)}",
                                                fontSize = 12.sp,
                                                color = Ink
                                            )
                                            Spacer(Modifier.height(5.dp))
                                            LinearProgressIndicator(
                                                progress = {
                                                    (
                                                        amount.toFloat() /
                                                            max(1L, spent)
                                                    ).coerceIn(0f, 1f)
                                                },
                                                modifier = Modifier
                                                    .width(110.dp)
                                                    .height(6.dp)
                                                    .clip(
                                                        RoundedCornerShape(
                                                            6.dp
                                                        )
                                                    ),
                                                color = color,
                                                trackColor = GridLine
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // RECENT SPENDING HEADING
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Text(
                                "Recent Spending",
                                style = MaterialTheme
                                    .typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Ink
                            )
                            Text(
                                "Latest 8",
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (transactions.isEmpty()) {
                        item {
                            Text(
                                "No spending yet. Tap Add Spend to begin.",
                                color = Muted
                            )
                        }
                    }

                    // TRANSACTION ROWS
                    items(
                        transactions.take(8),
                        key = { it.id }
                    ) { transaction ->
                        Card(
                            onClick = {
                                selected = transaction
                                dialog = "edit"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = CardWhite,
                                contentColor = Ink
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Mint, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.ShoppingBag,
                                        contentDescription = null,
                                        tint = Green
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        transaction.shopNameRaw,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = Ink
                                    )

                                    val date = Instant
                                        .ofEpochMilli(transaction.dateTime)
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDate()

                                    val category =
                                        categories.firstOrNull {
                                            it.id == transaction.categoryId
                                        }?.name ?: "Other"

                                    Text(
                                        "$date · $category",
                                        color = Muted,
                                        fontSize = 12.sp
                                    )

                                    if (transaction.billId != null) {
                                        Text(
                                            "Bill attached",
                                            color = Green,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Text(
                                    "-${money(transaction.amount)} MVR",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Ink
                                )
                            }
                        }
                    }
                }

                // FLOATING NAVIGATION
                FloatingNavigation(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    onHome = {},
                    onShopping = { dialog = "later" },
                    onScan = { dialog = "later" },
                    onPrices = { dialog = "later" },
                    onReport = { dialog = "later" }
                )
            }
        }

        // DIALOGS
        when (dialog) {
            "budget" -> MoneyDialog(
                title = "Monthly budget",
                initial = budget?.amount?.let(::money) ?: "",
                onDismiss = { dialog = "" },
                onSave = {
                    vm.saveBudget(it)
                    dialog = ""
                }
            )

            "add" -> SpendDialog(
                categories = categories,
                shops = shops,
                onDismiss = { dialog = "" },
                onSave = { amount, shop, category, date ->
                    vm.add(amount, shop, category, date)
                    dialog = ""
                }
            )

            "edit" -> selected?.let { transaction ->
                EditDialog(
                    transaction = transaction,
                    categories = categories,
                    onDismiss = { dialog = "" },
                    onSave = {
                        vm.update(it)
                        dialog = ""
                    },
                    onDelete = {
                        vm.delete(transaction)
                        dialog = ""
                    }
                )
            }

            "later" -> AlertDialog(
                onDismissRequest = { dialog = "" },
                title = { Text("Coming in a later phase") },
                text = {
                    Text(
                        "This feature is being developed. " +
                            "Your existing budget data is safe."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { dialog = "" }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 14.dp, height = 3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(label, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun StatTile(
    label: String,
    value: Long,
    color: Color,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier
) {
    Card(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = Ink
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.20f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    label,
                    fontSize = 12.sp,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                "MVR ${money(value)}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActionTile(
    label: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val color = when (label) {
        "Add Spend" -> Pink
        "Paid SMS", "Budget" -> Mint
        "Shopping List" -> Lavender
        else -> Sky
    }

    val accent = when (label) {
        "Add Spend" -> Rose
        "Shopping List" -> Purple
        "Paid SMS", "Budget" -> Green
        else -> Blue
    }

    val icon = when (label) {
        "Add Spend" -> Icons.Outlined.AddCircle
        "Scan Bill" -> Icons.Outlined.Receipt
        "Paid SMS" -> Icons.Outlined.Message
        "Price Search" -> Icons.Outlined.LocalOffer
        "Shopping List" -> Icons.Outlined.ShoppingBasket
        "Budget" -> Icons.Outlined.AccountBalanceWallet
        else -> Icons.Outlined.BarChart
    }

    Card(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = Ink
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.18f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                label,
                color = Ink,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun categoryColor(name: String): Color {
    return when (name.lowercase()) {
        "food" -> Color(0xFF7FC7A5)
        "shopping" -> Color(0xFFE89BBB)
        "transport" -> Color(0xFF86B9E5)
        "bills" -> Color(0xFFB7A1E6)
        "health" -> Color(0xFFE7B78E)
        else -> Color(0xFFB7A1E6)
    }
}

private fun categoryIcon(name: String): ImageVector {
    return when (name.lowercase()) {
        "food" -> Icons.Outlined.Restaurant
        "shopping" -> Icons.Outlined.ShoppingBag
        "transport" -> Icons.Outlined.DirectionsBus
        "bills" -> Icons.Outlined.Receipt
        "health" -> Icons.Outlined.FavoriteBorder
        else -> Icons.Outlined.MoreHoriz
    }
}

@Composable
private fun FloatingNavigation(
    modifier: Modifier = Modifier,
    onHome: () -> Unit,
    onShopping: () -> Unit,
    onScan: () -> Unit,
    onPrices: () -> Unit,
    onReport: () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color.White.copy(alpha = 0.97f),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationItem("Home", Icons.Outlined.Home, true, onHome)
            NavigationItem(
                "Shopping",
                Icons.Outlined.ShoppingBasket,
                false,
                onShopping
            )
            NavigationItem(
                "Scan",
                Icons.Outlined.CenterFocusStrong,
                false,
                onScan
            )
            NavigationItem(
                "Prices",
                Icons.Outlined.LocalOffer,
                false,
                onPrices
            )
            NavigationItem(
                "Report",
                Icons.Outlined.BarChart,
                false,
                onReport
            )
        }
    }
}

@Composable
private fun RowScope.NavigationItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(
                    if (selected) Mint else Color.Transparent,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) Green else Muted,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            label,
            fontSize = 10.sp,
            color = if (selected) Green else Muted,
            maxLines = 1
        )
    }
}

@Composable
private fun TrendChart(
    transactions: List<TransactionEntity>,
    month: YearMonth,
    today: LocalDate,
    forecast: Long,
    budget: Long
) {
    val days = month.lengthOfMonth()
    val currentDay = today.dayOfMonth.coerceIn(1, days)
    val daily = LongArray(days)

    transactions.forEach { transaction ->
        val date = Instant.ofEpochMilli(transaction.dateTime)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        if (YearMonth.from(date) == month) {
            daily[date.dayOfMonth - 1] += transaction.amount
        }
    }

    var running = 0L
    val cumulative = daily.map {
        running += it
        running
    }

    val ceiling = max(
        1L,
        max(
            budget,
            max(forecast, cumulative.maxOrNull() ?: 0L)
        )
    )

    val chartHeight = 150.dp
    val labelWidth = 62.dp

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(chartHeight)
            ) {
                val width = size.width
                val height = size.height

                fun point(index: Int, amount: Long): Offset {
                    return Offset(
                        x = index * width / max(1, days - 1),
                        y = height * (
                            1f - amount.toFloat() / ceiling.toFloat()
                        )
                    )
                }

                // grid lines
                for (i in 0..3) {
                    val y = height * i / 3
                    drawLine(
                        color = GridLine,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // spent line
                val path = Path()
                for (i in 0 until currentDay) {
                    val p = point(i, cumulative[i])
                    if (i == 0) path.moveTo(p.x, p.y)
                    else path.lineTo(p.x, p.y)
                }

                drawPath(
                    path = path,
                    color = Color(0xFF7FD1AE),
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                val current = point(
                    currentDay - 1,
                    cumulative[currentDay - 1]
                )

                // today marker line
                drawLine(
                    color = Color.Gray.copy(alpha = 0.35f),
                    start = Offset(current.x, 0f),
                    end = Offset(current.x, height),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(5f, 6f)
                    )
                )

                // forecast dashes
                if (currentDay < days) {
                    val end = point(days - 1, forecast)
                    for (i in 0 until 20 step 2) {
                        val a = i / 20f
                        val b = (i + 1) / 20f
                        drawLine(
                            color = Color(0xFF7FB6E8),
                            start = Offset(
                                current.x + (end.x - current.x) * a,
                                current.y + (end.y - current.y) * a
                            ),
                            end = Offset(
                                current.x + (end.x - current.x) * b,
                                current.y + (end.y - current.y) * b
                            ),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }

                drawCircle(
                    color = Color(0xFF7FD1AE),
                    radius = 5.dp.toPx(),
                    center = current
                )
            }

            // Y axis labels
            Column(
                modifier = Modifier
                    .width(labelWidth)
                    .height(chartHeight),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                for (i in 3 downTo 0) {
                    Text(
                        "${moneyShort(ceiling * i / 3)} MVR",
                        fontSize = 10.sp,
                        color = Muted,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }
        }

        // X axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = labelWidth),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(1, 11, 21, days).distinct().forEach {
                Text(
                    "%02d/%02d".format(it, month.monthValue),
                    fontSize = 10.sp,
                    color = Muted
                )
            }
        }
    }
}

@Composable
private fun MoneyDialog(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var amount by remember(initial) { mutableStateOf(initial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutField(amount, { amount = it }, "MVR amount", true)
        },
        confirmButton = {
            TextButton(
                enabled = BudgetViewModel.parseMoney(amount) != null,
                onClick = { onSave(amount) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun OutField(
    value: String,
    change: (String) -> Unit,
    label: String,
    numeric: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = change,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) {
                KeyboardType.Decimal
            } else {
                KeyboardType.Text
            }
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CategoryPicker(
    categories: List<CategoryEntity>,
    selected: Long?,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        TextButton(onClick = { expanded = true }) {
            Text(
                "Category: ${
                    categories.firstOrNull { it.id == selected }?.name
                        ?: "Other"
                }"
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = {
                        onSelect(category.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SpendDialog(
    categories: List<CategoryEntity>,
    shops: List<ShopEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, Long?, LocalDateTime) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var shop by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<Long?>(null) }
    var date by remember {
        mutableStateOf(LocalDateTime.now().format(DateFormat))
    }

    val parsed = runCatching {
        LocalDateTime.parse(date, DateFormat)
    }.getOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Spend") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutField(
                    amount,
                    { amount = it },
                    "Amount (MVR)",
                    true
                )

                OutField(
                    shop,
                    { newShop ->
                        shop = newShop
                        category = shops.firstOrNull {
                            it.normalizedName ==
                                newShop.trim().lowercase()
                        }?.defaultCategoryId
                    },
                    "Shop name"
                )

                CategoryPicker(categories, category) {
                    category = it
                }

                OutField(
                    date,
                    { date = it },
                    "Date/time yyyy-MM-dd HH:mm"
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled =
                    BudgetViewModel.parseMoney(amount) != null &&
                        parsed != null,
                onClick = {
                    parsed?.let { onSave(amount, shop, category, it) }
                }
            ) {
                Text("Save Spend")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditDialog(
    transaction: TransactionEntity,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit,
    onDelete: () -> Unit
) {
    var amount by remember(transaction.id) {
        mutableStateOf(money(transaction.amount))
    }

    var shop by remember(transaction.id) {
        mutableStateOf(transaction.shopNameRaw)
    }

    var category by remember(transaction.id) {
        mutableStateOf(transaction.categoryId)
    }

    var date by remember(transaction.id) {
        mutableStateOf(
            Instant.ofEpochMilli(transaction.dateTime)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(DateFormat)
        )
    }

    val parsed = runCatching {
        LocalDateTime.parse(date, DateFormat)
    }.getOrNull()

    val parsedAmount = BudgetViewModel.parseMoney(amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Spending") },
        text = {
            Column {
                OutField(amount, { amount = it }, "Amount", true)
                OutField(shop, { shop = it }, "Shop")
                CategoryPicker(categories, category) {
                    category = it
                }
                OutField(date, { date = it }, "Date/time")

                TextButton(onClick = onDelete) {
                    Text("Delete transaction", color = Warn)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = parsedAmount != null && parsed != null,
                onClick = {
                    if (parsedAmount != null && parsed != null) {
                        onSave(
                            transaction.copy(
                                amount = parsedAmount,
                                shopNameRaw = shop,
                                categoryId = category,
                                dateTime = parsed
                                    .atZone(ZoneId.systemDefault())
                                    .toInstant()
                                    .toEpochMilli()
                            )
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
