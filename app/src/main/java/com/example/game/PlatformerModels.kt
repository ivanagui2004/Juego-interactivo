package com.example.game

data class Player(
    val x: Float,
    val y: Float,
    val width: Float = 170f,
    val height: Float = 220f,
    val velocityX: Float = 0f,
    val velocityY: Float = 0f,
    val isOnGround: Boolean = false
)

data class Platform(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val tileType: Int = 1
)

data class Coin(
    val x: Float,
    val y: Float,
    val radius: Float = 34f
)

data class PlatformerGameState(
    val player: Player,
    val platforms: List<Platform>,
    val coins: List<Coin> = emptyList(),
    val score: Int = 0,
    val coinsCollected: Int = 0,
    val isGameOver: Boolean = false
)