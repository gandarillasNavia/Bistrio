package com.bistrio.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.order.domain.model.Cart
import com.bistrio.app.order.presentation.screen.CartBar
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.cart_view
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CartBarUiTest {
    @get:Rule
    val rule = createComposeRule()

    private val latte = Product(
        id = "latte", name = "Latte", description = "", categoryId = "cat", price = Money(1800),
        available = true, stock = 0, thumbnailUrl = "", imageUrl = "", active = true
    )

    @Test
    fun showsTheCountAndTotalOfTheCartAndOpensIt() {
        val cart = Cart().add(latte).add(latte)
        var opened = 0
        rule.setContent { CartBar(cart, onClick = { opened++ }) }

        val label = text(Res.string.cart_view, 2, Money(3600).format())
        rule.onNodeWithText(label).assertIsDisplayed()
        rule.clickable(label).performClick()

        assertEquals(1, opened)
    }
}
