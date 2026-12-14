package live.vitalist.poeziipentrucopii.features.poems.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VerseMatcherTest {
    @Test
    fun acceptsRomanianVariantsAndNumbers() {
        assertTrue(VerseMatcher("Și 2 copii!").matches(listOf("si doi copii")))
        assertTrue(VerseMatcher("Și vibrează sub zăpezi").matches(listOf("gresit", "Si vibreaza sub zapezi")))
    }

    @Test
    fun rejectsMissingEndingAndEmptySpeech() {
        assertFalse(VerseMatcher("Și vibrează sub zăpezi").matches(listOf("Și vibrează sub")))
        assertFalse(VerseMatcher("Iarna").matches(emptyList()))
    }
}
