package com.lawfirm.manager.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawfirm.manager.data.AppSettings
import com.lawfirm.manager.data.entity.*
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.theme.NavyPrimary
import com.lawfirm.manager.utils.PdfReportGenerator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailsScreen(
    legalCase: LegalCase?,
    sessions: List<CourtSession>,
    payments: List<FeePayment>,
    documents: List<CaseDocument>,
    settings: AppSettings,
    onBack: () -> Unit,
    onEditCase: (Long) -> Unit,
    onSaveSession: (CourtSession) -> Unit,
    onDeleteSession: (CourtSession) -> Unit,
    onAddPayment: (FeePayment) -> Unit,
    onDeletePayment: (FeePayment) -> Unit,
    onAddDocument: (CaseDocument) -> Unit,
    onDeleteDocument: (CaseDocument) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddSessionDialog by remember { mutableStateOf(false) }
    var showAddPaymentDialog by remember { mutableStateOf(false) }
    var showAddDocDialog by remember { mutableStateOf(false) }

    if (legalCase == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val tabs = listOf("ملف القضية", "الجلسات (${sessions.size})", "الأتعاب", "المستندات (${documents.size})")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("قضية رقم ${legalCase.caseNumber}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(legalCase.clientName, fontSize = 13.sp, color = GoldAccent)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        PdfReportGenerator.generateAndShareCaseReport(
                            context = context,
                            officeName = settings.officeName,
                            currency = settings.currencySymbol,
                            legalCase = legalCase,
                            sessions = sessions,
                            payments = payments
                        )
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "تصدير PDF")
                    }
                    IconButton(onClick = { onEditCase(legalCase.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "تعديل")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = GoldAccent,
                    actionIconContentColor = GoldAccent
                )
            )
        },
        floatingActionButton = {
            when (selectedTab) {
                1 -> FloatingActionButton(
                    onClick = { showAddSessionDialog = true },
                    containerColor = GoldAccent,
                    contentColor = NavyDark
                ) { Icon(Icons.Default.Add, contentDescription = "جلسة جديدة") }
                2 -> FloatingActionButton(
                    onClick = { showAddPaymentDialog = true },
                    containerColor = GoldAccent,
                    contentColor = NavyDark
                ) { Icon(Icons.Default.Payments, contentDescription = "تسجيل دفعة") }
                3 -> FloatingActionButton(
                    onClick = { showAddDocDialog = true },
                    containerColor = GoldAccent,
                    contentColor = NavyDark
                ) { Icon(Icons.Default.AttachFile, contentDescription = "إرفاق مستند") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = NavyDark,
                contentColor = GoldAccent,
                edgePadding = 8.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) GoldAccent else Color.White.copy(alpha = 0.75f)
                            )
                        }
                    )
                }
            }

            AnimatedContent(targetState = selectedTab, label = "tabTransition") { tab ->
                when (tab) {
                    0 -> CaseOverviewTab(legalCase = legalCase)
                    1 -> SessionsLogTab(
                        sessions = sessions,
                        onDeleteSession = onDeleteSession
                    )
                    2 -> FinancialLedgerTab(
                        totalFees = legalCase.totalFees,
                        payments = payments,
                        currency = settings.currencySymbol,
                        onDeletePayment = onDeletePayment
                    )
                    3 -> DocumentsArchiveTab(
                        documents = documents,
                        onDeleteDocument = onDeleteDocument
                    )
                }
            }
        }
    }

    if (showAddSessionDialog) {
        AddSessionDialog(
            caseId = legalCase.id,
            onDismiss = { showAddSessionDialog = false },
            onConfirm = {
                onSaveSession(it)
                showAddSessionDialog = false
            }
        )
    }

    if (showAddPaymentDialog) {
        AddPaymentDialog(
            caseId = legalCase.id,
            currency = settings.currencySymbol,
            onDismiss = { showAddPaymentDialog = false },
            onConfirm = {
                onAddPayment(it)
                showAddPaymentDialog = false
            }
        )
    }

    if (showAddDocDialog) {
        AddDocumentDialog(
            caseId = legalCase.id,
            onDismiss = { showAddDocDialog = false },
            onConfirm = {
                onAddDocument(it)
                showAddDocDialog = false
            }
        )
    }
}

@Composable
private fun CaseOverviewTab(legalCase: LegalCase) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoRow("رقم القضية:", legalCase.caseNumber)
                    InfoRow("نوع القضية:", legalCase.caseType)
                    InfoRow("المحكمة:", legalCase.courtName)
                    InfoRow("الدائرة:", legalCase.circuit.ifBlank { "غير محددة" })
                    InfoRow("الحالة:", legalCase.status)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoRow("اسم الموكل:", legalCase.clientName)
                    InfoRow("صفة الموكل:", legalCase.clientRole)
                    InfoRow("هاتف الموكل:", legalCase.clientPhone.ifBlank { "غير مسجل" })
                    InfoRow("اسم الخصم:", legalCase.opponentName)
                }
            }
        }
        if (legalCase.notes.isNotBlank()) {
            item {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("وقائع وملاحظات الدعوى", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(legalCase.notes)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SessionsLogTab(
    sessions: List<CourtSession>,
    onDeleteSession: (CourtSession) -> Unit
) {
    val sdf = remember { SimpleDateFormat("EEEE dd/MM/yyyy - hh:mm a", Locale("ar")) }
    if (sessions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لم يتم تسجيل أي جلسات بعد. اضغط + لإضافة جلسة")
        }
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sessions, key = { it.id }) { session ->
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Gavel, contentDescription = null, tint = GoldAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = sdf.format(Date(session.sessionDateMillis)),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDeleteSession(session) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف")
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("ما تم في الجلسة:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(session.whatHappened.ifBlank { "لم يُدوّن بعد" }, fontSize = 14.sp)
                        }
                    }
                    Surface(
                        color = GoldAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("المطلوب للجلسة القادمة:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(session.requiredForNext.ifBlank { "لا يوجد" }, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialLedgerTab(
    totalFees: Double,
    payments: List<FeePayment>,
    currency: String,
    onDeletePayment: (FeePayment) -> Unit
) {
    val totalPaid = payments.sumOf { it.amount }
    val remaining = (totalFees - totalPaid).coerceAtLeast(0.0)
    val sdf = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    FinanceMetric("إجمالي الأتعاب", totalFees, currency, Color.White)
                    FinanceMetric("المستلم", totalPaid, currency, GoldAccent)
                    FinanceMetric("المتبقي", remaining, currency, Color(0xFFFFB4AB))
                }
            }
        }

        items(payments, key = { it.id }) { payment ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${payment.amount} $currency",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${sdf.format(Date(payment.paymentDateMillis))} • ${payment.note}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeletePayment(payment) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف")
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceMetric(title: String, amount: Double, currency: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("${"%.0f".format(amount)} $currency", color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun DocumentsArchiveTab(
    documents: List<CaseDocument>,
    onDeleteDocument: (CaseDocument) -> Unit
) {
    val context = LocalContext.current
    if (documents.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لا توجد مستندات مرفقة. اضغط + لإرفاق وكالة أو هوية أو مذكرة")
        }
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(documents, key = { it.id }) { doc ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.title, fontWeight = FontWeight.Bold)
                        Text("التصنيف: ${doc.category}", fontSize = 12.sp, color = GoldAccent)
                    }
                    IconButton(onClick = {
                        try {
                            val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(android.net.Uri.parse(doc.fileUri), doc.mimeType)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(openIntent)
                        } catch (_: Exception) {
                        }
                    }) {
                        Icon(Icons.Default.OpenInNew, contentDescription = "فتح")
                    }
                    IconButton(onClick = { onDeleteDocument(doc) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف")
                    }
                }
            }
        }
    }
}

@Composable
private fun AddSessionDialog(
    caseId: Long,
    onDismiss: () -> Unit,
    onConfirm: (CourtSession) -> Unit
) {
    val context = LocalContext.current
    val calendar = remember {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 7)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
        }
    }
    var selectedMillis by remember { mutableLongStateOf(calendar.timeInMillis) }
    var whatHappened by remember { mutableStateOf("") }
    var requiredForNext by remember { mutableStateOf("") }
    var alarmEnabled by remember { mutableStateOf(true) }

    val sdf = remember { SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale("ar")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل جلسة قضائية", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                calendar.set(y, m, d)
                                TimePickerDialog(
                                    context,
                                    { _, h, min ->
                                        calendar.set(Calendar.HOUR_OF_DAY, h)
                                        calendar.set(Calendar.MINUTE, min)
                                        selectedMillis = calendar.timeInMillis
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    false
                                ).show()
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Event, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(sdf.format(Date(selectedMillis)))
                }

                OutlinedTextField(
                    value = whatHappened,
                    onValueChange = { whatHappened = it },
                    label = { Text("ما تم في الجلسة (قرار القاضي)") },
                    minLines = 2
                )

                OutlinedTextField(
                    value = requiredForNext,
                    onValueChange = { requiredForNext = it },
                    label = { Text("المطلوب للجلسة القادمة *") },
                    minLines = 2
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
                    Text("تفعيل منبه كامل الشاشة قبل الجلسة")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(
                    CourtSession(
                        caseId = caseId,
                        sessionDateMillis = selectedMillis,
                        whatHappened = whatHappened.trim(),
                        requiredForNext = requiredForNext.trim(),
                        alarmEnabled = alarmEnabled
                    )
                )
            }) { Text("حفظ الجلسة") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddPaymentDialog(
    caseId: Long,
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (FeePayment) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("دفعة من الأتعاب") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل دفعة مالية", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("المبلغ ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("بيان الدفعة") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val value = amount.toDoubleOrNull()
                if (value != null && value > 0) {
                    onConfirm(FeePayment(caseId = caseId, amount = value, note = note.trim()))
                }
            }) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddDocumentDialog(
    caseId: Long,
    onDismiss: () -> Unit,
    onConfirm: (CaseDocument) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("وكالة") }
    var pickedUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var mimeType by remember { mutableStateOf("application/pdf") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            pickedUri = uri
            mimeType = context.contentResolver.getType(uri) ?: "*/*"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إرفاق مستند قانوني", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان المستند (مثل: وكالة رسمية)") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("وكالة", "هوية", "مذكرة", "حكم").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { picker.launch(arrayOf("application/pdf", "image/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (pickedUri == null) "اختيار ملف PDF أو صورة" else "تم اختيار الملف بنجاح ✓")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank() && pickedUri != null) {
                    onConfirm(
                        CaseDocument(
                            caseId = caseId,
                            title = title.trim(),
                            category = category,
                            fileUri = pickedUri.toString(),
                            mimeType = mimeType
                        )
                    )
                }
            }) { Text("إرفاق") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
