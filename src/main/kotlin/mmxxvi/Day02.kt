package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input

private const val p = "roygbv"

private fun List<Char>.distance() = zipWithNext { a, b -> (p.indexOf(b) - p.indexOf(a) + 5) % 6 + 1 }.sum()

private fun Day02Part1(input: List<String>) = "r${input[0]}".toList().distance()

private fun Day02Part2(input: List<String>) = "r${input[0]}".toList().sortedBy { (6 - p.indexOf(it)) % 6 }.distance()

fun main() {
    val input = input(day = 2)

    Day02Part1(input = ["roygbv"]) shouldBe 11
    Day02Part1(input = ["vbgyor"]) shouldBe 30
    Day02Part1(input = ["vvvvvv"]) shouldBe 35

    Day02Part1(input = input.main()) shouldBe 3546

    Day02Part2(input = ["vrvbvg"]) shouldBe 33
    Day02Part2(input = ["groovyyoyo"]) shouldBe 55
    Day02Part2(input = ["roygbvroygbvroygbv"]) shouldBe 103
    Day02Part2(input = input.main()) shouldBe 5761
}