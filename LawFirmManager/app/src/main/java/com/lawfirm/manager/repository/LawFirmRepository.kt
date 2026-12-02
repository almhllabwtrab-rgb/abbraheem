package com.lawfirm.manager.repository

import com.lawfirm.manager.data.dao.*
import com.lawfirm.manager.data.entity.*
import kotlinx.coroutines.flow.Flow

class LawFirmRepository(
    private val caseDao: CaseDao,
    private val sessionDao: SessionDao,
    private val paymentDao: PaymentDao,
    private val documentDao: DocumentDao
) {
    val allCases: Flow<List<LegalCase>> = caseDao.getAllCases()
    val allPayments: Flow<List<FeePayment>> = paymentDao.getAllPayments()

    fun getCaseById(id: Long): Flow<LegalCase?> = caseDao.getCaseById(id)
    suspend fun getCaseByIdSync(id: Long): LegalCase? = caseDao.getCaseByIdSync(id)
    suspend fun insertCase(legalCase: LegalCase): Long = caseDao.insertCase(legalCase)
    suspend fun updateCase(legalCase: LegalCase) = caseDao.updateCase(legalCase)
    suspend fun deleteCase(legalCase: LegalCase) = caseDao.deleteCase(legalCase)

    fun getSessionsForCase(caseId: Long): Flow<List<CourtSession>> = sessionDao.getSessionsForCase(caseId)
    fun getUpcomingSessions(fromMillis: Long): Flow<List<CourtSession>> = sessionDao.getUpcomingSessions(fromMillis)
    suspend fun getFutureAlarmedSessionsSync(nowMillis: Long): List<CourtSession> =
        sessionDao.getFutureAlarmedSessionsSync(nowMillis)
    suspend fun insertSession(session: CourtSession): Long = sessionDao.insertSession(session)
    suspend fun updateSession(session: CourtSession) = sessionDao.updateSession(session)
    suspend fun deleteSession(session: CourtSession) = sessionDao.deleteSession(session)

    fun getPaymentsForCase(caseId: Long): Flow<List<FeePayment>> = paymentDao.getPaymentsForCase(caseId)
    suspend fun insertPayment(payment: FeePayment): Long = paymentDao.insertPayment(payment)
    suspend fun deletePayment(payment: FeePayment) = paymentDao.deletePayment(payment)

    fun getDocumentsForCase(caseId: Long): Flow<List<CaseDocument>> = documentDao.getDocumentsForCase(caseId)
    suspend fun insertDocument(document: CaseDocument): Long = documentDao.insertDocument(document)
    suspend fun deleteDocument(document: CaseDocument) = documentDao.deleteDocument(document)
}
