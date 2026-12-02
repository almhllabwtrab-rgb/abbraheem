package com.lawfirm.manager.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyPrimary
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineCalculatorScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    var judgmentDateMillis by remember { mutableLongStateOf(calendar.timeInMillis) }
    var selectedDays by remember { mutableIntStateOf(15) }

    val sdf = remember { SimpleDateFormat("EEEE dd / MM / yyyy", Locale("ar")) }

    val deadlineMillis = remember(judgmentDateMillis, selectedDays) {
        Calendar.getInstance().apply {
            timeInMillis = judgmentDateMillis
            add(Calendar.DAY_OF_YEAR, selectedDays)
        }.timeInMillis
    }

    val remainingDays = ((deadlineMillis - System.currentTimeMillis()) / 86_400_000L).toInt()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("حاسبة المواعيد والمدد القانونية", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = GoldAccent
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1. حدد تاريخ صدور الحكم أو الإعلان", fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    calendar.set(y, m, d)
                                    judgmentDateMillis = calendar.timeInMillis
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(sdf.format(Date(judgmentDateMillis)))
                    }

                    Text("2. اختر المدة الإجرائية القانونية", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            10 to "10 أيام (مستعجل)",
                            15 to "15 يوماً (استئناف)",
                            30 to "30 يوماً (طعن)",
                            60 to "60 يوماً (نقض)"
                        ).forEach { (days, label) ->
                            FilterChip(
                                selected = selectedDays == days,
                                onClick = { selectedDays = days },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("آخر موعد قانوني لتقديم الطعن", color = GoldAccent, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = sdf.format(Date(deadlineMillis)),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (remainingDays >= 0) "متبقي $remainingDays يوماً على انقضاء الميعاد"
                        else "تنبيه: انقضى الميعاد القانوني منذ ${-remainingDays} يوماً",
                        color = if (remainingDays >= 0) GoldAccent else Color(0xFFFFB4AB),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
