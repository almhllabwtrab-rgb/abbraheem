package com.lawfirm.manager.ui.screens

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.lawfirm.manager.data.AppSettings
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.theme.NavyPrimary
import com.lawfirm.manager.utils.BiometricAuthHelper
import com.lawfirm.manager.utils.EncryptedBackupManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSaveProfile: (String, String, String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onUpdateAlarmPrefs: (Int, Int, Int, Boolean) -> Unit,
    onChangeTransitionStyle: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var officeName by remember(settings.officeName) { mutableStateOf(settings.officeName) }
    var lawyerTitle by remember(settings.lawyerTitle) { mutableStateOf(settings.lawyerTitle) }
    var currency by remember(settings.currencySymbol) { mutableStateOf(settings.currencySymbol) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            val res = EncryptedBackupManager.exportEncryptedDatabase(context, uri)
            Toast.makeText(
                context,
                if (res.isSuccess) "تم تصدير النسخة الاحتياطية المشفرة بنجاح" else "فشل التصدير: ${res.exceptionOrNull()?.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val res = EncryptedBackupManager.importEncryptedDatabase(context, uri)
            Toast.makeText(
                context,
                if (res.isSuccess) "تم استعادة البيانات بنجاح. أعد تشغيل التطبيق لتحديث الواجهة" else "ملف غير صالح",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إعدادات المكتب والنظام", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Office Profile Settings
            SettingsSectionCard(title = "هوية مكتب المحاماة (تظهر في التقارير)", icon = Icons.Default.AccountBalance) {
                OutlinedTextField(
                    value = officeName,
                    onValueChange = { officeName = it },
                    label = { Text("اسم المكتب") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lawyerTitle,
                    onValueChange = { lawyerTitle = it },
                    label = { Text("اللقب / اسم المحامي") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it },
                    label = { Text("رمز العملة (مثال: ر.ي ، ر.س ، $)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveProfile(officeName.trim(), lawyerTitle.trim(), currency.trim())
                        Toast.makeText(context, "تم حفظ بيانات المكتب", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("حفظ الهوية", color = NavyDark, fontWeight = FontWeight.Bold)
                }
            }

            // 2. Smart Alarm Settings
            SettingsSectionCard(title = "إعدادات منبه الجلسات الذكي", icon = Icons.Default.Alarm) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("وقت إطلاق المنبه اليومي:")
                    OutlinedButton(onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                onUpdateAlarmPrefs(hour, minute, settings.daysBeforeAlarm, settings.vibrateOnAlarm)
                            },
                            settings.alarmHour,
                            settings.alarmMinute,
                            false
                        ).show()
                    }) {
                        Text(String.format("%02d:%02d", settings.alarmHour, settings.alarmMinute))
                    }
                }

                Text("التنبيه قبل الجلسة بـ:", fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "يوم واحد", 2 to "يومين", 3 to "3 أيام").forEach { (days, label) ->
                        FilterChip(
                            selected = settings.daysBeforeAlarm == days,
                            onClick = {
                                onUpdateAlarmPrefs(settings.alarmHour, settings.alarmMinute, days, settings.vibrateOnAlarm)
                            },
                            label = { Text(label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تفعيل الاهتزاز المستمر مع الرنين")
                    Switch(
                        checked = settings.vibrateOnAlarm,
                        onCheckedChange = {
                            onUpdateAlarmPrefs(settings.alarmHour, settings.alarmMinute, settings.daysBeforeAlarm, it)
                        }
                    )
                }
            }

            // 3. Appearance & Screen Transitions Settings
            SettingsSectionCard(title = "المظهر وانتقالات الشاشات", icon = Icons.Default.Animation) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الوضع الليلي الداكن (Dark Mode)")
                    Switch(checked = settings.darkMode, onCheckedChange = onToggleDarkMode)
                }

                Text("نمط الانتقال الحركي بين الشاشات:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                val transitionOptions = listOf(
                    "SLIDE_FADE" to "انزلاق قضائي ناعم",
                    "SCALE_FADE" to "تكبير وتلاشي متدرج",
                    "JUDICIAL_CURTAIN" to "ستارة عمودية رسمية"
                )
                transitionOptions.forEach { (key, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.transitionStyle == key,
                            onClick = { onChangeTransitionStyle(key) }
                        )
                        Text(label)
                    }
                }
            }

            // 4. Security & Encrypted Backup
            SettingsSectionCard(title = "الخصوصية والنسخ الاحتياطي المشفر", icon = Icons.Default.Security) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("قفل التطبيق ببصمة الإصبع", fontWeight = FontWeight.Medium)
                        Text("حماية سرية ملفات الموكلين عند الفتح", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.biometricLockEnabled,
                        onCheckedChange = { enabled ->
                            val activity = context as? FragmentActivity
                            if (enabled && activity != null && BiometricAuthHelper.canAuthenticate(activity)) {
                                BiometricAuthHelper.authenticate(
                                    activity = activity,
                                    onSuccess = { onToggleBiometric(true) },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                                )
                            } else {
                                onToggleBiometric(enabled)
                            }
                        }
                    )
                }

                HorizontalDivider()

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { exportBackupLauncher.launch("LawFirm_Backup_${System.currentTimeMillis()}.enc") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تصدير مشفر", fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { importBackupLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("استعادة نسخة", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = GoldAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            content()
        }
    }
}
