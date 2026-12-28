package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.ui.components.categoryIcon
import com.needora.app.ui.theme.NeedoraShapes
import com.needora.app.ui.theme.NeedoraTypography
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystemTest {

    @Test
    fun typographyScale_hasDescendingSizesAndValidLineHeights() {
        val scale = listOf(
            NeedoraTypography.displaySmall,
            NeedoraTypography.headlineLarge,
            NeedoraTypography.headlineMedium,
            NeedoraTypography.headlineSmall,
            NeedoraTypography.titleLarge,
            NeedoraTypography.titleMedium,
            NeedoraTypography.titleSmall,
            NeedoraTypography.bodyMedium,
            NeedoraTypography.bodySmall,
            NeedoraTypography.labelSmall
        )
        scale.forEach { style ->
            assertTrue(
                "Line height must be >= font size for $style",
                style.lineHeight.value >= style.fontSize.value
            )
        }
        assertTrue(NeedoraTypography.displaySmall.fontSize.value > NeedoraTypography.headlineLarge.fontSize.value)
        assertTrue(NeedoraTypography.headlineLarge.fontSize.value > NeedoraTypography.headlineSmall.fontSize.value)
        assertTrue(NeedoraTypography.titleLarge.fontSize.value > NeedoraTypography.bodyMedium.fontSize.value)
        assertTrue(NeedoraTypography.bodyMedium.fontSize.value > NeedoraTypography.labelSmall.fontSize.value)
    }

    @Test
    fun shapes_and_categoryIcons_areDefined() {
        assertNotNull(NeedoraShapes.extraSmall)
        assertNotNull(NeedoraShapes.small)
        assertNotNull(NeedoraShapes.medium)
        assertNotNull(NeedoraShapes.large)
        assertNotNull(NeedoraShapes.extraLarge)

        NeedCategory.entries.forEach { category ->
            assertNotNull(categoryIcon(category))
        }
    }
}
