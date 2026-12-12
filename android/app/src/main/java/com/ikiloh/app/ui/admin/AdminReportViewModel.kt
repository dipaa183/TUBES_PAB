package com.ikiloh.app.ui.admin

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.ReportData
import com.ikiloh.app.data.model.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class ReportRange(val label: String, val days: Int) {
    TODAY("Hari Ini", 1), WEEK("7 Hari", 7), MONTH("30 Hari", 30)
}

data class AdminReportUiState(
    val range: ReportRange? = ReportRange.WEEK,     // null = tanggal kustom
    val customFrom: String? = null,
    val customTo: String? = null,
    val data: ReportData? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

class AdminReportViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).adminRepository

    var state by mutableStateOf(AdminReportUiState())
        private set

    private var job: Job? = null

    init { fetch() }

    fun selectRange(r: ReportRange) { state = state.copy(range = r); fetch() }

    fun selectDates(from: String, to: String) {
        state = state.copy(range = null, customFrom = from, customTo = to)
        fetch()
    }

    fun retry() = fetch()

    private fun fetch() {
        job?.cancel()
        job = viewModelScope.launch {
            state = state.copy(loading = true, error = null)
            val s = state
            val result = if (s.range != null) repo.reportByRange(s.range.days)
            else repo.reportByDate(s.customFrom.orEmpty(), s.customTo.orEmpty())
            state = when (result) {
                is Resource.Success -> state.copy(loading = false, data = result.data)
                is Resource.Error -> state.copy(loading = false, error = result.message)
            }
        }
    }
}