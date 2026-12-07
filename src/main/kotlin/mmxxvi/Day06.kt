package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input
import kotlin.math.roundToInt
import util.Point
import util.minus
import kotlin.math.sqrt

private fun nodes(input: List<String>): Map<Int, Set<Int>> {
    val edges = input.flatMap { line ->
        val (id, neighbours) = line.split('-')
        neighbours.split(',').map { id.toInt() to it.toInt() }
    }
    // Reverse the edges too in case we need to look in the other direction
    return (edges + edges.map { (a, b) -> b to a })
        .groupBy({ it.first }, { it.second })
        .mapValues { it.value.toSet() }
}

private fun bfs(nodes: Map<Int, Set<Int>>, start: Int): Map<Int, Int> {
    val distances = mutableMapOf(start to 0)
    val queue = ArrayDeque<Int>().apply { add(start) }
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        for (neighbour in nodes[current]!!) {
            if (neighbour !in distances) {
                distances[neighbour] = distances[current]!! + 1
                queue.addLast(neighbour)
            }
        }
    }
    return distances
}

// 2D cross product (the determinant of a 2x2 matrix)
// https://en.wikipedia.org/wiki/Cramer%27s_rule
private infix fun Point.cross(o: Point) = x.toLong() * o.y - y.toLong() * o.x

private fun gridCoordinates(nodes: Map<Int, Set<Int>>): Map<Int, Point> {
    val n = sqrt(nodes.size.toDouble()).roundToInt()
    // Corners are the only lights with exactly two wires
    val corners = nodes.filterValues { it.size == 2 }.keys
    val cornerA = corners.first()
    val fromA = bfs(nodes, cornerA)
    // A corner on the same side as A is n-1 steps away
    val cornerB = corners.first { fromA[it] == n - 1 }
    val fromB = bfs(nodes, cornerB)

    return nodes.keys.associateWith { light ->
        val dA = fromA.getValue(light)
        val dB = fromB.getValue(light)
        Point(
            x = (dA - dB + (n - 1)) / 2,
            y = (dA + dB - (n - 1)) / 2,
        )
    }
}

private fun Day06Part1(input: List<String>): Int {
    val nodes = nodes(input)
    return nodes.minBy { (node, _) -> bfs(nodes, node).values.max() }.key
}

// Use an affine transformation to rotate the grid, given anchors
// https://en.wikipedia.org/wiki/Affine_transformation
private fun Day06Part2(input: List<String>, anchors: Map<Int, Point>, target: Int): String {
    val grid = gridCoordinates(nodes(input))

    // Vectors from the "1" light
    val onePos = grid[1]!!
    val a = grid[2]!! - onePos
    val b = grid[3]!! - onePos
    val t = grid[target]!! - onePos

    // Write t as a linear combination t = s·a + r·b, solving for s and r with Cramer's rule:
    // https://en.wikipedia.org/wiki/Linear_combination
    val s = (t cross b).toDouble() / (a cross b)
    val r = (a cross t).toDouble() / (a cross b)

    val worldA = anchors[2]!! - anchors[1]!!
    val worldB = anchors[3]!! - anchors[1]!!
    val origin = anchors[1]!!

    val x = origin.x + s * worldA.x + r * worldB.x
    val y = origin.y + s * worldA.y + r * worldB.y

    return "${x.roundToInt()},${y.roundToInt()}"
}

fun main() {
    val input = input(day = 6)

    Day06Part1(input = input.sample()) shouldBe 6
    Day06Part1(input = input.main()) shouldBe 513

    Day06Part2(
        input = input.sample(),
        anchors = mapOf(1 to Point(11, 20), 2 to Point(10, 22), 3 to Point(12, 20)),
        target = 7,
    ) shouldBe "12,22"

    Day06Part2(
        input = input.main(),
        anchors = mapOf(1 to Point(47, 30), 2 to Point(29, 59), 3 to Point(56, 35)),
        target = 2026,
    ) shouldBe "45,36"
}