package com.zorindisplays.baccarat.emulator

import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.PairResult
import com.zorindisplays.baccarat.model.Winner
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlin.random.Random

sealed interface DemoEvent {
    data class Hand(val result: GameResult) : DemoEvent
    data class NewShoe(val shoeNumber: Int) : DemoEvent
}

class Emulator(
    private val decks: Int = 8,
    private val maxHandsPerShoe: Int = 72,
    private val delayMs: Long = 650L,
    seed: Int? = null
) {
    private val rng: Random = seed?.let { Random(it) } ?: Random.Default

    private val _events = MutableSharedFlow<DemoEvent>(
        replay = 0,
        extraBufferCapacity = 128
    )
    val events: SharedFlow<DemoEvent> = _events

    private var job: Job? = null

    private var shoeNumber = 1
    private var handNumber = 1               // 1..72 (в текущем башмаке)
    private var handsInThisShoe = 0          // 0..71

    private var shoe: ArrayDeque<Card> = ArrayDeque()

    /**
     * startShoeNumber — текущий shoe на табло
     * startHandNumber — следующая раздача (results.size + 1)
     */
    fun start(
        scope: CoroutineScope,
        startShoeNumber: Int = 1,
        startHandNumber: Int = 1
    ) {
        if (job?.isActive == true) return

        // синхронизируем счётчики под текущую историю
        shoeNumber = startShoeNumber.coerceAtLeast(1)
        handNumber = startHandNumber.coerceIn(1, maxHandsPerShoe) // если вдруг 999 — прижмём
        handsInThisShoe = (handNumber - 1).coerceIn(0, maxHandsPerShoe - 1)

        // делаем “виртуальный” башмак (карты не обязаны совпадать с реально уже сыгранными)
        if (shoe.isEmpty()) newShoe(shoeNumber)

        job = scope.launch(Dispatchers.Default) {
            while (isActive) {
                val hand = dealOneHand()
                _events.tryEmit(DemoEvent.Hand(hand))

                delay(delayMs)

                handsInThisShoe++
                handNumber++

                if (handsInThisShoe >= maxHandsPerShoe) {
                    shoeNumber++
                    newShoe(shoeNumber)
                    _events.tryEmit(DemoEvent.NewShoe(shoeNumber))
                } else if (shoe.size < 20) {
                    shoeNumber++
                    newShoe(shoeNumber)
                    _events.tryEmit(DemoEvent.NewShoe(shoeNumber))
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    fun resetToShoe1() {
        stop()
        shoeNumber = 1
        newShoe(shoeNumber)
    }

    private fun newShoe(newShoeNumber: Int) {
        shoe = ArrayDeque(buildShoe(decks).shuffled(rng))
        shoeNumber = newShoeNumber
        handNumber = 1
        handsInThisShoe = 0
    }

    private fun buildShoe(decks: Int): List<Card> {
        val oneDeck = mutableListOf<Card>()
        for (s in Suit.entries) {
            for (r in Rank.entries) {
                oneDeck += Card(r, s)
            }
        }
        val full = ArrayList<Card>(52 * decks)
        repeat(decks) { full.addAll(oneDeck) }
        return full
    }

    private fun draw(): Card {
        return shoe.removeFirstOrNull()
            ?: run {
                shoeNumber++
                newShoe(shoeNumber)
                shoe.removeFirst()
            }
    }

    private enum class Suit { CLUBS, DIAMONDS, HEARTS, SPADES }

    private enum class Rank(val baccaratValue: Int) {
        A(1),
        TWO(2),
        THREE(3),
        FOUR(4),
        FIVE(5),
        SIX(6),
        SEVEN(7),
        EIGHT(8),
        NINE(9),
        TEN(0),
        J(0),
        Q(0),
        K(0)
    }

    private data class Card(val rank: Rank, val suit: Suit) {
        val value: Int get() = rank.baccaratValue
    }

    private fun dealOneHand(): GameResult {
        val p1 = draw()
        val b1 = draw()
        val p2 = draw()
        val b2 = draw()

        val playerPair = p1.rank == p2.rank
        val bankerPair = b1.rank == b2.rank

        var pTotal = (p1.value + p2.value) % 10
        var bTotal = (b1.value + b2.value) % 10

        val natural = (pTotal == 8 || pTotal == 9 || bTotal == 8 || bTotal == 9)

        var playerThird: Card? = null

        if (!natural) {
            if (pTotal <= 5) {
                playerThird = draw()
                pTotal = (pTotal + playerThird.value) % 10
            }

            if (shouldBankerDraw(bTotal, playerThird)) {
                val bankerThird = draw()
                bTotal = (bTotal + bankerThird.value) % 10
            }
        }

        val winner = when {
            pTotal > bTotal -> Winner.PLAYER
            bTotal > pTotal -> Winner.BANKER
            else -> Winner.TIE
        }

        return GameResult(
            handNumber = handNumber,
            winner = winner,
            playerScore = pTotal,
            bankerScore = bTotal,
            pair = PairResult(player = playerPair, banker = bankerPair),
            natural = natural
        )
    }

    private fun shouldBankerDraw(bankerTotal: Int, playerThird: Card?): Boolean {
        if (playerThird == null) return bankerTotal <= 5

        val p3 = playerThird.value
        return when (bankerTotal) {
            0, 1, 2 -> true
            3 -> p3 != 8
            4 -> p3 in 2..7
            5 -> p3 in 4..7
            6 -> p3 == 6 || p3 == 7
            else -> false
        }
    }
}