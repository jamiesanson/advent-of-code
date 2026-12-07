package mmxxvi

import io.kotest.matchers.shouldBe
import mmxxvi.input.input
import util.Point
import java.math.BigInteger

data class Location(val name: String, val needs: Set<String>, val resolve: (needs: Map<String, Point>) -> Point)

private fun parseLocations(input: List<String>): List<Location> {
    return input.map { line ->
        when {
            "is at" in line -> {
                val (name, points) = line.split(" is at ")

                Location(name = name, needs = setOf()) {
                    val (x, y) = points.split(",")
                    Point(x = x.toInt(), y = y.toInt())
                }
            }

            "is between" in line -> {
                val (name, other) = line.split(" is between ")
                val (other1, other2) = other.split(" and ")

                Location(name = name, needs = setOf(other1, other2)) { needs ->
                    val l1 = needs[other1]!!
                    val l2 = needs[other2]!!

                    Point(x = (l1.x + l2.x) / 2, y = (l1.y + l2.y) / 2)
                }
            }

            "from" in line -> {
                val name = line.takeWhile { it != ' ' }
                val other = line.takeLastWhile { it != ' ' }
                val (dX, dY) = line.substringAfter("is ").substringBefore(" from").split(",")
                    .map { it.toInt() }

                Location(name = name, needs = setOf(other)) { needs ->
                    val start = needs.getValue(other)

                    Point(start.x + dX, start.y + dY)
                }
            }

            else -> error("Unknown line '$line'")
        }
    }
}

private fun resolve(input: List<String>, target: String): Point {
    val locations = parseLocations(input)

    fun resolve(target: Location): Point {
        val needs = locations.filter { target.needs.contains(it.name) }
            .associate { it.name to resolve(it) }

        return target.resolve(needs)
    }

    return resolve(locations.first { it.name == target })
}

/**
 * Exact rational number backed by [BigInteger] so Gaussian elimination never suffers
 * from floating-point rounding drift or integer division truncation.
 */
private data class Rational(val num: BigInteger, val den: BigInteger = BigInteger.ONE) {
    init {
        require(den != BigInteger.ZERO) { "Division by zero" }
    }

    val isZero: Boolean get() = num == BigInteger.ZERO

    operator fun plus(other: Rational): Rational =
        of(num * other.den + other.num * den, den * other.den)

    operator fun minus(other: Rational): Rational =
        of(num * other.den - other.num * den, den * other.den)

    operator fun times(other: Rational): Rational =
        of(num * other.num, den * other.den)

    operator fun div(other: Rational): Rational =
        of(num * other.den, den * other.num)

    fun toIntExact(): Int {
        check(den == BigInteger.ONE) { "Expected integer result, got $num/$den" }
        return num.intValueExact()
    }

    companion object {
        val ZERO = Rational(BigInteger.ZERO)

        fun of(value: Int): Rational = Rational(BigInteger.valueOf(value.toLong()))

        fun of(num: BigInteger, den: BigInteger): Rational {
            if (num == BigInteger.ZERO) return ZERO
            val sign = if (den < BigInteger.ZERO) -BigInteger.ONE else BigInteger.ONE
            val gcd = num.abs().gcd(den.abs())
            return Rational((num / gcd) * sign, (den / gcd) * sign)
        }
    }
}

private data class LinearEquation(
    val coeffs: Map<String, Rational>,
    val rhsX: Rational,
    val rhsY: Rational,
)

private fun parseEquations(input: List<String>): List<LinearEquation> {
    fun buildEquation(terms: List<Pair<String, Int>>, rhsX: Int, rhsY: Int): LinearEquation {
        val coeffs = mutableMapOf<String, Rational>()
        for ((name, coeff) in terms) {
            val updated = (coeffs[name] ?: Rational.ZERO) + Rational.of(coeff)
            if (updated.isZero) coeffs.remove(name) else coeffs[name] = updated
        }
        return LinearEquation(coeffs, Rational.of(rhsX), Rational.of(rhsY))
    }

    return input.map { line ->
        when {
            // A is at x,y  =>  1*A = (x, y)
            "is at" in line -> {
                val (name, points) = line.split(" is at ")
                val (x, y) = points.split(",").map { it.toInt() }
                buildEquation(listOf(name to 1), x, y)
            }

            // M is between A and B  =>  M = (A + B) / 2  =>  2*M - A - B = (0, 0)
            "is between" in line -> {
                val (name, other) = line.split(" is between ")
                val (other1, other2) = other.split(" and ")
                buildEquation(listOf(name to 2, other1 to -1, other2 to -1), 0, 0)
            }

            // A is dX,dY from B  =>  A - B = (dX, dY)
            "from" in line -> {
                val name = line.takeWhile { it != ' ' }
                val other = line.takeLastWhile { it != ' ' }
                val (dX, dY) = line.substringAfter("is ").substringBefore(" from").split(",")
                    .map { it.toInt() }
                buildEquation(listOf(name to 1, other to -1), dX, dY)
            }

            else -> error("Unknown line '$line'")
        }
    }
}

/**
 * Solves for [target] using sparse Gauss-Jordan elimination (Reduced Row Echelon Form).
 */
private fun resolveLinear(input: List<String>, target: String): Point {
    // Maps each pivot variable to its normalized RREF row (where pivot coeff == 1,
    // and this pivot variable does not appear in any other row in `basis`).
    val basis = mutableMapOf<String, LinearEquation>()

    for (eq in parseEquations(input)) {
        val coeffs = eq.coeffs.toMutableMap()
        var rhsX = eq.rhsX
        var rhsY = eq.rhsY

        // Step 1: Eliminate any variables that already have a pivot row in the basis.
        while (true) {
            val pivot = coeffs.keys.firstOrNull { it in basis } ?: break
            val factor = coeffs.getValue(pivot)
            val pivotRow = basis.getValue(pivot)

            for ((variable, pivotCoeff) in pivotRow.coeffs) {
                val updated = (coeffs[variable] ?: Rational.ZERO) - factor * pivotCoeff
                if (updated.isZero) coeffs.remove(variable) else coeffs[variable] = updated
            }
            rhsX -= factor * pivotRow.rhsX
            rhsY -= factor * pivotRow.rhsY
        }

        // If every variable cancelled out, the equation is redundant (or inconsistent if RHS != 0).
        if (coeffs.isEmpty()) {
            check(rhsX.isZero && rhsY.isZero) { "Inconsistent system: 0 = ($rhsX, $rhsY)" }
            continue
        }

        // Step 2: Pick a new pivot variable and normalize the row so its coefficient is 1.
        val newPivot = coeffs.keys.first()
        val pivotValue = coeffs.getValue(newPivot)
        val normalizedCoeffs = coeffs.mapValues { (_, v) -> v / pivotValue }
        val normalizedRow = LinearEquation(normalizedCoeffs, rhsX / pivotValue, rhsY / pivotValue)

        // Step 3: Back-substitute the new pivot into all existing basis rows that reference it.
        for ((existingPivot, existingRow) in basis.entries.toList()) {
            val factor = existingRow.coeffs[newPivot] ?: continue
            val updatedCoeffs = existingRow.coeffs.toMutableMap()
            for ((variable, normCoeff) in normalizedRow.coeffs) {
                val updated = (updatedCoeffs[variable] ?: Rational.ZERO) - factor * normCoeff
                if (updated.isZero) updatedCoeffs.remove(variable) else updatedCoeffs[variable] = updated
            }
            basis[existingPivot] = LinearEquation(
                coeffs = updatedCoeffs,
                rhsX = existingRow.rhsX - factor * normalizedRow.rhsX,
                rhsY = existingRow.rhsY - factor * normalizedRow.rhsY,
            )
        }

        basis[newPivot] = normalizedRow
    }

    val solution = basis[target]
        ?.takeIf { it.coeffs.size == 1 }!!

    return Point(solution.rhsX.toIntExact(), solution.rhsY.toIntExact())
}

private fun Day07Part1(input: List<String>): String {
    val shovel = resolve(input, target = "SHOVEL")
    return "${shovel.x},${shovel.y}"
}

private fun Day07Part2(input: List<String>): String {
    val x = resolveLinear(input, target = "X")
    return "${x.x},${x.y}"
}

fun main() {
    val input = input(day = 7)

    Day07Part1(input = input.sample()) shouldBe "10185,13797"
    Day07Part1(input = input.main()) shouldBe "14260,19169"

    Day07Part2(input = input.main()) shouldBe "14150,13947"
}