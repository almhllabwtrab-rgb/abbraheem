package com.lawfirm.manager.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Dashboard : Screen("dashboard")
    data object CasesList : Screen("cases_list")
    data object AddEditCase : Screen("add_edit_case?caseId={caseId}") {
        fun createRoute(caseId: Long = 0L) = "add_edit_case?caseId=$caseId"
    }
    data object CaseDetails : Screen("case_details/{caseId}") {
        fun createRoute(caseId: Long) = "case_details/$caseId"
    }
    data object DeadlineCalculator : Screen("deadline_calculator")
    data object Settings : Screen("settings")
}
