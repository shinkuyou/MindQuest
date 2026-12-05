package com.example.mindquest

import java.math.BigDecimal
import java.util.Locale

object Answers {
    const val MAX_INPUT_LENGTH = 256
    private val number = Regex("[+-]?\\d+(?:[.,]\\d+)?")
    private val punctuation = Regex("[^\\p{L}\\p{Nd}]+")
    private val apostrophes = Regex("['’ʼ`]")
    private val spellings = mapOf(
        'а' to "a", 'б' to "b", 'в' to "v|w", 'г' to "g", 'д' to "d", 'е' to "e|ye|je",
        'ё' to "yo|jo|io|e", 'ж' to "zh", 'з' to "z", 'и' to "i", 'й' to "y|i|j",
        'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n", 'о' to "o", 'п' to "p",
        'р' to "r", 'с' to "s", 'т' to "t", 'у' to "u", 'ф' to "f", 'х' to "kh|h",
        'ц' to "ts|c|tz", 'ч' to "ch", 'ш' to "sh", 'щ' to "shch|sch|shh|sh",
        'ъ' to "", 'ы' to "y|i", 'ь' to "", 'э' to "e", 'ю' to "yu|ju|iu|u",
        'я' to "ya|ja|ia|a"
    )

    fun isNumber(value: String) = number.matches(value.trim())

    private fun words(value: String) = value.lowercase(Locale.ROOT)
        .replace(apostrophes, "").replace(punctuation, " ").trim()

    private fun acceptsWords(input: String, answer: String): Boolean {
        val expected = words(answer)
        val literal = expected.replace('ё', 'е')
        val typed = input.replace('ё', 'е')
        if (typed == literal || (literal.length >= 3 && " $typed ".contains(" $literal "))) return true
        if (input.none { it in 'a'..'z' } || expected.none { it in spellings }) return false

        // Expand each original letter independently, so a valid "yo" never changes the next letter.
        val pattern = buildString {
            for (letter in expected) {
                val latin = spellings[letter]
                when {
                    latin == null -> append(Regex.escape(letter.toString()))
                    latin.isEmpty() -> append("(?:$letter)?")
                    else -> append("(?:$letter|$latin)")
                }
            }
        }
        val regex = if (expected.length < 3) Regex("^(?:$pattern)$")
            else Regex("(?:^| )(?:$pattern)(?: |$)")
        return regex.containsMatchIn(input)
    }

    fun isCorrect(input: String, puzzle: Puzzle): Boolean {
        if (input.length > MAX_INPUT_LENGTH) return false
        val raw = input.trim().replace('−', '-').replace('–', '-')
        val typed = words(raw)
        if (typed.isEmpty()) return false
        val numbers = number.findAll(raw).take(2).toList()
        val value = numbers.singleOrNull()?.value?.replace(',', '.')?.toBigDecimalOrNull()
        return puzzle.answers.any { answer ->
            if (isNumber(answer)) value?.compareTo(BigDecimal(answer.replace(',', '.'))) == 0
            else acceptsWords(typed, answer)
        }
    }
}
