package com.bistrio.app.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

fun text(resource: StringResource, vararg args: Any): String = runBlocking { getString(resource, *args) }

fun ComposeContentTestRule.clickable(text: String): SemanticsNodeInteraction =
    onNode(hasText(text) and hasClickAction())
