package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input
import kotlin.math.sqrt

private fun List<String>.parse(): Triple<String, Int, Int> = Triple(
    first = first().removePrefix("Seed: ").trim(),
    second = get(1).removePrefix("Password start: ").trim().toInt(),
    third = get(2).removePrefix("Password length: ").trim().toInt(),
)

private fun Day08Part1(seed: String, startIndex: Int, length: Int): String {
    var n = 1
    val targetLength = startIndex + length
    var acc = seed
    while (acc.length <= targetLength) {
        acc += acc.substring(n - 1, n + n - 1).reversed()
        n++
    }
    return acc.substring(startIndex - 1, startIndex + length - 1)
}

private fun Day08Part2(seed: String, startIndex: Long, length: Int): String =
    (0 until length).map { charAt(seed, startIndex + it) }.joinToString("")

private fun charAt(seed: String, start: Long): Char {
    val l0 = seed.length.toLong()

    // seed length + triangle number equation for [n]
    fun lengthAfter(n: Long) = l0 + n * (n + 1) / 2

    var p = start
    while (p > l0) {
        // Find the smallest step n with lengthAfter(n) >= p
        var n = ((sqrt(8.0 * (p - l0) + 1) - 1) / 2).toLong()
        // Dial in the sqrt estimate to find the exact n that wrote position p
        while (lengthAfter(n) < p) n++
        while (n > 1 && lengthAfter(n - 1) >= p) n--

        val k = p - lengthAfter(n - 1) // position within step n's chunk
        p = 2 * n - k                  // the position it was copied from
    }
    return seed[(p - 1).toInt()]
}

fun main() {
    val input = input(day = 8)

    val (sampleSeed, sampleStart, sampleLength) = input.sample().parse()
    val (seed, start, length) = input.main().parse()

    Day08Part1(sampleSeed, sampleStart, sampleLength) shouldBe "dceacbed"
    Day08Part1(seed, start, length) shouldBe "mfbscpmknbskmfbs"

    Day08Part2(sampleSeed, sampleStart + 100000000000000L, sampleLength) shouldBe "edebcaac"
    Day08Part2(seed, start + 100000000000000L, length) shouldBe "kcpmmksbnkcpbfmb"
}