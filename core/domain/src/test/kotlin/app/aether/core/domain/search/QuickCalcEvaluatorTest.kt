package app.aether.core.domain.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickCalcEvaluatorTest {
    @Test
    fun evaluatesBasicAndDecimalExpressions() {
        assertEquals("276", QuickCalcEvaluator.evaluate("240 * 1.15"))
        assertEquals("14", QuickCalcEvaluator.evaluate("2 + 3 * 4"))
        assertEquals("20", QuickCalcEvaluator.evaluate("(2 + 3) * 4"))
        assertEquals("-3", QuickCalcEvaluator.evaluate("2 - 5"))
        assertEquals("2.5", QuickCalcEvaluator.evaluate("5 / 2"))
    }

    @Test
    fun rejectsNonMathOrDivisionByZero() {
        assertNull(QuickCalcEvaluator.evaluate("chrome"))
        assertNull(QuickCalcEvaluator.evaluate("42"))
        assertNull(QuickCalcEvaluator.evaluate("10 / 0"))
        assertNull(QuickCalcEvaluator.evaluate("2 + (3"))
    }
}
