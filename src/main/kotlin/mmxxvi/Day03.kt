package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input
import util.Point
import util.toPoints

private fun Day03Part1(input: List<String>): Int {
    val points = input.toPoints()
    val size = points.keys.maxOf { it.x }

    fun hash(x: Int, y: Int) = points[Point(x, y)] == '#'

    return points.keys.filter { hash(it.x, it.y) }.sumOf { (x, y) ->
        (1..size).count {
            hash(x, y + it) && hash(x + it, y) && hash(x + it, y + it)
        }
    }
}

private fun Day03Part2(input: List<String>): Int {
    val points = input.toPoints()
    val size = points.keys.maxOf { it.x }

    fun hash(x: Int, y: Int) = points[Point(x, y)] == '#'

    return points.keys.filter { hash(it.x, it.y) }.sumOf { (x, y) ->
        var squares = 0
        for (vx in 1..size) {
            for (vy in 0..size) {
                if (hash(x + vx, y + vy) && hash(x - vy, y + vx) && hash(x + vx - vy, y + vy + vx)) {
                    squares++
                }
            }
        }

        squares
    }
}

fun main() {
    val input = input(day = 3)

    Day03Part1(
        input = [
            "#...#",
            ".....",
            ".....",
            ".....",
            "#...#",
        ]
    ) shouldBe 1

    Day03Part1(
        input = [
            ".##..",
            ".##.#",
            ".....",
            "#.##.",
            "..##.",
        ]
    ) shouldBe 2

    Day03Part1(input = input.main()) shouldBe 279

    Day03Part2(
        input = [
            ".#...",
            "....#",
            ".....",
            "#....",
            "...#."
        ]
    ) shouldBe 1

    Day03Part2(input = input.main()) shouldBe 5761
}