package com.spatial.photostudio

import com.spatial.photostudio.core.history.HistoryManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryManagerTest {

    @Test
    fun undoAndRedoRoundTripProperly() {
        val history = HistoryManager<Int>(maxEntries = 5)
        var state = 0

        history.pushSnapshot(state)
        state = 1
        history.pushSnapshot(state)
        state = 2

        assertTrue(history.canUndo)
        assertFalse(history.canRedo)

        state = history.undo(state)!!
        assertEquals(1, state)
        assertTrue(history.canRedo)

        state = history.undo(state)!!
        assertEquals(0, state)
        assertNull(history.undo(state))

        state = history.redo(state)!!
        assertEquals(1, state)
    }

    @Test
    fun newSnapshotClearsRedoBranch() {
        val history = HistoryManager<Int>()
        history.pushSnapshot(0)
        val undone = history.undo(1)
        assertEquals(0, undone)
        assertTrue(history.canRedo)

        history.pushSnapshot(0)
        assertFalse(history.canRedo)
    }
}
