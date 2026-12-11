package com.bistrio.app.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus
import com.bistrio.app.payment.presentation.screen.PaymentContent
import com.bistrio.app.payment.presentation.viewmodel.PaymentEvent
import com.bistrio.app.payment.presentation.viewmodel.PaymentState
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.payment_amount
import com.bistrio.app.resources.payment_paid_title
import com.bistrio.app.resources.payment_verify
import com.bistrio.app.resources.payment_view_order
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PaymentContentUiTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun whileWaitingItShowsTheAmountAndVerifyAsksTheBank() {
        val events = mutableListOf<PaymentEvent>()
        rule.setContent {
            PaymentContent(
                state = PaymentState(
                    loading = false,
                    total = Money(1800),
                    charge = PaymentCharge(qrId = "qr-1", qrImageBase64 = "", expiresAt = Long.MAX_VALUE / 2),
                    status = PaymentStatus.PENDING
                ),
                onEvent = { events += it },
                onDone = {},
                onViewOrder = {},
                modifier = Modifier
            )
        }

        rule.onNodeWithText(text(Res.string.payment_amount)).assertIsDisplayed()
        rule.onNodeWithText(Money(1800).format()).assertIsDisplayed()
        rule.clickable(text(Res.string.payment_verify)).performScrollTo().performClick()

        assertTrue(PaymentEvent.OnVerifyPayment in events)
    }

    @Test
    fun oncePaidItConfirmsTheOrderAndOffersToViewIt() {
        var viewed = 0
        rule.setContent {
            PaymentContent(
                state = PaymentState(loading = false, total = Money(1800), status = PaymentStatus.PAID),
                onEvent = {},
                onDone = {},
                onViewOrder = { viewed++ },
                modifier = Modifier
            )
        }

        rule.onNodeWithText(text(Res.string.payment_paid_title)).assertIsDisplayed()
        rule.clickable(text(Res.string.payment_view_order)).performClick()

        assertEquals(1, viewed)
    }
}
