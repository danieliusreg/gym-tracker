package com.example.sporto_programele.domain

enum class InputError { Invalid, TooSmall, TooLarge, TooManyDecimals }

/** Result of parsing a text field. A blank field is valid and has no value. */
data class Parsed<T>(val value: T?, val error: InputError?) {
    val isValid: Boolean get() = error == null
}

object InputRules {
    const val MAX_WEIGHT_KG = 1000.0
    const val MAX_REPS = 999
    const val MAX_NAME_LENGTH = 60
    const val WEIGHT_MAX_CHARS = 7
    const val REPS_MAX_CHARS = 3

    private val weightPattern = Regex("""^\d{1,4}(\.\d{0,2})?$""")
    private val numberPattern = Regex("""^\d+(\.\d*)?$""")

    /** Weight in kg: 0–1000, comma or dot as decimal separator, up to 2 decimals. 0 = body weight. */
    fun parseWeight(text: String): Parsed<Double> {
        val t = text.trim().replace(',', '.')
        if (t.isEmpty()) return Parsed(null, null)
        if (!numberPattern.matches(t)) return Parsed(null, InputError.Invalid)
        val value = t.toDoubleOrNull() ?: return Parsed(null, InputError.Invalid)
        if (value > MAX_WEIGHT_KG) return Parsed(null, InputError.TooLarge)
        if (!weightPattern.matches(t)) return Parsed(null, InputError.TooManyDecimals)
        return Parsed(value, null)
    }

    /** Repetitions: whole number 1–999. */
    fun parseReps(text: String): Parsed<Int> {
        val t = text.trim()
        if (t.isEmpty()) return Parsed(null, null)
        if (!t.all { it.isDigit() }) return Parsed(null, InputError.Invalid)
        val value = t.toIntOrNull() ?: return Parsed(null, InputError.TooLarge)
        if (value < 1) return Parsed(null, InputError.TooSmall)
        if (value > MAX_REPS) return Parsed(null, InputError.TooLarge)
        return Parsed(value, null)
    }

    /** Keeps only characters that can form a weight, so the keyboard cannot insert garbage. */
    fun filterWeightInput(text: String): String {
        var separatorSeen = false
        val out = StringBuilder()
        for (ch in text) {
            when {
                ch.isDigit() -> out.append(ch)
                (ch == '.' || ch == ',') && !separatorSeen -> { separatorSeen = true; out.append(ch) }
            }
        }
        return out.toString().take(WEIGHT_MAX_CHARS)
    }

    fun filterRepsInput(text: String): String = text.filter { it.isDigit() }.take(REPS_MAX_CHARS)

    fun normalizeName(text: String): String =
        text.trim().replace(Regex("""\s+"""), " ").take(MAX_NAME_LENGTH)
}
