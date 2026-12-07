package com.bistrio.app.menu.data.mapper

import com.bistrio.app.menu.data.dto.CategoryDto
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryIconKey

fun CategoryDto.toDomain(id: String) =
    Category(id = id, name = name, sortOrder = sortOrder, iconKey = CategoryIconKey.normalize(iconKey))
