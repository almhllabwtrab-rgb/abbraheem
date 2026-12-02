package com.lawfirm.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class LegalCase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseNumber: String,
    val caseType: String,         // مدني، جنائي، تجاري، أحوال شخصية، إداري
    val courtName: String,        // المحكمة
    val circuit: String,          // الدائرة
    val clientName: String,       // اسم الموكل
    val clientPhone: String = "",
    val clientRole: String,       // صفة الموكل: مدعي / مدعى عليه
    val opponentName: String,     // اسم الخصم
    val totalFees: Double = 0.0,  // إجمالي الأتعاب المتفق عليها
    val status: String = "متداولة", // متداولة، محكوم فيها، مؤجلة، منتهية
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = LegalCase::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class CourtSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val sessionDateMillis: Long,      // تاريخ ووقت الجلسة
    val whatHappened: String,         // ما تم في الجلسة (مجريات اليوم وقرار القاضي)
    val requiredForNext: String,      // المطلوب للجلسة القادمة (مذكرات، شهود، مستندات)
    val alarmEnabled: Boolean = true,
    val isCompleted: Boolean = false
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = LegalCase::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class FeePayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val amount: Double,
    val paymentDateMillis: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = LegalCase::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class CaseDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val title: String,
    val category: String,     // وكالة، هوية، محضر جلسة، مذكرة قانونية، حكم
    val fileUri: String,
    val mimeType: String,
    val addedAt: Long = System.currentTimeMillis()
)
