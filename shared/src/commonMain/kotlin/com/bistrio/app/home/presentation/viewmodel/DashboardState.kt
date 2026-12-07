package com.bistrio.app.home.presentation.viewmodel

import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.order.domain.model.TodaySummary

data class DashboardState(val summary: ViewState<TodaySummary> = ViewState.Loading)
