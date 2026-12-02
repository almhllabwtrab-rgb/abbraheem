package com.lawfirm.manager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lawfirm.manager.LawFirmApplication
import com.lawfirm.manager.alarm.AlarmScheduler
import com.lawfirm.manager.data.AppSettings
import com.lawfirm.manager.data.entity.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LawFirmViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LawFirmApplication
    private val repository = app.repository
    val settingsStore = app.settingsDataStore

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val allCases: StateFlow<List<LegalCase>> = repository.allCases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<FeePayment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingSessions: StateFlow<List<CourtSession>> =
        repository.getUpcomingSessions(System.currentTimeMillis() - 86_400_000L)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow("الكل")
    val selectedTypeFilter: StateFlow<String> = _selectedTypeFilter.asStateFlow()

    val filteredCases: StateFlow<List<LegalCase>> = combine(
        allCases, _searchQuery, _selectedTypeFilter
    ) { cases, query, typeFilter ->
        cases.filter { c ->
            val matchesType = typeFilter == "الكل" || c.caseType == typeFilter
            val matchesQuery = query.isBlank() ||
                    c.caseNumber.contains(query, ignoreCase = true) ||
                    c.clientName.contains(query, ignoreCase = true) ||
                    c.opponentName.contains(query, ignoreCase = true) ||
                    c.courtName.contains(query, ignoreCase = true)
            matchesType && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateTypeFilter(type: String) {
        _selectedTypeFilter.value = type
    }

    fun getCaseById(caseId: Long): Flow<LegalCase?> = repository.getCaseById(caseId)
    fun getSessionsForCase(caseId: Long): Flow<List<CourtSession>> = repository.getSessionsForCase(caseId)
    fun getPaymentsForCase(caseId: Long): Flow<List<FeePayment>> = repository.getPaymentsForCase(caseId)
    fun getDocumentsForCase(caseId: Long): Flow<List<CaseDocument>> = repository.getDocumentsForCase(caseId)

    fun saveCase(legalCase: LegalCase, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = if (legalCase.id == 0L) {
                repository.insertCase(legalCase)
            } else {
                repository.updateCase(legalCase)
                legalCase.id
            }
            onSaved(id)
        }
    }

    fun deleteCase(legalCase: LegalCase) {
        viewModelScope.launch { repository.deleteCase(legalCase) }
    }

    fun addOrUpdateSession(session: CourtSession) {
        viewModelScope.launch {
            val savedId = if (session.id == 0L) {
                repository.insertSession(session)
            } else {
                repository.updateSession(session)
                session.id
            }
            val savedSession = session.copy(id = savedId)
            val legalCase = repository.getCaseByIdSync(session.caseId)
            if (legalCase != null) {
                if (savedSession.alarmEnabled) {
                    AlarmScheduler.scheduleSessionAlarm(app, savedSession, legalCase, settings.value)
                } else {
                    AlarmScheduler.cancelSessionAlarm(app, savedId)
                }
            }
        }
    }

    fun deleteSession(session: CourtSession) {
        viewModelScope.launch {
            AlarmScheduler.cancelSessionAlarm(app, session.id)
            repository.deleteSession(session)
        }
    }

    fun addPayment(payment: FeePayment) {
        viewModelScope.launch { repository.insertPayment(payment) }
    }

    fun deletePayment(payment: FeePayment) {
        viewModelScope.launch { repository.deletePayment(payment) }
    }

    fun addDocument(doc: CaseDocument) {
        viewModelScope.launch { repository.insertDocument(doc) }
    }

    fun deleteDocument(doc: CaseDocument) {
        viewModelScope.launch { repository.deleteDocument(doc) }
    }

    // Settings Actions
    fun updateOfficeProfile(officeName: String, lawyerTitle: String, currency: String) {
        viewModelScope.launch {
            settingsStore.updateOfficeProfile(officeName, lawyerTitle, currency)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setDarkMode(enabled) }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setBiometricLock(enabled) }
    }

    fun updateAlarmSettings(hour: Int, minute: Int, daysBefore: Int, vibrate: Boolean) {
        viewModelScope.launch {
            settingsStore.updateAlarmPreferences(hour, minute, daysBefore, vibrate)
            // Reschedule all future alarms with new preferences
            val updatedSettings = settingsStore.settingsFlow.first()
            val futureSessions = repository.getFutureAlarmedSessionsSync(System.currentTimeMillis())
            for (session in futureSessions) {
                val legalCase = repository.getCaseByIdSync(session.caseId)
                if (legalCase != null) {
                    AlarmScheduler.scheduleSessionAlarm(app, session, legalCase, updatedSettings)
                }
            }
        }
    }

    fun setTransitionStyle(style: String) {
        viewModelScope.launch { settingsStore.setTransitionStyle(style) }
    }
}
