package com.mybank.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val Ink = Color(0xFF101820)
private val Green = Color(0xFF00A878)
private val Pale = Color(0xFFF3F7F5)
private val Muted = Color(0xFF78838B)
private val moneyFormat = NumberFormat.getNumberInstance(Locale("th", "TH")).apply {
    minimumFractionDigits = 2
    maximumFractionDigits = 2
}

data class DemoTransaction(
    val title: String,
    val detail: String,
    val amount: Double,
    val incoming: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyBankApp() }
    }
}

@Composable
fun MyBankApp() {
    var registered by remember { mutableStateOf(false) }
    var loggedIn by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("ลูกค้า MY BANK") }
    var demoPin by remember { mutableStateOf("123456") }
    var balance by remember { mutableDoubleStateOf(125480.50) }
    val transactions = remember {
        mutableStateListOf(
            DemoTransaction("ชำระค่าสินค้า", "วันนี้ • 10:24", 850.0, false),
            DemoTransaction("เงินโอนเข้า", "เมื่อวาน • 16:08", 5000.0, true),
            DemoTransaction("ร้านกาแฟ", "18 ธ.ค. • 09:15", 125.0, false)
        )
    }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Green, background = Pale, surface = Color.White,
        onBackground = Ink, onSurface = Ink
    )) {
        if (!loggedIn) {
            if (!registered) {
                RegistrationScreen(
                    onRegister = { name, pin ->
                        customerName = name
                        demoPin = pin
                        registered = true
                        loggedIn = true
                    },
                    onUseDemo = { registered = true }
                )
            } else {
                LoginScreen(
                    onLogin = { pin -> if (pin == demoPin) loggedIn = true },
                    onResetDemo = {
                        registered = false
                        loggedIn = false
                        demoPin = "123456"
                    }
                )
            }
        } else {
            BankMainScreen(
                customerName = customerName,
                balance = balance,
                transactions = transactions,
                onLogout = { loggedIn = false },
                onTransfer = { recipient, amount ->
                    balance -= amount
                    transactions.add(
                        0, DemoTransaction(
                            "โอนเงินไป $recipient", "วันนี้ • รายการจำลอง",
                            amount, false
                        )
                    )
                },
                onTopUp = { amount ->
                    balance -= amount
                    transactions.add(0, DemoTransaction("เติมเงินมือถือ", "วันนี้ • รายการจำลอง", amount, false))
                }
            )
        }
    }
}

@Composable
fun RegistrationScreen(onRegister: (String, String) -> Unit, onUseDemo: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Pale).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        BrandMark()
        Spacer(Modifier.height(28.dp))
        Text("สร้างบัญชีทดลอง", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("เริ่มต้นใช้งาน MY BANK Prototype", color = Muted)
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(name, { name = it }, label = { Text("ชื่อที่แสดง") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            pin, { pin = it.filter(Char::isDigit).take(6) },
            label = { Text("ตั้ง PIN 6 หลัก") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            confirm, { confirm = it.filter(Char::isDigit).take(6) },
            label = { Text("ยืนยัน PIN") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                error = when {
                    name.isBlank() -> "กรุณากรอกชื่อ"
                    pin.length != 6 -> "PIN ต้องมี 6 หลัก"
                    pin != confirm -> "PIN ไม่ตรงกัน"
                    else -> ""
                }
                if (error.isBlank()) onRegister(name.trim(), pin)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text("สร้างบัญชีทดลอง") }
        TextButton(onClick = onUseDemo, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("เข้าโหมดสาธิต (PIN 123456)")
        }
        SecurityNote()
    }
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit, onResetDemo: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Pale).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandMark()
        Spacer(Modifier.height(28.dp))
        Text("ยินดีต้อนรับกลับ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("กรุณากรอก PIN เพื่อเข้าสู่แอป", color = Muted)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(6); error = "" },
            label = { Text("PIN 6 หลัก") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(14.dp))
        Button(onClick = {
            if (pin.length == 6) {
                onLogin(pin)
                error = "PIN ไม่ถูกต้อง"
            } else error = "กรุณากรอก PIN 6 หลัก"
        }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp)) {
            Text("เข้าสู่ระบบ")
        }
        TextButton(onClick = onResetDemo) { Text("เริ่มต้นใหม่ / สร้างบัญชีทดลอง") }
        Text("PIN เริ่มต้นสำหรับสาธิต: 123456", color = Muted, fontSize = 12.sp)
        SecurityNote()
    }
}

@Composable
fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Box(Modifier.size(48.dp).background(Green, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.AccountBalance, null, tint = Color.White, modifier = Modifier.size(27.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text("MY BANK", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    }
}

@Composable
fun BankMainScreen(
    customerName: String,
    balance: Double,
    transactions: List<DemoTransaction>,
    onLogout: () -> Unit,
    onTransfer: (String, Double) -> Unit,
    onTopUp: (Double) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var showBalance by remember { mutableStateOf(true) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var toast by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Pale,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("หน้าหลัก" to Icons.Default.Home, "ธุรกรรม" to Icons.Default.ReceiptLong,
                    "บริการ" to Icons.Default.GridView, "โปรไฟล์" to Icons.Default.Person).forEachIndexed { i, item ->
                    NavigationBarItem(
                        selected = tab == i, onClick = { tab = i },
                        icon = { Icon(item.second, null) }, label = { Text(item.first, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Green, indicatorColor = Green.copy(.12f), selectedTextColor = Green)
                    )
                }
            }
        }
    ) { padding ->
        when (tab) {
            0 -> HomeScreen(customerName, balance, showBalance, { showBalance = !showBalance }, transactions, padding) { dialog = it }
            1 -> TransactionPage(transactions, padding)
            2 -> ServicesPage(padding) { dialog = it }
            else -> ProfilePage(customerName, padding, onLogout)
        }
    }

    when (dialog) {
        "โอนเงิน" -> TransferDialog(
            balance = balance,
            onDismiss = { dialog = null },
            onConfirm = { recipient, amount ->
                onTransfer(recipient, amount)
                dialog = null
                toast = "ทำรายการโอนเงินจำลองสำเร็จ"
            }
        )
        "เติมเงิน" -> AmountDialog("เติมเงินมือถือ", balance, { dialog = null }) { amount ->
            onTopUp(amount); dialog = null; toast = "เติมเงินจำลองสำเร็จ"
        }
        "สแกน QR" -> QrDemoDialog { dialog = null }
        "จ่ายบิล" -> InfoDialog("จ่ายบิล", "ตัวอย่างหน้าจอชำระบิล ยังไม่เชื่อมต่อผู้ให้บริการ") { dialog = null }
        else -> Unit
    }
    if (toast.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { toast = "" },
            confirmButton = { TextButton(onClick = { toast = "" }) { Text("ตกลง") } },
            title = { Text(toast) },
            text = { Text("ยอดเงินและประวัติรายการถูกปรับในแอปตัวอย่างเท่านั้น ไม่มีการเคลื่อนย้ายเงินจริง") }
        )
    }
}

@Composable
fun HomeScreen(
    name: String, balance: Double, visible: Boolean, onToggle: () -> Unit,
    transactions: List<DemoTransaction>, padding: PaddingValues, onAction: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("สวัสดี 👋", color = Muted, fontSize = 14.sp)
                    Text(name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                IconButton(onClick = { onAction("แจ้งเตือน") }) { Icon(Icons.Default.NotificationsNone, null) }
            }
        }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("ยอดเงินรวม", color = Color.White.copy(.75f), modifier = Modifier.weight(1f))
                        IconButton(onClick = onToggle) {
                            Icon(if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = Color.White)
                        }
                    }
                    Text(if (visible) "฿ ${moneyFormat.format(balance)}" else "฿ •••,•••.••",
                        color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("บัญชีออมทรัพย์  •••• 4589", color = Color.White.copy(.7f), fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("MY BANK SAVINGS", color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ActionTile("โอนเงิน", Icons.Default.SwapHoriz, Modifier.weight(1f)) { onAction("โอนเงิน") }
                ActionTile("เติมเงิน", Icons.Default.PhoneAndroid, Modifier.weight(1f)) { onAction("เติมเงิน") }
                ActionTile("จ่ายบิล", Icons.Default.Receipt, Modifier.weight(1f)) { onAction("จ่ายบิล") }
                ActionTile("สแกน", Icons.Default.QrCodeScanner, Modifier.weight(1f)) { onAction("สแกน QR") }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("รายการล่าสุด", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { onAction("ธุรกรรม") }) { Text("ดูทั้งหมด") }
            }
        }
        items(transactions.take(4)) { TransactionRow(it) }
        item { SecurityNote() }
    }
}

@Composable
fun ActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.background(Color.White, RoundedCornerShape(17.dp)).clickable { onClick() }.padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Green, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(7.dp))
        Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun TransactionRow(tx: DemoTransaction) {
    Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(15.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Pale, CircleShape), contentAlignment = Alignment.Center) {
            Icon(if (tx.incoming) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, null, tint = Green)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(tx.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(tx.detail, color = Muted, fontSize = 11.sp)
        }
        Text((if (tx.incoming) "+" else "-") + "฿ ${moneyFormat.format(tx.amount)}",
            fontWeight = FontWeight.Bold, color = if (tx.incoming) Green else Ink, fontSize = 12.sp)
    }
}

@Composable
fun TransactionPage(transactions: List<DemoTransaction>, padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
        Text("ประวัติธุรกรรม", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("รายการเคลื่อนไหวในบัญชีทดลอง", color = Muted)
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(transactions) { TransactionRow(it) }
        }
    }
}

@Composable
fun ServicesPage(padding: PaddingValues, onAction: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("บริการทั้งหมด", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        listOf("โอนเงิน", "เติมเงิน", "จ่ายบิล", "สแกน QR").forEach { label ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Color.White, RoundedCornerShape(14.dp))
                .clickable { onAction(if (label == "สแกน QR") label else label) }.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                Icon(Icons.Default.ChevronRight, null, tint = Muted)
            }
        }
    }
}

@Composable
fun ProfilePage(name: String, padding: PaddingValues, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("โปรไฟล์ของฉัน", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountCircle, null, tint = Green, modifier = Modifier.size(42.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(name, fontWeight = FontWeight.Bold)
                    Text("บัญชีทดลอง •••• 4589", color = Muted, fontSize = 12.sp)
                }
            }
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("ออกจากระบบ")
        }
        SecurityNote()
    }
}

@Composable
fun TransferDialog(balance: Double, onDismiss: () -> Unit, onConfirm: (String, Double) -> Unit) {
    var recipient by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("โอนเงิน") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ยอดคงเหลือ ฿ ${moneyFormat.format(balance)}", color = Muted, fontSize = 13.sp)
                OutlinedTextField(recipient, { recipient = it }, label = { Text("ชื่อผู้รับ / เลขบัญชีทดลอง") }, singleLine = true)
                OutlinedTextField(amountText, { amountText = it.filter { c -> c.isDigit() || c == '.' }.take(12) },
                    label = { Text("จำนวนเงิน (บาท)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toDoubleOrNull()
                error = when {
                    recipient.isBlank() -> "กรุณากรอกผู้รับ"
                    amount == null || amount <= 0 -> "กรุณากรอกจำนวนเงินให้ถูกต้อง"
                    amount > balance -> "ยอดเงินไม่เพียงพอ"
                    else -> ""
                }
                if (error.isBlank() && amount != null) onConfirm(recipient.trim(), amount)
            }) { Text("ยืนยันรายการ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("ยกเลิก") } }
    )
}

@Composable
fun AmountDialog(title: String, balance: Double, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var value by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title) },
        text = {
            Column {
                Text("ยอดคงเหลือ ฿ ${moneyFormat.format(balance)}", color = Muted, fontSize = 12.sp)
                OutlinedTextField(value, { value = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("จำนวนเงิน") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = value.toDoubleOrNull()
                error = when {
                    amount == null || amount <= 0 -> "กรุณากรอกจำนวนเงิน"
                    amount > balance -> "ยอดเงินไม่เพียงพอ"
                    else -> ""
                }
                if (error.isBlank() && amount != null) onConfirm(amount)
            }) { Text("ยืนยัน") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("ยกเลิก") } }
    )
}

@Composable
fun QrDemoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("สแกน QR") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.QrCode2, null, tint = Green, modifier = Modifier.size(100.dp))
                Text("หน้าจอสาธิต QR Payment", fontWeight = FontWeight.Bold)
                Text("เวอร์ชันนี้ยังไม่เปิดกล้องและไม่สามารถอ่านหรือจ่าย QR จริงได้", color = Muted, fontSize = 12.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("ปิด") } }
    )
}

@Composable
fun InfoDialog(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("ตกลง") } })
}

@Composable
fun SecurityNote() {
    Text("ต้นแบบเพื่อการศึกษาเท่านั้น • ใช้ข้อมูลจำลอง • ไม่ใช่บริการธนาคารจริง",
        color = Muted, fontSize = 10.sp)
}
