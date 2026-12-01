package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input
import kotlin.collections.map

/**
 * Count ID occurences, in descending order
 */
private fun List<String>.countIdOccurences(): List<Pair<Int, Int>> =
    groupingBy { it.toInt() }.eachCount().toList().sortedByDescending { it.second }

private fun Day01Part1(input: List<String>): Long {
    return input.countIdOccurences()
        .take(3)
        .map { (id, _) -> id }
        .reduce { acc, i -> acc * i }
        .toLong()
}

private fun Day01Part2(input: List<String>): Long {
    return input.countIdOccurences()
        .takeLast(3)
        .map { (id, _) -> id }
        .reduce { acc, i -> acc * i }
        .toLong()
}

fun main() {
    val input = input(day = 1)

    Day01Part1(input = input.sample()) shouldBe 186276L
    Day01Part1(input = input.main()) shouldBe 392977760L

    Day01Part2(input = input.sample()) shouldBe 193050L
    Day01Part2(input = input.main()) shouldBe 93999312L
}