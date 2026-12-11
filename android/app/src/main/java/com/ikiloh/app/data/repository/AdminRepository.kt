package com.ikiloh.app.data.repository

import com.ikiloh.app.data.model.*
import com.ikiloh.app.data.remote.ApiService
import com.ikiloh.app.data.remote.safeApiCall

class AdminRepository(private val api: ApiService) {

    suspend fun dashboard(): Resource<DashboardData> = safeApiCall { api.getDashboard() }

    suspend fun reportByRange(days: Int): Resource<ReportData> =
        safeApiCall { api.getReports(range = days) }

    suspend fun reportByDate(from: String, to: String): Resource<ReportData> =
        safeApiCall { api.getReports(from = from, to = to) }
}