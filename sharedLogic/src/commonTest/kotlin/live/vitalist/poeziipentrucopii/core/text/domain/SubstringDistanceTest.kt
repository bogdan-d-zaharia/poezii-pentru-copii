package live.vitalist.poeziipentrucopii.core.text.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class SubstringDistanceTest {
    @Test
    fun ignoresSurroundingTextButCountsEditsInsideTheMatch() {
        assertEquals(0, bestSubstringDistance("abc", "xxabczz"))
        assertEquals(1, bestSubstringDistance("abc", "xxaxczz"))
        assertEquals(3, bestSubstringDistance("abc", ""))
    }
}
