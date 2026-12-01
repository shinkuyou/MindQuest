package com.example.mindquest

import org.junit.Assert.*
import org.junit.Test

class PuzzleTest {
    private fun accepts(word: String, input: String) = Answers.isCorrect(input, p("?", "hint", word))

    @Test fun acceptsCommonRussianSpellings() {
        val examples = mapOf(
            "ёлка" to listOf("ЁЛКА!", "елка", "YOLKA", "elka", "jolka"),
            "семья" to listOf("semya", "sem'ya", "semja", "sem’ia"),
            "щука" to listOf("shchuka", "schuka", "shhuka"),
            "огурец" to listOf("ogurets", "ogurec"),
            "хлеб" to listOf("khleb", "hleb"),
            "жизнь" to listOf("zhizn", "zhizn'"),
            "синий" to listOf("siniy", "sinij"),
            "песочные часы" to listOf("pesochnye chasy", "ПЕСОЧНЫЕ ЧАСЫ"),
            "эхо" to listOf("ekho", "eho"),
            "касса" to listOf("kassa")
        )
        for ((word, spellings) in examples) {
            for (input in spellings) assertTrue("$word / $input", accepts(word, input))
        }
        assertFalse(accepts("касса", "kasa"))
        assertFalse(accepts("яма", "yolka"))
        assertFalse(accepts("ток", "vostok"))
        assertFalse(accepts("в", "voda"))
        assertFalse(accepts("сон", ""))
    }

    @Test fun handlesNumericAnswers() {
        assertTrue(accepts("-0.75", "−0,750"))
        assertTrue(accepts("20", "20 см"))
        assertFalse(accepts("2", "12"))
        assertFalse(accepts("2", "2 или 3"))
    }

    @Test fun catalogIsPlayableInBothLanguages() {
        for (english in listOf(false, true)) {
            val catalog = PuzzleCatalog(english)
            val all = catalog.riddles + catalog.math + catalog.logic + catalog.premium
            assertEquals(116, all.size)
            assertEquals(all.size, all.map { it.text }.distinct().size)
            all.forEach { puzzle ->
                assertTrue(puzzle.hint.isNotBlank())
                puzzle.answers.forEach { assertTrue(it, Answers.isCorrect(it, puzzle)) }
            }
            val bank = PuzzleBank.forLanguage(english)
            val cycle = catalog.riddles.size + catalog.logic.size
            assertEquals(cycle, (0 until cycle).map { bank.daily(it.toLong()).text }.distinct().size)
            for (category in Category.values().filter { it != Category.DAILY }) {
                for (level in 1..16) {
                    val round = bank.level(category, level)
                    assertEquals(10, round.size)
                    assertEquals(10, round.map { it.text }.distinct().size)
                    assertEquals(round.map { it.text }, bank.level(category, level).map { it.text })
                    round.forEach { assertTrue(Answers.isCorrect(it.mainAnswer, it)) }
                }
            }
        }
    }

    @Test fun languageChangesContentButKeepsTheSameChallenge() {
        val ru = PuzzleCatalog(false)
        val en = PuzzleCatalog(true)
        assertTrue(Answers.isCorrect("zAmOk", en.riddles[4]))
        assertTrue(Answers.isCorrect("lock", en.riddles[4]))
        assertTrue(Answers.isCorrect("замок", ru.riddles[4]))
        assertEquals("замок", ru.riddles[4].mainAnswer)
        assertEquals("lock", en.riddles[4].mainAnswer)
        assertFalse(Answers.isCorrect("v", en.logic[11]))
        assertFalse(Answers.isCorrect("e", ru.logic[11]))
    }
}
