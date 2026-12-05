package com.example.myapplication

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.data.ProviderRuntimeConfig
import com.example.myapplication.data.visibleServiceProviders
import com.example.myapplication.service.CosyVoiceBackend
import com.example.myapplication.service.SpeechBackend
import com.example.myapplication.service.cosyVoice3Local
import com.example.myapplication.ui.CloneScreen
import com.example.myapplication.ui.ProviderManagerScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class VoiceLayoutRegressionTest {
    @get:Rule val compose = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var previousLanguage: AppLanguage

    @Before fun rememberLanguage() {
        previousLanguage = AppLanguage.read(context)
    }

    @After fun restoreLanguage() {
        setLanguage(previousLanguage)
    }

    @Test fun chineseSampleActionsStackEvenWhenThereIsRoomToFitSideBySide() {
        setLanguage(AppLanguage.CHINESE)
        showClone(cosyVoice3Local, fontScale = 1f, width = 360.dp)
        assertSampleActions(R.string.import_audio)
    }

    @Test fun englishOfflineActionsStackAtLargeFontSize() {
        setLanguage(AppLanguage.ENGLISH)
        showClone(cosyVoice3Local, fontScale = 1.5f)
        assertSampleActions(R.string.import_audio)
    }

    @Test fun englishOnlineActionsStackAtLargeFontSize() {
        setLanguage(AppLanguage.ENGLISH)
        showClone(CosyVoiceBackend, fontScale = 1.5f)
        assertSampleActions(R.string.upload_audio)
    }

    @Test fun providerTagsFitAndCardOpensDetailsAtLargeFontSize() {
        setLanguage(AppLanguage.ENGLISH)
        val provider = visibleServiceProviders.first()
        val config = ProviderRuntimeConfig(provider.credentialFields.associate { it.key to "test" })
        compose.setContent {
            NarrowLayout(fontScale = 1.5f) {
                ProviderManagerScreen(mapOf(provider.id to config), { _, _, _ -> }, {})
            }
        }
        textNode(provider.region).assertSingleLine()
        textNode(appText(R.string.configured)).assertSingleLine()
        textNode(appText(R.string.capability_clone)).assertSingleLine()
        textNode(appText(R.string.tts_tab)).assertSingleLine()
        compose.onNodeWithText(provider.name).performScrollTo().performClick()
        compose.onNodeWithText(appText(R.string.credentials_settings)).assertExists()
        textNode(appText(R.string.tts_tab)).assertSingleLine()
    }

    private fun setLanguage(language: AppLanguage) {
        AppLanguage.write(context, language)
        refreshAppStrings(context)
    }

    private fun showClone(backend: SpeechBackend, fontScale: Float, width: Dp = 320.dp) {
        compose.setContent {
            NarrowLayout(fontScale, width) {
                CloneScreen(emptyList(), {}, {}, {}, {}, "test", backend = backend)
            }
        }
    }

    private fun assertSampleActions(importLabel: Int) {
        compose.onNodeWithText(appText(importLabel)).performScrollTo()
        val record = assertCenteredSampleAction(R.string.record_sample)
        val importButton = assertCenteredSampleAction(importLabel)
        assertEquals(record.left, importButton.left, 1f)
        assertEquals(record.right, importButton.right, 1f)
        assertTrue(importButton.top > record.top)
    }

    private fun assertCenteredSampleAction(label: Int): Rect {
        val text = appText(label)
        val labelNode = textNode(text)
        val layout = labelNode.assertSingleLine()
        val buttonBounds = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot
        val textBounds = labelNode.fetchSemanticsNode().boundsInRoot
        // The text center is offset by half the combined 18.dp icon and 6.dp gap.
        val textOffset = with(layout.layoutInput.density) { 12.dp.toPx() }
        assertEquals(buttonBounds.center.x + textOffset, textBounds.center.x, 2f)
        return buttonBounds
    }

    private fun textNode(text: String) = compose.onNodeWithText(text, useUnmergedTree = true)

    private fun SemanticsNodeInteraction.assertSingleLine(): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val layout = layouts.single()
        assertEquals(1, layout.lineCount)
        assertEquals(layout.layoutInput.text.length, layout.getLineEnd(0, visibleEnd = true))
        val lineWidth = layout.getLineRight(0) - layout.getLineLeft(0)
        assertTrue(lineWidth <= layout.size.width + 1f)
        assertTrue(layout.getLineBottom(0) <= layout.size.height)
        return layout
    }
}

@Composable
private fun NarrowLayout(fontScale: Float, width: Dp = 320.dp, content: @Composable () -> Unit) {
    val density = LocalDensity.current.density
    CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
        MyApplicationTheme {
            Box(Modifier.width(width)) { content() }
        }
    }
}
