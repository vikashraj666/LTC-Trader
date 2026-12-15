package com.laddu.ltctrader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.util.Locale

private val Bg = Color(0xFF0B0F14)
private val Panel = Color(0xFF151C24)
private val Green = Color(0xFF00C087)
private val Red = Color(0xFFFF5B6E)
private val Muted = Color(0xFF8B98A7)
private val White = Color(0xFFF2F5F8)
private fun money(v: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(v)

data class Quote(val symbol: String, val name: String, val price: Double, val change: Double)
data class Position(val symbol: String, val quantity: Int, val average: Double)
data class Trade(val symbol: String, val side: String, val quantity: Int, val price: Double, val time: Long)

class TraderViewModel : ViewModel() {
    var balance by mutableDoubleStateOf(1_000_000.0); private set
    var positions by mutableStateOf(listOf<Position>()); private set
    var trades by mutableStateOf(listOf<Trade>()); private set
    var message by mutableStateOf("Welcome to LTC Trader Paper Trading"); private set

    val quotes = listOf(
        Quote("RELIANCE", "Reliance Industries", 1248.50, 0.82),
        Quote("TCS", "Tata Consultancy Services", 3421.20, -0.34),
        Quote("INFY", "Infosys", 1642.75, 1.16),
        Quote("HDFCBANK", "HDFC Bank", 1788.30, 0.42),
        Quote("ICICIBANK", "ICICI Bank", 1296.40, -0.21),
        Quote("SBIN", "State Bank of India", 842.15, 1.72),
        Quote("TATAMOTORS", "Tata Motors", 718.60, -0.68),
        Quote("ITC", "ITC Limited", 432.90, 0.19)
    )
    fun price(symbol: String) = quotes.first { it.symbol == symbol }.price
    fun invested() = positions.sumOf { it.quantity * it.average }
    fun equity() = balance + positions.sumOf { it.quantity * price(it.symbol) }
    fun unrealized() = positions.sumOf { it.quantity * (price(it.symbol) - it.average) }
    fun realized() = trades.filter { it.side == "SELL" }.sumOf { t ->
        val prior = trades.filter { it.symbol == t.symbol && it.side == "BUY" && it.time <= t.time }
            .lastOrNull()?.price ?: t.price
        (t.price - prior) * t.quantity
    }

    fun buy(symbol: String, qty: Int) {
        if (qty <= 0) { message = "Quantity must be greater than zero"; return }
        val p = price(symbol); val cost = p * qty
        if (cost > balance) { message = "Insufficient virtual balance"; return }
        val old = positions.firstOrNull { it.symbol == symbol }
        val newQty = (old?.quantity ?: 0) + qty
        val avg = if (old == null) p else ((old.quantity * old.average) + cost) / newQty
        positions = positions.filterNot { it.symbol == symbol } + Position(symbol, newQty, avg)
        balance -= cost
        trades = listOf(Trade(symbol, "BUY", qty, p, System.currentTimeMillis())) + trades
        message = "BUY order executed: $qty $symbol @ ${money(p)}"
    }
    fun sell(symbol: String, qty: Int) {
        if (qty <= 0) { message = "Quantity must be greater than zero"; return }
        val old = positions.firstOrNull { it.symbol == symbol }
        if (old == null || qty > old.quantity) { message = "Not enough quantity to sell"; return }
        val p = price(symbol)
        balance += p * qty
        positions = if (qty == old.quantity) positions.filterNot { it.symbol == symbol }
                    else positions.map { if (it.symbol == symbol) it.copy(quantity = it.quantity - qty) else it }
        trades = listOf(Trade(symbol, "SELL", qty, p, System.currentTimeMillis())) + trades
        message = "SELL order executed: $qty $symbol @ ${money(p)}"
    }
    fun reset() {
        balance = 1_000_000.0; positions = emptyList(); trades = emptyList()
        message = "Paper account reset to ₹10,00,000"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Green, onBackground = White,
            onSurface = White, onPrimary = Color.Black
        )) { TraderApp() } }
    }
}

@Composable
fun TraderApp(vm: TraderViewModel = viewModel()) {
    var tab by remember { mutableStateOf("Home") }
    var selected by remember { mutableStateOf("RELIANCE") }
    var qty by remember { mutableStateOf("1") }
    var showTrade by remember { mutableStateOf(false) }
    var side by remember { mutableStateOf("BUY") }

    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("LTC TRADER", fontSize = 23.sp, fontWeight = FontWeight.Black, color = White)
                    Text("LADDU THE CHARTBREAKER", fontSize = 9.sp, color = Muted, letterSpacing = 2.sp)
                }
                Text("PAPER", color = Green, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(Color(0xFF12352D), RoundedCornerShape(8.dp)).padding(10.dp))
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Available", money(vm.balance), Modifier.weight(1f))
                MetricCard("Equity", money(vm.equity()), Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Unrealized P&L", money(vm.unrealized()),
                    Modifier.weight(1f), if (vm.unrealized() >= 0) Green else Red)
                MetricCard("Open positions", vm.positions.size.toString(), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Home", "Market", "Portfolio", "Trades").forEach {
                    val active = tab == it
                    Text(it, color = if (active) Color.Black else Muted, fontWeight = FontWeight.Bold,
                        modifier = Modifier.background(if (active) Green else Panel, RoundedCornerShape(20.dp))
                            .clickable { tab = it }.padding(horizontal = 12.dp, vertical = 9.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            when (tab) {
                "Home" -> {
                    Text("Market Watch", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Sample prices · not live market data", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(vm.quotes) { q ->
                            QuoteRow(q) { selected = q.symbol; showTrade = true }
                        }
                    }
                }
                "Market" -> {
                    Text("Select a stock", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    LazyColumn {
                        items(vm.quotes) { q -> QuoteRow(q) { selected = q.symbol; showTrade = true } }
                    }
                }
                "Portfolio" -> {
                    Text("Your Positions", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (vm.positions.isEmpty()) EmptyText("No open positions yet. Go to Market and place a paper trade.")
                    LazyColumn {
                        items(vm.positions) { p ->
                            val ltp = vm.price(p.symbol)
                            CardRow {
                                Text(p.symbol, fontWeight = FontWeight.Bold)
                                Text("Qty ${p.quantity}  ·  Avg ${money(p.average)}")
                                Text("LTP ${money(ltp)}  ·  P&L ${money((ltp-p.average)*p.quantity)}",
                                    color = if (ltp >= p.average) Green else Red)
                                Text("Trade / Sell", color = Green, modifier = Modifier.clickable {
                                    selected = p.symbol; showTrade = true
                                })
                            }
                        }
                    }
                }
                else -> {
                    Text("Trade Book", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (vm.trades.isEmpty()) EmptyText("Your executed orders will appear here.")
                    LazyColumn {
                        items(vm.trades) { t ->
                            CardRow {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${t.side}  ${t.symbol}", color = if (t.side == "BUY") Green else Red,
                                        fontWeight = FontWeight.Bold)
                                    Text(money(t.price * t.quantity))
                                }
                                Text("${t.quantity} shares @ ${money(t.price)}", color = Muted)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(vm.message, color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Virtual funds only · No real orders", color = Muted, fontSize = 10.sp)
                Text("Reset account", color = Red, fontSize = 11.sp, modifier = Modifier.clickable { vm.reset() })
            }
        }
    }

    if (showTrade) {
        val q = vm.quotes.first { it.symbol == selected }
        AlertDialog(
            onDismissRequest = { showTrade = false },
            title = { Text("$selected  ·  ${money(q.price)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { side = "BUY" }, colors = ButtonDefaults.buttonColors(
                            containerColor = if (side == "BUY") Green else Panel)) { Text("BUY") }
                        Button(onClick = { side = "SELL" }, colors = ButtonDefaults.buttonColors(
                            containerColor = if (side == "SELL") Red else Panel)) { Text("SELL") }
                    }
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit).take(7) },
                        label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Text("Order value: ${money((qty.toIntOrNull() ?: 0) * q.price)}", color = Muted)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val n = qty.toIntOrNull() ?: 0
                    if (side == "BUY") vm.buy(selected, n) else vm.sell(selected, n)
                    showTrade = false; tab = "Home"; qty = "1"
                }) { Text("Place $side", color = if (side == "BUY") Green else Red) }
            },
            dismissButton = { TextButton(onClick = { showTrade = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = White) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(5.dp))
            Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
@Composable
fun QuoteRow(q: Quote, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(q.symbol, fontWeight = FontWeight.Bold)
                Text(q.name, color = Muted, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(money(q.price), fontWeight = FontWeight.Bold)
                Text("${if (q.change >= 0) "+" else ""}${q.change}%",
                    color = if (q.change >= 0) Green else Red, fontSize = 11.sp)
            }
        }
    }
}
@Composable
fun CardRow(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp), content = content)
    }
}
@Composable
fun EmptyText(text: String) {
    Text(text, color = Muted, modifier = Modifier.padding(vertical = 24.dp))
}
