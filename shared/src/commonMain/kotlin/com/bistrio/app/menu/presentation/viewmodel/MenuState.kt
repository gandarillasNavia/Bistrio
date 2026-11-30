package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.menu.domain.model.MenuSection

data class MenuState(
    val sections: ViewState<List<MenuSection>> = ViewState.Loading
)
