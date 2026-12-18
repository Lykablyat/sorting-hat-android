package com.sortinghat.app.data

import kotlin.random.Random

/**
 * Repository responsible for managing fortune lines and weighted random selection.
 * Fully offline and pre-populated with starter lines.
 */
class FortuneRepository(
    initialLines: List<FortuneLine> = defaultLines
) {
    private val lines: List<FortuneLine> = initialLines.toList()

    /**
     * Returns all available fortune lines.
     */
    fun getAllLines(): List<FortuneLine> = lines

    /**
     * Selects a random [FortuneLine] based on cumulative weighted probability.
     * Higher weight corresponds to a higher likelihood of being picked.
     *
     * @param random The [Random] instance to use (can be mocked for deterministic tests).
     * @return Selected [FortuneLine].
     */
    fun getRandomFortune(random: Random = Random.Default): FortuneLine {
        require(lines.isNotEmpty()) { "Replik listesi boş olamaz." }

        val totalWeight = lines.sumOf { it.weight.coerceAtLeast(0) }
        if (totalWeight <= 0) {
            return lines.random(random)
        }

        val target = random.nextInt(totalWeight)
        var accumulated = 0
        for (line in lines) {
            accumulated += line.weight.coerceAtLeast(0)
            if (target < accumulated) {
                return line
            }
        }

        return lines.last()
    }

    companion object {
        /**
         * 10 starter lines with rich Turkish thematic text,
         * audio resource keys (line_001 .. line_010), weights, and gift flags.
         */
        val defaultLines: List<FortuneLine> = listOf(
            FortuneLine(
                id = 1,
                text = "Hmm... Cesaret dolu bir yürek görüyorum! Cesurların evi seni bekliyor: GRYFFINDOR!",
                audioResName = "line_001",
                weight = 10,
                isGift = false
            ),
            FortuneLine(
                id = 2,
                text = "Kurnazlık, büyük bir hırs ve kararlılık... Evet, kaderin belli: SLYTHERIN!",
                audioResName = "line_002",
                weight = 10,
                isGift = false
            ),
            FortuneLine(
                id = 3,
                text = "Keskin bir zeka ve öğrenme açlığı... Kitapların ve bilgeliğin yolu: RAVENCLAW!",
                audioResName = "line_003",
                weight = 10,
                isGift = false
            ),
            FortuneLine(
                id = 4,
                text = "Sadakat, dürüstlük ve bitmek bilmeyen sabır... Hoş geldin: HUFFLEPUFF!",
                audioResName = "line_004",
                weight = 10,
                isGift = false
            ),
            FortuneLine(
                id = 5,
                text = "Aklından geçenleri okuyabiliyorum! Bugün senin şanslı günün, içindeki sihir parlıyor!",
                audioResName = "line_005",
                weight = 10,
                isGift = false
            ),
            FortuneLine(
                id = 6,
                text = "Kader çarkı döndü! Şapka konuştu: BÜYÜK SÜRPRİZ! Özel bir hediye kazandın!",
                audioResName = "line_006",
                weight = 2,
                isGift = true
            ),
            FortuneLine(
                id = 7,
                text = "Zor bir karar... Çok zor! Ama içindeki potansiyel sınır tanımıyor, efsanevi bir yol seni bekliyor!",
                audioResName = "line_007",
                weight = 10,
                isGift = false
            ),
            FortuneLine(
                id = 8,
                text = "Vay canına! Asırlar sonra ilk kez bu kadar saf bir şans görüyorum: KUTSAL HEDİYE KAZANDIN!",
                audioResName = "line_008",
                weight = 1,
                isGift = true
            ),
            FortuneLine(
                id = 9,
                text = "Şüphe yok, tereddüt yok! Sen doğuştan bir lidersin, adımların tarihi değiştirecek!",
                audioResName = "line_009",
                weight = 10,
                isGift = false
            ),
            FortuneLine(
                id = 10,
                text = "Gözlerindeki kıvılcımı görüyorum! Bu salondaki herkes senin gücüne şahit olacak!",
                audioResName = "line_010",
                weight = 10,
                isGift = false
            )
        )
    }
}
