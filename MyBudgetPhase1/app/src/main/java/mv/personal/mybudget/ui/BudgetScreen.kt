package mv.personal.mybudget.ui

import androidx.compose.foundation.Canvas
 import androidx.compose.foundation.background
 import androidx.compose.foundation.isSystemInDarkTheme
 import androidx.compose.foundation.layout.*
 import androidx.compose.foundation.lazy.LazyColumn
 import androidx.compose.foundation.lazy.items
 import androidx.compose.foundation.shape.RoundedCornerShape
 import androidx.compose.foundation.text.KeyboardOptions
 import androidx.compose.material3.*
 import androidx.compose.runtime.*
 import androidx.compose.ui.Alignment
 import androidx.compose.ui.Modifier
 import androidx.compose.ui.geometry.Offset
 import androidx.compose.ui.graphics.Brush
 import androidx.compose.ui.graphics.Color
 import androidx.compose.ui.graphics.Path
 import androidx.compose.ui.graphics.PathEffect
 import androidx.compose.ui.graphics.StrokeCap
 import androidx.compose.ui.graphics.drawscope.Stroke
 import androidx.compose.ui.text.font.FontWeight
 import androidx.compose.ui.text.input.KeyboardType
 import androidx.compose.ui.unit.dp
 import androidx.compose.ui.unit.sp
 import androidx.hilt.navigation.compose.hiltViewModel
 import mv.personal.mybudget.data.CategoryEntity
 import mv.personal.mybudget.data.ShopEntity
 import mv.personal.mybudget.data.TransactionEntity
 import mv.personal.mybudget.domain.Calculations
 import java.text.NumberFormat
 import java.time.Instant
 import java.time.LocalDate
 import java.time.LocalDateTime
 import java.time.YearMonth
 import java.time.ZoneId
 import java.time.format.DateTimeFormatter
 import java.util.Locale
 import kotlin.math.max

private val ink = Color(0xFF2E3B4E)
 private val mint = Color(0xFFDDF3E8)
 private val sky = Color(0xFFDCEBFA)
 private val pink = Color(0xFFFFE4EC)
 private val dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun money(cents: Long): String =
 NumberFormat.getNumberInstance(Locale.US).apply {
 minimumFractionDigits = 2
 maximumFractionDigits = 2
 }.format(cents / 100.0)

@OptIn(ExperimentalMaterial3Api::class)
 @Composable
 fun BudgetScreen(vm: BudgetViewModel = hiltViewModel()) {
 val budget by vm.budget.collectAsState()
 val transactions by vm.transactions.collectAsState()
 val categories by vm.categories.collectAsState()
 val shops by vm.shops.collectAsState()
 val month by vm.selectedMonth.collectAsState()

 var dialog by remember { mutableStateOf("") }
 var selected by remember { mutableStateOf<TransactionEntity?>(null) }
 val today = LocalDate.now()
 val effectiveDay = if (YearMonth.from(today) == month) today else month.atEndOfMonth()
 val spent = transactions.sumOf { it.amount }
 val stats = Calculations.calculate(budget?.amount ?: 0L, spent, effectiveDay)
 val dark = isSystemInDarkTheme()
 val background = if (dark) Color(0xFF14222B) else Color(0xFFF1FBF6)
 val text = if (dark) Color(0xFFE8F1F7) else ink
 val surface = if (dark) Color(0xFF1B2A35) else Color.White.copy(alpha = 0.78f)

 MaterialTheme(
 colorScheme = if (dark) {
 darkColorScheme(background = background, surface = surface, onSurface = text, primary = Color(0xFF8FD6B4))
 } else {
 lightColorScheme(background = background, surface = surface, onSurface = text, primary = Color(0xFF2F7D5B))
 }
 ) {
 Box(
 Modifier.fillMaxSize().background(
 Brush.linearGradient(
 if (dark) listOf(background, Color(0xFF1A2640))
 else listOf(background, Color(0xFFF6FAFF), Color(0xFFFDF4F8))
 )
 )
 ) {
 LazyColumn(
 modifier = Modifier.fillMaxSize(),
 contentPadding = PaddingValues(18.dp),
 verticalArrangement = Arrangement.spacedBy(16.dp)
 ) {
 item {
 Row(verticalAlignment = Alignment.CenterVertically) {
 Column(Modifier.weight(1f)) {
 Text("My Budget", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
 Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")))
 }
 TextButton(onClick = { dialog = "budget" }) {
 Text("Budget: ${money(budget?.amount ?: 0L)} MVR")
 }
 }
 }
 item {
 Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = surface)) {
 Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
 Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
 Column {
 Text("Spent")
 Text("MVR ${money(spent)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
 }
 Column(horizontalAlignment = Alignment.End) {
 Text(
 "${(stats.percentRemaining * 100).toInt()}% remains",
 color = if (stats.usedFraction >= 0.8f) Color(0xFFB4531F) else Color(0xFF34699A)
 )
 Text("MVR ${money(stats.remaining)}", fontWeight = FontWeight.Bold)
 Text("Remains")
 }
 }
 LinearProgressIndicator(
 progress = { stats.usedFraction },
 modifier = Modifier.fillMaxWidth().height(10.dp),
 color = if (stats.usedFraction >= 0.8f) Color(0xFFE9B188) else Color(0xFF9ED8BA),
 trackColor = Color(0xFFEEF9F3)
 )
 Text("Trend • Spent (mint) • Forecast (blue dashed)", fontWeight = FontWeight.SemiBold)
 TrendChart(transactions, month, effectiveDay, stats.forecastEnd, budget?.amount ?: 0L)
 }
 }
 }
 item {
 Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
 StatTile("Daily average", stats.dailyAverage, mint, Modifier.weight(1f))
 StatTile("Daily recommended", stats.dailyRecommended, sky, Modifier.weight(1f))
 }
 }
 item {
 Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
 val rows = listOf(
 listOf("Add spend", "Scan bill", "Paid SMS"),
 listOf("Price search", "Budget", "Report")
 )
 rows.forEach { row ->
 Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
 row.forEach { label ->
 val tileColor = when (label) {
 "Add spend" -> pink
 "Paid SMS", "Budget" -> mint
 else -> sky
 }
 Card(
 onClick = {
 dialog = when (label) {
 "Add spend" -> "add"
 "Budget" -> "budget"
 else -> "later"
 }
 },
 modifier = Modifier.weight(1f).height(84.dp),
 shape = RoundedCornerShape(20.dp),
 colors = CardDefaults.cardColors(containerColor = tileColor)
 ) {
 Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
 Text(label, fontWeight = FontWeight.Bold, color = ink)
 }
 }
 }
 }
 }
 }
 }
 item {
 Text("Spending by category", style = MaterialTheme.typography.titleLarge)
 if (spent == 0L) Text("No spending yet")
 }
 val categoryTotals = categories.map { cat ->
 cat to transactions.filter { it.categoryId == cat.id }.sumOf { it.amount }
 }.filter { it.second > 0L }.sortedByDescending { it.second }
 items(categoryTotals) { (cat, total) ->
 Column {
 Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
 Text(cat.name)
 Text("MVR ${money(total)}")
 }
 LinearProgressIndicator(
 progress = { (total.toFloat() / max(1L, spent)).coerceIn(0f, 1f) },
 modifier = Modifier.fillMaxWidth().height(5.dp),
 color = Color(0xFF9ED8BA),
 trackColor = Color(0xFFEEF9F3)
 )
 }
 }
 item {
 Text("Recent spending", style = MaterialTheme.typography.titleLarge)
 if (transactions.isEmpty()) Text("Tap Add spend to record your first purchase")
 }
 items(transactions.take(8), key = { it.id }) { transaction ->
 Card(
 onClick = { selected = transaction; dialog = "edit" },
 shape = RoundedCornerShape(18.dp),
 colors = CardDefaults.cardColors(containerColor = surface)
 ) {
 Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
 Column(Modifier.weight(1f)) {
 Text("${transaction.source} ${transaction.shopNameRaw}", fontWeight = FontWeight.SemiBold)
 val date = Instant.ofEpochMilli(transaction.dateTime)
 .atZone(ZoneId.systemDefault()).toLocalDate()
 val categoryName = categories.firstOrNull { it.id == transaction.categoryId }?.name ?: "Other"
 Text("$date • $categoryName")
 if (transaction.billId != null) Text("Bill attached")
 }
 Text("-${money(transaction.amount)}")
 }
 }
 }
 }
 }
 when (dialog) {
 "budget" -> MoneyDialog(
 title = "Monthly budget",
 initial = budget?.amount?.let(::money) ?: "",
 onDismiss = { dialog = "" },
 onSave = { vm.saveBudget(it); dialog = "" }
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
 onSave = { vm.update(it); dialog = "" },
 onDelete = { vm.delete(transaction); dialog = "" }
 )
 }
 "later" -> AlertDialog(
 onDismissRequest = { dialog = "" },
 title = { Text("Coming in a later phase") },
 text = { Text("This feature is scheduled for phases 2–4. Manual spending and budgets work now.") },
 confirmButton = { TextButton(onClick = { dialog = "" }) { Text("OK") } }
 )
 }
 }
 }

@Composable
 private fun StatTile(label: String, value: Long, color: Color, modifier: Modifier) {
 Card(modifier = modifier, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = color)) {
 Column(Modifier.padding(16.dp)) {
 Text(label, color = ink)
 Spacer(Modifier.height(8.dp))
 Text("MVR ${money(value)}", fontWeight = FontWeight.Bold, color = ink)
 }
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
 val day = today.dayOfMonth
 val daily = LongArray(days)
 transactions.forEach { transaction ->
 val date = Instant.ofEpochMilli(transaction.dateTime).atZone(ZoneId.systemDefault()).toLocalDate()
 if (YearMonth.from(date) == month) daily[date.dayOfMonth - 1] += transaction.amount
 }
 var running = 0L
 val cumulative = daily.map { amount -> running += amount; running }
 val ceiling = max(1L, max(budget, max(forecast, cumulative.maxOrNull() ?: 0L)))
 Canvas(Modifier.fillMaxWidth().height(180.dp)) {
 val width = size.width
 val height = size.height - 28.dp.toPx()
 fun point(index: Int, value: Long): Offset = Offset(
 index * width / max(1, days - 1),
 height * (1f - value.toFloat() / ceiling.toFloat())
 )
 for (i in 0..3) {
 val y = height * i / 3
 drawLine(Color.LightGray.copy(alpha = 0.45f), Offset(0f, y), Offset(width, y), 1f)
 }
 val path = Path()
 for (i in 0 until day) {
 val p = point(i, cumulative[i])
 if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
 }
 drawPath(path, Color(0xFF7FD1AE), style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
 val current = point(day - 1, cumulative[day - 1])
 drawCircle(Color(0xFF7FD1AE), radius = 5.dp.toPx(), center = current)
 if (day < days) {
 val end = point(days - 1, forecast)
 val segments = 18
 for (i in 0 until segments step 2) {
 val a = i.toFloat() / segments
 val b = (i + 1).toFloat() / segments
 drawLine(
 Color(0xFF7FB6E8),
 Offset(current.x + (end.x - current.x) * a, current.y + (end.y - current.y) * a),
 Offset(current.x + (end.x - current.x) * b, current.y + (end.y - current.y) * b),
 3.dp.toPx()
 )
 }
 }
 drawLine(
 Color.Gray.copy(alpha = 0.5f),
 Offset(current.x, 0f), Offset(current.x, height), 1f,
 pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f))
 )
 }
 Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
 listOf(1, 11, 21, days).distinct().forEach { date ->
 Text("%02d/%02d".format(date, month.monthValue), fontSize = 10.sp)
 }
 }
 }

@Composable
 private fun MoneyDialog(title: String, initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
 var amount by remember(initial) { mutableStateOf(initial) }
 AlertDialog(
 onDismissRequest = onDismiss,
 title = { Text(title) },
 text = { OutField(amount, { amount = it }, "MVR amount", true) },
 confirmButton = {
 TextButton(enabled = BudgetViewModel.parseMoney(amount) != null, onClick = { onSave(amount) }) {
 Text("Save")
 }
 },
 dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
 )
 }

@Composable
 private fun OutField(value: String, change: (String) -> Unit, label: String, numeric: Boolean = false) {
 OutlinedTextField(
 value = value,
 onValueChange = change,
 label = { Text(label) },
 singleLine = true,
 keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
 modifier = Modifier.fillMaxWidth()
 )
 }

@Composable
 private fun CategoryPicker(categories: List<CategoryEntity>, selected: Long?, onSelect: (Long) -> Unit) {
 var expanded by remember { mutableStateOf(false) }
 Box {
 TextButton(onClick = { expanded = true }) {
 Text("Category: ${categories.firstOrNull { it.id == selected }?.name ?: "Other"} ▾")
 }
 DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
 categories.forEach { category ->
 DropdownMenuItem(
 text = { Text(category.name) },
 onClick = { onSelect(category.id); expanded = false }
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
 var date by remember { mutableStateOf(LocalDateTime.now().format(dateTimeFormat)) }
 val parsed = runCatching { LocalDateTime.parse(date, dateTimeFormat) }.getOrNull()
 AlertDialog(
 onDismissRequest = onDismiss,
 title = { Text("Add spend") },
 text = {
 Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
 OutField(amount, { amount = it }, "Amount (MVR)", true)
 OutField(shop, { newShop ->
 shop = newShop
 category = shops.firstOrNull { it.normalizedName == newShop.trim().lowercase() }?.defaultCategoryId
 }, "Shop name")
 CategoryPicker(categories, category) { category = it }
 OutField(date, { date = it }, "Date/time yyyy-MM-dd HH:mm")
 }
 },
 confirmButton = {
 TextButton(
 enabled = BudgetViewModel.parseMoney(amount) != null && parsed != null,
 onClick = { parsed?.let { onSave(amount, shop, category, it) } }
 ) { Text("Save spend") }
 },
 dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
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
 var amount by remember(transaction.id) { mutableStateOf(money(transaction.amount)) }
 var shop by remember(transaction.id) { mutableStateOf(transaction.shopNameRaw) }
 var category by remember(transaction.id) { mutableStateOf(transaction.categoryId) }
 var date by remember(transaction.id) {
 mutableStateOf(
 Instant.ofEpochMilli(transaction.dateTime).atZone(ZoneId.systemDefault())
 .toLocalDateTime().format(dateTimeFormat)
 )
 }
 val parsed = runCatching { LocalDateTime.parse(date, dateTimeFormat) }.getOrNull()
 val parsedAmount = BudgetViewModel.parseMoney(amount)
 AlertDialog(
 onDismissRequest = onDismiss,
 title = { Text("Edit spending") },
 text = {
 Column {
 OutField(amount, { amount = it }, "Amount", true)
 OutField(shop, { shop = it }, "Shop")
 CategoryPicker(categories, category) { category = it }
 OutField(date, { date = it }, "Date/time")
 TextButton(onClick = onDelete) { Text("Delete transaction", color = Color(0xFFB4531F)) }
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
 dateTime = parsed.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
 )
 )
 }
 }
 ) { Text("Save") }
 },
 dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
 )
 }
