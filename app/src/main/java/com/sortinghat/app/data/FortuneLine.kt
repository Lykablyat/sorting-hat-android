package com.sortinghat.app.data

/**
 * Represents a single fortune/sorting line spoken by the hat.
 *
 * @property id Unique identifier for the fortune line.
 * @property text The display text in Turkish shown on the screen.
 * @property audioResName Name of the raw audio resource (e.g. "line_001" for R.raw.line_001).
 * @property weight Weighted probability for selection (common: 10, rare/prize: 1-2).
 * @property isGift Whether this line represents a special prize/gift winning event.
 */
data class FortuneLine(
    val id: Int,
    val text: String,
    val audioResName: String,
    val weight: Int = 10,
    val isGift: Boolean = false
)
