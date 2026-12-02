package com.lawfirm.manager.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawfirm.manager.alarm.AlarmActivity
import com.lawfirm.manager.data.AppSettings
import com.lawfirm.manager.data.entity.CourtSession
import com.lawfirm.manager.data.entity.FeePayment
import com.lawfirm.manager.data.entity.LegalCase
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.theme.NavyPrimary
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    settings: AppSettings,
    cases: List<LegalCase>,
    upcomingSessions: List<CourtSession>,
    payments: List<FeePayment>,
    onNavigateToCases: () -> Unit,
    onNavigateToAddCase: () -> Unit,
    onNavigateToCaseDetails: (Long) -> Unit,
    onNavigateToCalculator: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val activeCasesCount = cases.count { it.status == "متداولة" }
    val totalFees = cases.sumOf { it.totalFees }
    val totalPaid = payments.sumOf { it.amount }
    val remainingFees = (totalFees - totalPaid).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "مرحباً، ${settings.lawyerTitle}",
                            fontSize = 13.sp,
                            color = GoldAccent
                        )
                        Text(
                            text = settings.officeName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = GoldAccent
                ),
                actions = {
                    IconButton(onClick = onNavigateToCalculator) {
                        Icon(Icons.Default.Calculate, contentDescription = "حاسبة المواعيد")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "الإعدادات")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddCase,
                containerColor = GoldAccent,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("قضية جديدة", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Judicial Summary Banner
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(450)) + slideInVertically(initialOffsetY = { -30 })
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(listOf(NavyPrimary, NavyDark))
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "الموقف القضائي والمالي",
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "القضايا المتداولة: $activeCasesCount من إجمالي ${cases.size}",
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "الأتعاب المتبقية: ${"%.0f".format(remainingFees)} ${settings.currencySymbol}",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(GoldAccent.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Balance,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "سجل القضايا",
                        subtitle = "${cases.size} ملف",
                        icon = Icons.Default.FolderShared,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToCases
                    )
                    QuickActionCard(
                        title = "حاسبة المدد",
                        subtitle = "استئناف ونقض",
                        icon = Icons.Default.EventAvailable,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToCalculator
                    )
                    QuickActionCard(
                        title = "تجربة المنبه",
                        subtitle = "معاينة التنبيه",
                        icon = Icons.Default.Alarm,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val testIntent = Intent(context, AlarmActivity::class.java).apply {
                                putExtra("CLIENT_NAME", "أحمد محمد الصلاحي (تجريبي)")
                                putExtra("COURT_NAME", "محكمة استئناف إب")
                                putExtra("CIRCUIT", "الدائرة المدنية")
                                putExtra("CASE_NUMBER", "2026/145")
                                putExtra("REQUIRED_NEXT", "تقديم مذكرة الرد على الاستئناف وحافظة المستندات")
                                putExtra("VIBRATE", settings.vibrateOnAlarm)
                            }
                            context.startActivity(testIntent)
                        }
                    )
                }
            }

            // Upcoming Sessions Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الجلسات القادمة (${upcomingSessions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onNavigateToCases) {
                        Text("عرض كافة القضايا")
                    }
                }
            }

            if (upcomingSessions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Gavel,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("لا توجد جلسات قادمة مجدولة حالياً")
                        }
                    }
                }
            } else {
                items(upcomingSessions.take(8), key = { it.id }) { session ->
                    val legalCase = cases.find { it.id == session.caseId }
                    SessionSummaryCard(
                        session = session,
                        legalCase = legalCase,
                        onClick = { legalCase?.let { onNavigateToCaseDetails(it.id) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(GoldAccent.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = NavyPrimary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SessionSummaryCard(
    session: CourtSession,
    legalCase: LegalCase?,
    onClick: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("EEEE dd/MM/yyyy - hh:mm a", Locale("ar")) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = legalCase?.clientName ?: "قضية #${session.caseId}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                AssistChip(
                    onClick = onClick,
                    label = { Text(legalCase?.caseType ?: "جلسة", fontSize = 11.sp) }
                )
            }
            Text(
                text = "${legalCase?.courtName ?: ""} • رقم ${legalCase?.caseNumber ?: ""}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = sdf.format(Date(session.sessionDateMillis)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (session.requiredForNext.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "المطلوب: ${session.requiredForNext}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
