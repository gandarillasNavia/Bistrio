package com.bistrio.app.menu.domain.model

enum class ProductError { NAME_BLANK, NAME_TOO_LONG, DESCRIPTION_TOO_LONG, PRICE_INVALID }

class ProductException(val errors: Set<ProductError>) : Exception(errors.joinToString())
