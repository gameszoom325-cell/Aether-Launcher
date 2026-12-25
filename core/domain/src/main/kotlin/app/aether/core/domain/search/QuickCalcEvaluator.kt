package app.aether.core.domain.search

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Lightweight, safe recursive-descent arithmetic evaluator for Quick Calc.
 * Zero reflection, zero ScriptEngine, zero network dependency.
 */
object QuickCalcEvaluator {
    private val allowedChars = Regex("^[0-9+\\-*/().%\\s]+$")
    private val hasOperator = Regex("[+\\-*/%]")

    fun evaluate(expression: String): String? {
        val cleaned = expression.trim()
        if (cleaned.length < 3 || !allowedChars.matches(cleaned) || !hasOperator.containsMatchIn(cleaned)) {
            return null
        }
        return runCatching {
            val parser = Parser(cleaned)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) return null
            if (!result.isFinite()) return null
            formatResult(result)
        }.getOrNull()
    }

    private fun formatResult(value: Double): String {
        val bd = BigDecimal.valueOf(value)
            .round(MathContext(10, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        return bd.toPlainString()
    }

    private class Parser(private val src: String) {
        private var pos = 0

        fun isAtEnd(): Boolean {
            skipWhitespace()
            return pos >= src.length
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }

        private fun peek(): Char? {
            skipWhitespace()
            return if (pos < src.length) src[pos] else null
        }

        private fun consume(): Char {
            skipWhitespace()
            return src[pos++]
        }

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> {
                        consume()
                        left += parseTerm()
                    }
                    '-' -> {
                        consume()
                        left -= parseTerm()
                    }
                    else -> return left
                }
            }
        }

        private fun parseTerm(): Double {
            var left = parseFactor()
            while (true) {
                when (peek()) {
                    '*' -> {
                        consume()
                        left *= parseFactor()
                    }
                    '/' -> {
                        consume()
                        val right = parseFactor()
                        if (right == 0.0) throw ArithmeticException("Division by zero")
                        left /= right
                    }
                    '%' -> {
                        consume()
                        val right = parseFactor()
                        if (right == 0.0) throw ArithmeticException("Modulo by zero")
                        left %= right
                    }
                    else -> return left
                }
            }
        }

        private fun parseFactor(): Double = when (peek()) {
            '+' -> {
                consume()
                parseFactor()
            }
            '-' -> {
                consume()
                -parseFactor()
            }
            '(' -> {
                consume()
                val value = parseExpression()
                if (consume() != ')') throw IllegalArgumentException("Missing closing parenthesis")
                value
            }
            else -> parseNumber()
        }

        private fun parseNumber(): Double {
            skipWhitespace()
            val start = pos
            var seenDot = false
            while (pos < src.length) {
                val c = src[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !seenDot) {
                    seenDot = true
                    pos++
                } else {
                    break
                }
            }
            if (start == pos) throw IllegalArgumentException("Expected number")
            return src.substring(start, pos).toDouble()
        }
    }
}
