package com.lawfirm.manager.data.dao

import androidx.room.*
import com.lawfirm.manager.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases ORDER BY createdAt DESC")
    fun getAllCases(): Flow<List<LegalCase>>

    @Query("SELECT * FROM cases WHERE id = :id")
    fun getCaseById(id: Long): Flow<LegalCase?>

    @Query("SELECT * FROM cases WHERE id = :id")
    suspend fun getCaseByIdSync(id: Long): LegalCase?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(legalCase: LegalCase): Long

    @Update
    suspend fun updateCase(legalCase: LegalCase)

    @Delete
    suspend fun deleteCase(legalCase: LegalCase)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions WHERE caseId = :caseId ORDER BY sessionDateMillis DESC")
    fun getSessionsForCase(caseId: Long): Flow<List<CourtSession>>

    @Query("SELECT * FROM sessions WHERE sessionDateMillis >= :fromMillis ORDER BY sessionDateMillis ASC")
    fun getUpcomingSessions(fromMillis: Long): Flow<List<CourtSession>>

    @Query("SELECT * FROM sessions WHERE alarmEnabled = 1 AND sessionDateMillis > :nowMillis")
    suspend fun getFutureAlarmedSessionsSync(nowMillis: Long): List<CourtSession>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: CourtSession): Long

    @Update
    suspend fun updateSession(session: CourtSession)

    @Delete
    suspend fun deleteSession(session: CourtSession)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE caseId = :caseId ORDER BY paymentDateMillis DESC")
    fun getPaymentsForCase(caseId: Long): Flow<List<FeePayment>>

    @Query("SELECT * FROM payments")
    fun getAllPayments(): Flow<List<FeePayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: FeePayment): Long

    @Delete
    suspend fun deletePayment(payment: FeePayment)
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY addedAt DESC")
    fun getDocumentsForCase(caseId: Long): Flow<List<CaseDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: CaseDocument): Long

    @Delete
    suspend fun deleteDocument(document: CaseDocument)
}
