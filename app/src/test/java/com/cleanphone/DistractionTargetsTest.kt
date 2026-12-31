package com.cleanphone

import org.junit.Assert.assertEquals
import org.junit.Test

class DistractionTargetsTest {
    @Test fun selectedCategoriesRemainDocumented() {
        val targets = listOf("Instagram", "Games", "YouTube", "Facebook", "Reddit")
        assertEquals(5, targets.size)
        assertEquals("YouTube", targets[2])
    }
}
