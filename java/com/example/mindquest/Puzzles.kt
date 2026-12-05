package com.example.mindquest

import kotlin.random.Random

/** Одна задача: текст, принимаемые ответы (первый — «основной»), подсказка. */
class Puzzle(val text: String, val answers: List<String>, val hint: String) {
    val numeric: Boolean get() = answers.all { Answers.isNumber(it) }
    val mainAnswer: String get() = answers.first()
}

internal fun p(text: String, hint: String, vararg answers: String) = Puzzle(text, answers.toList(), hint)

object PuzzleBank : LocalizedPuzzleBank(false) {
    private val englishBank by lazy { LocalizedPuzzleBank(true) }

    fun forLanguage(english: Boolean): LocalizedPuzzleBank = if (english) englishBank else this
}

open class LocalizedPuzzleBank(private val english: Boolean) {
    private val catalog = PuzzleCatalog(english)
    val riddles get() = catalog.riddles
    val logic get() = catalog.logic
    val math get() = catalog.math
    val special get() = catalog.special

    private fun local(ru: String, en: String) = if (english) en else ru

    /** Собирает уровень из 10 задач для категории. Детерминировано: тот же уровень — те же задачи. */
    fun level(cat: Category, level: Int): List<Puzzle> {
        val r = Random(cat.ordinal * 7919 + level * 104729)
        return when (cat) {
            Category.RIDDLES -> fromBank(catalog.riddles, cat, level, 10)
            Category.LOGIC -> fillLevel(fromBank(catalog.logic, cat, level, 6), r) { sequence(r, level) }
            Category.MATH -> fillLevel(fromBank(catalog.math, cat, level, 4), r) { arithmetic(r, level) }
            Category.SPECIAL -> fillLevel(fromBank(catalog.special, cat, level, 7), r) { sequence(r, level + 6) }
            Category.DAILY -> listOf(daily(Game.today()))
        }
    }

    private fun fillLevel(fixed: List<Puzzle>, random: Random, generate: () -> Puzzle): List<Puzzle> {
        val tasks = fixed.toMutableList()
        val seen = fixed.mapTo(mutableSetOf()) { it.text }
        while (tasks.size < Game.QUESTIONS_PER_LEVEL) {
            val puzzle = generate()
            if (seen.add(puzzle.text)) tasks.add(puzzle)
        }
        return tasks.shuffled(random)
    }

    /** Загадка дня — одна на всех в этот день. */
    fun daily(day: Long): Puzzle {
        val pool = (catalog.riddles + catalog.logic).shuffled(Random(31))
        return pool[Math.floorMod(day + 7, pool.size.toLong()).toInt()]
    }

    private fun fromBank(bank: List<Puzzle>, cat: Category, level: Int, count: Int): List<Puzzle> {
        val order = bank.shuffled(Random(cat.ordinal + 31))
        val start = ((level - 1) * count) % order.size
        return List(count) { order[(start + it) % order.size] }
    }

    // ───────────── Генераторы ─────────────

    /** Числовые последовательности разных типов. */
    private fun sequence(r: Random, d: Int): Puzzle {
        val seq = ArrayList<Long>()
        val hint: String
        when (r.nextInt(if (d < 3) 3 else 6)) {
            0 -> {
                val a = r.nextInt(1, 20); val s = r.nextInt(2, 6 + minOf(d, 20))
                repeat(6) { seq += (a + s * it).toLong() }
                hint = local("Каждое число больше предыдущего на одно и то же значение", "Each step adds the same amount.")
            }
            1 -> {
                val a = r.nextInt(1, 6); val k = r.nextInt(2, 4)
                var x = a.toLong(); repeat(6) { seq += x; x *= k }
                hint = local("Каждое число умножается на одно и то же", "Multiply by the same number each time.")
            }
            2 -> {
                val a = r.nextInt(1, 6 + minOf(d, 15))
                repeat(6) { seq += ((a + it) * (a + it)).toLong() }
                hint = local("Это квадраты чисел, идущих подряд", "These are consecutive squares.")
            }
            3 -> {
                var x = r.nextInt(1, 5).toLong(); var y = r.nextInt(1, 6).toLong()
                seq += x; seq += y
                repeat(4) { val z = x + y; seq += z; x = y; y = z }
                hint = local("Каждое число — сумма двух предыдущих", "Each term is the sum of the previous two.")
            }
            4 -> {
                val up = r.nextInt(3, 9); val down = r.nextInt(1, up)
                var x = r.nextInt(10, 30).toLong()
                repeat(6) { i -> seq += x; x += if (i % 2 == 0) up else -down }
                hint = local("Числа по очереди то увеличиваются, то уменьшаются", "The steps alternate between adding and subtracting.")
            }
            else -> {
                var x = r.nextInt(1, 10).toLong(); var step = r.nextInt(1, 4).toLong()
                repeat(6) { seq += x; x += step; step++ }
                hint = local("Разница между соседними числами каждый раз растёт на 1", "The gap between neighbouring numbers grows by one each time.")
            }
        }
        val shown = seq.take(5).joinToString(", ")
        return Puzzle(local("Продолжите ряд чисел:\n$shown, …", "Complete the sequence:\n$shown, …"), listOf(seq[5].toString()), hint)
    }

    /** Арифметика, уравнения и проценты; сложность растёт с уровнем. */
    private fun arithmetic(r: Random, d: Int): Puzzle {
        val maxN = minOf(10 + d * 10, 500)
        return when (r.nextInt(7)) {
            0 -> { val a = r.nextInt(1, maxN); val b = r.nextInt(1, maxN)
                Puzzle(local("Сколько будет $a + $b?", "What is $a + $b?"), listOf("${a + b}"), local("Сложите сначала десятки, потом единицы", "Add tens first, then units.")) }
            1 -> { val a = r.nextInt(maxN / 2, maxN + 1); val b = r.nextInt(1, a)
                Puzzle(local("Сколько будет $a − $b?", "What is $a − $b?"), listOf("${a - b}"), local("Вычитайте по разрядам", "Subtract one place value at a time.")) }
            2 -> { val a = r.nextInt(2, minOf(6 + d, 30)); val b = r.nextInt(2, 10)
                Puzzle(local("Сколько будет $a × $b?", "What is $a × $b?"), listOf("${a * b}"), local("Умножение — это сложение одинаковых чисел", "Multiplication adds equal groups.")) }
            3 -> { val b = r.nextInt(2, 10); val q = r.nextInt(2, minOf(6 + d, 30))
                Puzzle(local("Сколько будет ${b * q} ÷ $b?", "What is ${b * q} ÷ $b?"), listOf("$q"), local("Какое число, умноженное на $b, даёт ${b * q}?", "What number times $b gives ${b * q}?")) }
            4 -> { val x = r.nextInt(1, 6 + d * 2); val a = r.nextInt(2, 10); val b = r.nextInt(1, 21)
                Puzzle(local("Найдите x:\n$a·x + $b = ${a * x + b}", "Solve for x:\n$a·x + $b = ${a * x + b}"), listOf("$x"), local("Сначала вычтите $b, затем разделите на $a", "Subtract $b, then divide by $a.")) }
            5 -> { val pc = listOf(10, 20, 25, 50)[r.nextInt(4)]; val n = 20 * r.nextInt(1, 6 + d)
                Puzzle(local("Сколько будет $pc% от $n?", "What is $pc% of $n?"), listOf("${n * pc / 100}"), local("$pc% — это $pc сотых числа", "$pc% means $pc hundredths of the number.")) }
            else -> { val a = r.nextInt(1, 20); val b = r.nextInt(2, 10); val c = r.nextInt(2, 10)
                Puzzle(local("Сколько будет $a + $b × $c?", "What is $a + $b × $c?"), listOf("${a + b * c}"), local("Сначала умножение, потом сложение", "Multiply first, then add.")) }
        }
    }
}