package com.bistrio.app.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.presentation.screen.ProductDetail
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.menu_sold_out
import com.bistrio.app.resources.order_add_to_order
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProductDetailUiTest {
    @get:Rule
    val rule = createComposeRule()

    private fun product(stock: Int = 10) = Product(
        id = "latte",
        name = "Latte clásico",
        description = "Espresso con leche vaporizada",
        categoryId = "cat",
        price = Money(1800),
        available = true,
        stock = stock,
        thumbnailUrl = "",
        imageUrl = "",
        active = true,
        trackStock = true
    )

    @Test
    fun addToOrderCallsOnAdd() {
        var added = 0
        rule.setContent {
            ProductDetail(
                product = product(),
                quantity = 0,
                onAdd = { added++ },
                onIncrement = {},
                onDecrement = {},
                modifier = Modifier
            )
        }

        rule.onNodeWithText("Espresso con leche vaporizada").assertIsDisplayed()
        rule.clickable(text(Res.string.order_add_to_order)).performClick()

        assertEquals(1, added)
    }

    @Test
    fun aProductAlreadyInTheOrderShowsTheStepperInsteadOfTheAddButton() {
        rule.setContent {
            ProductDetail(
                product = product(),
                quantity = 2,
                onAdd = {},
                onIncrement = {},
                onDecrement = {},
                modifier = Modifier
            )
        }

        rule.onNodeWithText(text(Res.string.order_add_to_order)).assertDoesNotExist()
        rule.onNodeWithText("2").assertIsDisplayed()
    }

    @Test
    fun aSoldOutProductCannotBeAdded() {
        rule.setContent {
            ProductDetail(
                product = product(stock = 0),
                quantity = 0,
                onAdd = {},
                onIncrement = {},
                onDecrement = {},
                modifier = Modifier
            )
        }

        rule.onNodeWithText(text(Res.string.menu_sold_out)).assertIsDisplayed()
        rule.onNodeWithText(text(Res.string.order_add_to_order)).assertDoesNotExist()
    }
}
