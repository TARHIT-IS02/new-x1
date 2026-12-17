package com.spatial.photostudio

import com.spatial.photostudio.core.model.AppSettings
import com.spatial.photostudio.core.model.EditorTool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorToolOrderingTest {

    @Test
    fun visibleToolsRespectCustomOrderAndHiddenIds() {
        val settings = AppSettings(
            toolOrderIds = listOf(
                EditorTool.RELIGHT_3D.id,
                EditorTool.COLOR.id,
                EditorTool.LIGHT.id
            ),
            hiddenToolIds = setOf(EditorTool.COLOR.id)
        )

        val visible = settings.visibleTools()
        assertEquals(EditorTool.RELIGHT_3D, visible.first())
        assertFalse(EditorTool.COLOR in visible)
        assertTrue(EditorTool.LIGHT in visible)
    }
}
