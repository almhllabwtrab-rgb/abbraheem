package com.lawfirm.manager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lawfirm.manager.data.entity.LegalCase
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCaseScreen(
    existingCase: LegalCase?,
    currencySymbol: String,
    onSave: (LegalCase) -> Unit,
    onBack: () -> Unit
) {
    var caseNumber by remember(existingCase) { mutableStateOf(existingCase?.caseNumber ?: "") }
    var caseType by remember(existingCase) { mutableStateOf(existingCase?.caseType ?: "مدني") }
    var courtName by remember(existingCase) { mutableStateOf(existingCase?.courtName ?: "") }
    var circuit by remember(existingCase) { mutableStateOf(existingCase?.circuit ?: "") }
    var clientName by remember(existingCase) { mutableStateOf(existingCase?.clientName ?: "") }
    var clientPhone by remember(existingCase) { mutableStateOf(existingCase?.clientPhone ?: "") }
    var clientRole by remember(existingCase) { mutableStateOf(existingCase?.clientRole ?: "مدعي") }
    var opponentName by remember(existingCase) { mutableStateOf(existingCase?.opponentName ?: "") }
    var totalFees by remember(existingCase) { mutableStateOf(existingCase?.totalFees?.toString() ?: "") }
    var status by remember(existingCase) { mutableStateOf(existingCase?.status ?: "متداولة") }
    var notes by remember(existingCase) { mutableStateOf(existingCase?.notes ?: "") }

    val caseTypes = listOf("مدني", "جنائي", "تجاري", "أحوال شخصية", "إداري")
    val clientRoles = listOf("مدعي", "مدعى عليه", "مستأنف", "مستأنف ضده", "طاعن", "مطعون ضده")
    val statuses = listOf("متداولة", "مؤجلة", "محكوم فيها", "منتهية")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (existingCase == null) "فتح ملف قضية جديد" else "تعديل بيانات القضية",
                        fontWeight = FontWeight.Bold
                    )
                },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = caseNumber,
                onValueChange = { caseNumber = it },
                label = { Text("رقم القضية *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("نوع القضية", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                caseTypes.take(3).forEach { type ->
                    FilterChip(
                        selected = caseType == type,
                        onClick = { caseType = type },
                        label = { Text(type) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                caseTypes.drop(3).forEach { type ->
                    FilterChip(
                        selected = caseType == type,
                        onClick = { caseType = type },
                        label = { Text(type) }
                    )
                }
            }

            OutlinedTextField(
                value = courtName,
                onValueChange = { courtName = it },
                label = { Text("المحكمة المختصة *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = circuit,
                onValueChange = { circuit = it },
                label = { Text("الدائرة / الشعبة") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("اسم الموكل *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = clientPhone,
                onValueChange = { clientPhone = it },
                label = { Text("رقم هاتف الموكل") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("صفة الموكل", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                clientRoles.take(3).forEach { role ->
                    FilterChip(
                        selected = clientRole == role,
                        onClick = { clientRole = role },
                        label = { Text(role) }
                    )
                }
            }

            OutlinedTextField(
                value = opponentName,
                onValueChange = { opponentName = it },
                label = { Text("اسم الخصم *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = totalFees,
                onValueChange = { totalFees = it },
                label = { Text("إجمالي الأتعاب المتفق عليها ($currencySymbol)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("حالة القضية", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                statuses.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات ووقائع الدعوى") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (caseNumber.isNotBlank() && clientName.isNotBlank()) {
                        onSave(
                            LegalCase(
                                id = existingCase?.id ?: 0L,
                                caseNumber = caseNumber.trim(),
                                caseType = caseType,
                                courtName = courtName.trim().ifBlank { "غير محدد" },
                                circuit = circuit.trim(),
                                clientName = clientName.trim(),
                                clientPhone = clientPhone.trim(),
                                clientRole = clientRole,
                                opponentName = opponentName.trim().ifBlank { "غير محدد" },
                                totalFees = totalFees.toDoubleOrNull() ?: 0.0,
                                status = status,
                                notes = notes.trim(),
                                createdAt = existingCase?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, tint = NavyDark)
                Spacer(modifier = Modifier.width(8.dp))
                Text("حفظ ملف القضية", color = NavyDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}
