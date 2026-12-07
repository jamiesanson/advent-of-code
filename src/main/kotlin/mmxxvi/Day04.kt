package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input

private fun String.shortestRepeat(): Int =
    (1..length).first { k ->
        withIndex()
            .filter { it.value != '?' }
            .groupBy(
                keySelector = { it.index % k },
                valueTransform = { it.value })
            .values
            .all { it.toSet().size == 1 }
    }

private fun Day04Part1(input: List<String>): Int {
    return input.sumOf { it.shortestRepeat() }
}

private fun Day04Part2(input: List<String>): Int {
    return input.joinToString(separator = "").shortestRepeat()
}

fun main() {
    val input = input(day = 4)

    Day04Part1(input = input.sample()) shouldBe 16
    Day04Part1(input = input.main()) shouldBe 8066

    Day04Part2(input = input.sample(part = 2)) shouldBe 16
    Day04Part2(input = input.main()) shouldBe 1959
}