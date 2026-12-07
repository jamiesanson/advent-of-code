package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input
import kotlin.text.split

private typealias Operation = (String) -> String

private fun parseOps(input: String): List<Operation> {
    return input.split(" ")
        .map { it.removePrefix("[").removeSuffix("]") }
        .map(::button)
}

private fun button(label: String): (String) -> String = when {
    label == "oct" -> { d -> d.toLong().toString(8) }
    label == "bksp" -> { d -> d.dropLast(1) }
    label[0] == '*' -> { d -> (d.toLong() * label.drop(1).toLong()).toString() }
    label[0] == '/' -> { d -> (d.toLong() / label.drop(1).toLong()).toString() }
    "->" in label -> { d -> label.split("->").let { (a, b) -> d.replace(a, b) } }
    else -> { d -> d + label }
}

private fun reachable(ops: List<(String) -> String>, predicate: (String) -> Boolean = { true }): Sequence<Set<String>> {
    return generateSequence(setOf("0")) { seen ->
        seen + seen.flatMap { d -> ops.map { it(d).trimStart('0').ifEmpty { "0" } } }.filter(predicate)
    }
}

private fun Day05Part1(input: String): Int {
    val operations = parseOps(input)

    return reachable(operations) { it.isNotEmpty() }
        .elementAt(3).sumOf { it.toInt() }
}

private fun Day05Part2(input: String): Int {
    val operations = parseOps(input)

    return reachable(operations) { it.length in 1..4 }
        .zipWithNext().first { (a, b) -> a == b }.first.sumOf { it.toInt() }
}

fun main() {
    val input = input(day = 5)

    Day05Part1(input = input.sample().first()) shouldBe 4268
    Day05Part1(input = input.main().first()) shouldBe 25131

    Day05Part2(input = input.sample().first()) shouldBe 35332647
    Day05Part2(input = input.main().first()) shouldBe 40235559
}