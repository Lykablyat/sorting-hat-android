package com.sortinghat.app

import com.sortinghat.app.data.FortuneLine
import com.sortinghat.app.data.FortuneRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FortuneRepositoryTest {

    @Test
    fun testDefaultLinesCountAndIntegrity() {
        val repo = FortuneRepository()
        val lines = repo.getAllLines()

        assertEquals(10, lines.size)
        assertTrue("At least one gift line should exist", lines.any { it.isGift })
        assertTrue("Common lines should exist", lines.any { !it.isGift })

        lines.forEach { line ->
            assertTrue("ID must be positive", line.id > 0)
            assertTrue("Text must not be blank", line.text.isNotBlank())
            assertTrue("Audio resource name must not be blank", line.audioResName.isNotBlank())
            assertTrue("Weight must be positive", line.weight > 0)
        }
    }

    @Test
    fun testDeterministicWeightedSelection() {
        val testLines = listOf(
            FortuneLine(1, "A", "line_a", weight = 10, isGift = false),
            FortuneLine(2, "B", "line_b", weight = 20, isGift = false),
            FortuneLine(3, "C", "line_c", weight = 2, isGift = true)
        )
        val repo = FortuneRepository(testLines)

        // totalWeight = 10 + 20 + 2 = 32
        // 0..9 -> A
        // 10..29 -> B
        // 30..31 -> C

        // Mock random providing deterministic integers
        fun mockRandom(fixedValue: Int) = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(until: Int): Int = fixedValue
        }

        assertEquals(1, repo.getRandomFortune(mockRandom(0)).id)
        assertEquals(1, repo.getRandomFortune(mockRandom(9)).id)
        assertEquals(2, repo.getRandomFortune(mockRandom(10)).id)
        assertEquals(2, repo.getRandomFortune(mockRandom(29)).id)
        assertEquals(3, repo.getRandomFortune(mockRandom(30)).id)
        assertEquals(3, repo.getRandomFortune(mockRandom(31)).id)
    }

    @Test
    fun testStatisticalWeightedDistribution() {
        val repo = FortuneRepository()
        val lines = repo.getAllLines()
        val totalWeight = lines.sumOf { it.weight }

        val iterations = 50000
        val counts = mutableMapOf<Int, Int>()

        repeat(iterations) {
            val fortune = repo.getRandomFortune()
            counts[fortune.id] = (counts[fortune.id] ?: 0) + 1
        }

        // Verify every line is selected
        lines.forEach { line ->
            val count = counts[line.id] ?: 0
            assertTrue("Line ${line.id} should have been selected at least once", count > 0)

            // Expected proportion
            val expectedProportion = line.weight.toDouble() / totalWeight
            val actualProportion = count.toDouble() / iterations

            // Tolerance of ±2.5% given 50k samples
            val error = kotlin.math.abs(actualProportion - expectedProportion)
            assertTrue(
                "Line ${line.id} proportion $actualProportion deviated too far from $expectedProportion (error=$error)",
                error < 0.025
            )
        }
    }

    @Test
    fun testSingleItemRepository() {
        val singleLine = FortuneLine(99, "Tek Replik", "line_099", weight = 5, isGift = true)
        val repo = FortuneRepository(listOf(singleLine))

        val result = repo.getRandomFortune()
        assertEquals(99, result.id)
        assertTrue(result.isGift)
    }
}
