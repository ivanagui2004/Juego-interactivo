package com.example.game.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.Coin
import com.example.game.Platform
import com.example.game.PlatformerGameState
import com.example.game.Player
import com.example.game.R
import kotlin.math.cos
import kotlin.math.sin
import android.util.Log
import androidx.compose.material3.TextField

private const val Gravity = 0.82f
private const val JumpForce = -30f
private const val PlatformSpeed = 4.4f
private const val PlayerVisualYOffset = 48f
private const val GameOverFallMargin = 180f
private const val LongJumpForce = -20f
private const val BackDashForce = -26f
private const val LongJumpForwardForce = 32f
private const val PlayerReturnSpeed = 0.018f
private const val SwipeLongJumpThreshold = 70f


@Composable
fun PlatformerGameScreen(
    onExitToMenu: () -> Unit,
    onCoinsEarned: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFBDE7FF))
    ) {
        val density = LocalDensity.current
        val screenWidth = with(density) { maxWidth.toPx() }
        val screenHeight = with(density) { maxHeight.toPx() }
        val basePlayerX = screenWidth * 0.18f
        val context = LocalContext.current
        val playerWalkSheet = ImageBitmap.imageResource(
            id = R.drawable.player_walk_sheet
        )

        val playerJumpUp = ImageBitmap.imageResource(
            id = R.drawable.player_jump_up
        )

        val playerJumpFall = ImageBitmap.imageResource(
            id = R.drawable.player_jump_fall
        )

        val playerDashBitmap = ImageBitmap.imageResource(
            id = R.drawable.player_dash
        )
        val playerDashBackBitmap = ImageBitmap.imageResource(
            id = R.drawable.player_dash_back
        )
        val playerRunFrames = listOf(
            ImageBitmap.imageResource(id = R.drawable.player_run_1),
            ImageBitmap.imageResource(id = R.drawable.player_run_2),
            ImageBitmap.imageResource(id = R.drawable.player_run_3),
            ImageBitmap.imageResource(id = R.drawable.player_run_4)
        )

        val coinBitmap = ImageBitmap.imageResource(
            id = R.drawable.coin
        )
        val groundTile1 = ImageBitmap.imageResource(
            id = R.drawable.ground_tile_1
        )

        val groundTile2 = ImageBitmap.imageResource(
            id = R.drawable.ground_tile_2
        )

        val groundTile3 = ImageBitmap.imageResource(
            id = R.drawable.ground_tile_3
        )

        val floatingPlatformBitmap = ImageBitmap.imageResource(
            id = R.drawable.floating_platform
        )

        val antSheetBitmap = ImageBitmap.imageResource(
            id = R.drawable.ant_sheet
        )

        val grassSwaySheet = ImageBitmap.imageResource(
            id = R.drawable.grass_sway_sheet
        )

        val gameBackgroundBitmap = ImageBitmap.imageResource(
            id = R.drawable.game_background
        )

        var highScore by remember {
            mutableStateOf(loadHighScore(context))
        }

        var gameState by remember(screenWidth, screenHeight) {
            mutableStateOf(
                createInitialGameState(
                    screenWidth = screenWidth,
                    screenHeight = screenHeight
                )
            )
        }

        var isPaused by remember {
            mutableStateOf(false)
        }
        var wereRunCoinsSaved by remember {
            mutableStateOf(false)
        }
        var worldTime by remember {
            mutableStateOf(0f)
        }
        var dashAnimationTime by remember {
            mutableStateOf(0f)
        }
        var cameraOffsetX by remember {
            mutableStateOf(0f)
        }
        var isFacingRight by remember {
            mutableStateOf(true)
        }
        fun saveRunCoinsIfNeeded() {
            if (!wereRunCoinsSaved && gameState.coinsCollected > 0) {
                onCoinsEarned(gameState.coinsCollected)
                wereRunCoinsSaved = true
            }
        }
        LaunchedEffect(isPaused) {
            var lastFrameTime = 0L

            while (!isPaused) {
                withFrameMillis { frameTime ->
                    if (lastFrameTime != 0L) {
                        val deltaSeconds = (frameTime - lastFrameTime) / 1000f
                        worldTime += deltaSeconds
                    }

                    lastFrameTime = frameTime
                }
            }
        }

        LaunchedEffect(screenWidth, screenHeight, gameState.isGameOver, isPaused) {
            while (!gameState.isGameOver && !isPaused) {
                delay(16L)
                if (gameState.platforms.isEmpty()) {
                    continue
                }
                if (dashAnimationTime > 0f) {
                    dashAnimationTime = (dashAnimationTime - 0.016f).coerceAtLeast(0f)
                }

                val player = gameState.player
                val movedPlatforms = gameState.platforms
                if (movedPlatforms.isEmpty()) {
                    continue
                }
                val movedCoins = gameState.coins

                val visiblePlatforms =
                    movedPlatforms.filter { platform ->

                        platform.x + platform.width >
                                cameraOffsetX - screenWidth * 1.2f
                    }

                val visibleCoins =
                    movedCoins.filter { coin ->

                        coin.x + coin.radius >
                                cameraOffsetX - screenWidth * 1.2f
                    }
                if (visiblePlatforms.isEmpty()) {

                    gameState = createInitialGameState(
                        screenWidth = screenWidth,
                        screenHeight = screenHeight
                    )

                    continue
                }

                val activePlatforms =
                    if (
                        visiblePlatforms.last().x +
                        visiblePlatforms.last().width
                        <
                        cameraOffsetX + screenWidth * 1.2f
                    ) {

                        generatePlatformsAhead(
                            platforms = visiblePlatforms,
                            screenWidth = screenWidth,
                            screenHeight = screenHeight
                        )

                    } else {

                        visiblePlatforms
                    }
                if (activePlatforms.isEmpty()) {

                    gameState = createInitialGameState(
                        screenWidth = screenWidth,
                        screenHeight = screenHeight
                    )

                    continue
                }
                val activeCoins = generateCoinsAhead(
                    platforms = activePlatforms,
                    coins = visibleCoins,
                    screenWidth = screenWidth
                )

                val nextVelocityY = player.velocityY + Gravity
                val nextY =
                    (player.y + nextVelocityY)
                        .coerceAtLeast(0f)
                val friction =
                    if (player.isOnGround)
                        0.88f
                    else
                        0.90f

                val nextVelocityX =
                    if (
                        kotlin.math.abs(player.velocityX) < 0.25f
                    ) {
                        0f
                    } else {
                        player.velocityX * friction
                    }

                val targetX = if (player.isOnGround) {
                    basePlayerX
                } else {
                    player.x + nextVelocityX
                }

                val nextX =
                    (player.x + nextVelocityX)
                        .coerceAtLeast(0f)


                val previousPlayerBottom = player.y + player.height
                val nextPlayerBottom = nextY + player.height
                val hitboxPaddingLeft = 26f
                val hitboxPaddingRight = 18f

                val playerLeft = player.x + hitboxPaddingLeft
                val playerRight = player.x + player.width - hitboxPaddingRight

                val nearbyPlatforms =
                    activePlatforms.filter { platform ->

                        platform.x + platform.width >
                                player.x - screenWidth * 0.5f &&

                                platform.x <
                                player.x + screenWidth
                    }

                val landingPlatform =
                    nearbyPlatforms.firstOrNull { platform ->
                    val platformLeft = platform.x
                    val platformRight = platform.x + platform.width

                    val isHorizontallyOverlapping =
                        playerRight > platformLeft && playerLeft < platformRight

                    val wasAbovePlatform = previousPlayerBottom <= platform.y
                    val isFallingOntoPlatform = nextPlayerBottom >= platform.y

                    isHorizontallyOverlapping && wasAbovePlatform && isFallingOntoPlatform
                }

                val updatedPlayer = if (landingPlatform != null) {
                    player.copy(
                        x = nextX,
                        y = landingPlatform.y - player.height,
                        velocityX = nextVelocityX,
                        velocityY = 0f,
                        isOnGround = true
                    )
                } else {
                    player.copy(
                        x = nextX,
                        y = nextY,
                        velocityX = nextVelocityX,
                        velocityY = nextVelocityY,
                        isOnGround = false
                    )
                }
                cameraOffsetX =
                    (
                            updatedPlayer.x -
                                    screenWidth * 0.22f
                            ).coerceAtLeast(0f)

                val isGameOver = updatedPlayer.y > screenHeight + GameOverFallMargin
                if (isGameOver && gameState.score > highScore) {
                    highScore = gameState.score
                    saveHighScore(context, highScore)
                }
                if (isGameOver) {
                    Log.d(
                        "GAME",
                        "Game Over"
                    )
                    saveRunCoinsIfNeeded()
                }

                val collectedCoins = activeCoins.filter { coin ->
                    isPlayerTouchingCoin(updatedPlayer, coin)
                }

                val remainingCoins = activeCoins.filterNot { coin ->
                    isPlayerTouchingCoin(updatedPlayer, coin)
                }

                val coinsGained = collectedCoins.size
                if (coinsGained > 0) {

                    Log.d(
                        "GAME",
                        "Moneda recogida"
                    )
                }

                gameState = gameState.copy(
                    player = updatedPlayer,
                    platforms = activePlatforms,
                    coins = remainingCoins,
                    score = maxOf(
                        gameState.score,
                        (updatedPlayer.x / 10f).toInt()
                    ),
                    coinsCollected = gameState.coinsCollected + coinsGained,
                    isGameOver = isGameOver
                )


            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()

                .pointerInput(
                    gameState.player.isOnGround,
                    gameState.isGameOver,
                    isPaused
                ) {

                    var totalDragX = 0f
                    var totalDragY = 0f

                    detectDragGestures(

                        onDragStart = {

                            totalDragX = 0f
                            totalDragY = 0f
                        },

                        onDragEnd = {

                            if (
                                totalDragY < -80f &&
                                gameState.player.isOnGround &&
                                !gameState.isGameOver &&
                                !isPaused
                            ) {

                                gameState = gameState.copy(
                                    player = gameState.player.copy(
                                        velocityY = JumpForce,
                                        isOnGround = false
                                    )
                                )

                                return@detectDragGestures
                            }

                            if (
                                kotlin.math.abs(totalDragX) >
                                SwipeLongJumpThreshold &&

                                !gameState.isGameOver &&
                                !isPaused &&

                                (
                                        gameState.player.isOnGround ||

                                                gameState.player.y <
                                                screenHeight * 0.72f
                                        )
                            ) {

                                dashAnimationTime = 0.18f

                                isFacingRight =
                                    totalDragX >= 0f

                                gameState = gameState.copy(
                                    player = gameState.player.copy(

                                        velocityX =
                                            if (totalDragX > 0f)
                                                LongJumpForwardForce
                                            else
                                                BackDashForce,

                                        velocityY = 0f,
                                        isOnGround = false
                                    )
                                )
                            }
                        },

                        onDrag = { change, dragAmount ->

                            totalDragX += dragAmount.x
                            totalDragY += dragAmount.y

                            change.consume()
                        }
                    )
                }
        ) {
            val groundHeight = size.height * 0.18f
            val groundTop = size.height - groundHeight
            drawIllustratedBackground(
                background = gameBackgroundBitmap,
                screenWidth = size.width,
                screenHeight = size.height,
                worldTime = worldTime
            )

            gameState.platforms.forEach { platform ->
                val isNearCamera =
                    platform.x - cameraOffsetX <
                            size.width * 1.5f
                val isGroundPlatform =
                    platform.y >= groundTop - 4f || platform.height > groundHeight * 0.5f

                if (isGroundPlatform) {
                    val selectedTile = when (platform.tileType) {
                        1 -> groundTile1
                        2 -> groundTile2
                        else -> groundTile3
                    }

                    val groundVisualY = platform.y - platform.height * 0.18f
                    val groundVisualHeight = size.height - groundVisualY

                    drawImage(
                        image = selectedTile,
                        dstOffset = IntOffset(
                            (platform.x - cameraOffsetX).toInt(),
                            groundVisualY.toInt()
                        ),
                        dstSize = IntSize(
                            platform.width.toInt(),
                            groundVisualHeight.toInt()
                        )
                    )
                    drawGrassBackRow(
                        grassSheet = grassSwaySheet,
                        platform = platform,
                        groundVisualY = groundVisualY,
                        worldTime = worldTime,
                        cameraOffsetX = cameraOffsetX
                    )
                    if (isNearCamera) {

                    drawGroundLife(
                        platform = platform,
                        groundVisualY = groundVisualY,
                        worldTime = worldTime,
                        screenWidth = size.width,
                        antSheetBitmap = antSheetBitmap,
                        cameraOffsetX = cameraOffsetX
                    )}
                } else {
                    val visualWidth = platform.width * 1.35f
                    val visualHeight = (visualWidth / 1.55f).coerceIn(190f, 310f)

                    val visualX = platform.x - cameraOffsetX - (visualWidth - platform.width) / 2f
                    val visualY = platform.y - visualHeight * 0.20f

                    drawImage(
                        image = floatingPlatformBitmap,
                        dstOffset = IntOffset(
                            visualX.toInt(),
                            visualY.toInt()
                        ),
                        dstSize = IntSize(
                            visualWidth.toInt(),
                            visualHeight.toInt()
                        )
                    )
                    drawFloatingPlatformMagic(
                        visualX = visualX,
                        visualY = visualY,
                        visualWidth = visualWidth,
                        visualHeight = visualHeight,
                        worldTime = worldTime
                    )
                }
            }

            gameState.coins.forEach { coin ->

                drawImage(
                    image = coinBitmap,

                    dstOffset = IntOffset(
                        (coin.x - cameraOffsetX - coin.radius).toInt(),
                        (coin.y - coin.radius).toInt()
                    ),

                    dstSize = IntSize(
                        (coin.radius * 2).toInt(),
                        (coin.radius * 2).toInt()
                    )
                )
            }


            clipRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height
            ) {

                when {

                    dashAnimationTime > 0f -> {

                        drawPlayerDashFrame(
                            frame =
                                if (isFacingRight)
                                    playerDashBitmap
                                else
                                    playerDashBackBitmap,

                            player = gameState.player,
                            cameraOffsetX = cameraOffsetX
                        )
                    }

                    gameState.player.isOnGround -> {

                        drawPlayerRunAnimation(
                            frames = playerRunFrames,
                            player = gameState.player,
                            worldTime = worldTime,
                            cameraOffsetX = cameraOffsetX
                        )
                    }

                    else -> {

                        val isJumpingUp =
                            gameState.player.velocityY < 0f

                        val jumpFrame =
                            if (isJumpingUp)
                                playerJumpUp
                            else
                                playerJumpFall

                        drawPlayerJumpFrame(
                            frame = jumpFrame,
                            player = gameState.player,
                            isJumpingUp = isJumpingUp,
                            cameraOffsetX = cameraOffsetX
                        )
                    }
                }
            }
            gameState.platforms.forEach { platform ->
                val isGroundPlatform =
                    platform.y >= groundTop - 4f || platform.height > groundHeight * 0.5f

                if (isGroundPlatform) {
                    val groundVisualY = platform.y - platform.height * 0.18f

                    drawGrassFrontRow(
                        grassSheet = grassSwaySheet,
                        platform = platform,
                        groundVisualY = groundVisualY,
                        worldTime = worldTime,
                        cameraOffsetX = cameraOffsetX
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 56.dp)
        ) {
            Text(
                text = "Metros: ${gameState.score}",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF102A43)
            )

            Text(
                text = "Record: $highScore",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF102A43)
            )
            Text(
                text = "Monedas: ${gameState.coinsCollected}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF102A43)
            )

        }
        if (!gameState.isGameOver && !isPaused) {
            Button(
                onClick = {
                    isPaused = true
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 56.dp, end = 16.dp)
            ) {
                Text(text = "Pausa")
            }
        }

        if (isPaused && !gameState.isGameOver) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Pausa",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )

                Text(
                    text = "Monedas de esta partida: ${gameState.coinsCollected}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.padding(top = 12.dp, bottom = 16.dp)
                )

                Button(
                    onClick = {
                        isPaused = false
                    }
                ) {
                    Text(text = "Continuar")
                }

                Button(
                    onClick = {
                        saveRunCoinsIfNeeded()
                        onExitToMenu()
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(text = "Salir al menú")
                }

            }
        }

        if (gameState.isGameOver) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Game Over",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF102A43)
                )

                Text(
                    text = "Distancia: ${gameState.score}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF102A43),
                    modifier = Modifier.padding(top = 8.dp)
                )

                Text(
                    text = "Monedas: ${gameState.coinsCollected}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF102A43),
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )


                Button(
                    onClick = {
                        Log.d(
                            "GAME",
                            "Reinicio de partida"
                        )
                        dashAnimationTime = 0f
                        gameState = createInitialGameState(
                            screenWidth = screenWidth,
                            screenHeight = screenHeight
                        )
                        cameraOffsetX = 0f
                        wereRunCoinsSaved = false
                    }
                ) {

                    Text(text = "Reintentar")
                }
                Button(
                    onClick = {
                        saveRunCoinsIfNeeded()
                        onExitToMenu()
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(text = "Salir al menú")
                }
            }
        }
    }
}

private fun createInitialGameState(
    screenWidth: Float,
    screenHeight: Float
): PlatformerGameState {

    val groundHeight = screenHeight * 0.18f
    val groundTop = screenHeight - groundHeight

    val initialPlatforms =
        generatePlatformsAhead(
            platforms = listOf(

                Platform(
                    x = -screenWidth * 0.2f,
                    y = groundTop,
                    width = randomBetween(
                        screenWidth * 0.55f,
                        screenWidth * 0.9f
                    ),
                    height = groundHeight,
                    tileType = Random.nextInt(1, 4)
                )
            ),

            screenWidth = screenWidth,
            screenHeight = screenHeight
        )
    val spawnPlatform = initialPlatforms.first()
    return PlatformerGameState(

    player = Player(
        x = spawnPlatform.x + 120f,
        y = spawnPlatform.y - 220f,
        isOnGround = true
    ),

        platforms = initialPlatforms
    )
}

private fun generatePlatformsAhead(
    platforms: List<Platform>,
    screenWidth: Float,
    screenHeight: Float
): List<Platform> {
    val groundHeight = screenHeight * 0.18f
    val groundTop = screenHeight - groundHeight

    val initialPlatforms = if (platforms.isEmpty()) {
        listOf(
            Platform(
                x = screenWidth,
                y = groundTop,
                width = screenWidth * 0.75f,
                height = groundHeight
            )
        )
    } else {
        platforms
    }

    val result = initialPlatforms.toMutableList()

    while (
        result.isNotEmpty() &&
        result.last().x <
        (
                result.firstOrNull()?.x ?: 0f
                ) + screenWidth * 2.2f
    ){
        val lastPlatform = result.last()

        val gap = randomBetween(
            min = screenWidth * 0.14f,
            max = screenWidth * 0.34f
        )

        val isGroundPlatform = Random.nextInt(0, 4) != 0

        val width = if (isGroundPlatform) {
            randomBetween(
                min = screenWidth * 0.55f,
                max = screenWidth * 1.05f
            )
        } else {
            randomBetween(
                min = screenWidth * 0.42f,
                max = screenWidth * 0.62f
            )
        }

        val platformY = if (isGroundPlatform) {
            groundTop
        } else {
            groundTop - randomBetween(
                min = screenHeight * 0.05f,
                max = screenHeight * 0.13f
            )
        }

        val platformHeight = if (isGroundPlatform) {
            groundHeight
        } else {
            78f
        }

        result.add(
            Platform(
                x = lastPlatform.x + lastPlatform.width + gap,
                y = platformY,
                width = width,
                height = platformHeight,
                tileType = Random.nextInt(1, 4)
            )
        )
    }

    return result
}

private fun generateCoinsAhead(
    platforms: List<Platform>,
    coins: List<Coin>,
    screenWidth: Float
): List<Coin> {
    val result = coins.toMutableList()

    platforms.forEach { platform ->

        val platformCenterX =
            platform.x + platform.width * 0.5f

        val coinY = platform.y - 38f

        val alreadyHasCoin = result.any { coin ->

            coin.x >= platform.x &&
                    coin.x <= platform.x + platform.width
        }

        val shouldCreateCoin =
            platform.x > coins.lastOrNull()?.x ?: -99999f
                    platform.width > screenWidth * 0.40f &&
                    !alreadyHasCoin

        if (shouldCreateCoin) {

            result.add(
                Coin(
                    x = platformCenterX,
                    y = coinY
                )
            )
        }
    }

    return result
}

private fun randomBetween(
    min: Float,
    max: Float
): Float {
    return min + Random.nextFloat() * (max - min)
}

private fun isPlayerTouchingCoin(
    player: Player,
    coin: Coin
): Boolean {
    val closestX = coin.x.coerceIn(player.x, player.x + player.width)
    val closestY = coin.y.coerceIn(player.y, player.y + player.height)

    val distanceX = coin.x - closestX
    val distanceY = coin.y - closestY

    return distanceX * distanceX + distanceY * distanceY <= coin.radius * coin.radius
}

private fun DrawScope.drawIllustratedBackground(
    background: ImageBitmap,
    screenWidth: Float,
    screenHeight: Float,
    worldTime: Float
) {
    val cycleDuration = 180f
    val cycleProgress = (worldTime % cycleDuration) / cycleDuration

    val nightAmount = sin(cycleProgress * Math.PI * 2).toFloat()
        .coerceAtLeast(0f)

    drawImage(
        image = background,
        dstOffset = IntOffset(0, 0),
        dstSize = IntSize(
            screenWidth.toInt(),
            screenHeight.toInt()
        )
    )

    drawRect(
        color = Color(0xFF071226).copy(alpha = nightAmount * 0.42f),
        size = Size(screenWidth, screenHeight)
    )

    val warmAmount = (1f - nightAmount) *
            sin(cycleProgress * Math.PI).toFloat().coerceAtLeast(0f)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFD27A).copy(alpha = warmAmount * 0.16f),
                Color.Transparent,
                Color(0xFF5AA7FF).copy(alpha = nightAmount * 0.10f)
            )
        ),
        size = Size(screenWidth, screenHeight)
    )

    if (nightAmount > 0.35f) {
        repeat(26) { index ->
            val starX = (screenWidth * ((index * 43 % 100) / 100f) + worldTime * 1.2f) % screenWidth
            val starY = screenHeight * (0.05f + ((index * 29 % 38) / 100f))

            val pulse = sin(worldTime * 2.4f + index).toFloat()
            val alpha = (0.35f + pulse * 0.20f).coerceIn(0.12f, 0.55f)

            drawCircle(
                color = Color.White.copy(alpha = nightAmount * alpha),
                radius = 1.5f + (index % 3),
                center = Offset(starX, starY)
            )
        }
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFFEAF7FF).copy(alpha = 0.10f),
                Color(0xFF14345A).copy(alpha = nightAmount * 0.16f)
            )
        ),
        size = Size(screenWidth, screenHeight)
    )
}

private fun DrawScope.drawDynamicBackground(
    screenWidth: Float,
    screenHeight: Float,
    worldTime: Float
) {
    val cycleDuration = 180f
    val cycleProgress = (worldTime % cycleDuration) / cycleDuration

    val nightAmount = sin(cycleProgress * Math.PI * 2).toFloat()
        .coerceAtLeast(0f)

    val skyTop = lerpColor(Color(0xFFA8D8FF), Color(0xFF11182F), nightAmount)
    val skyBottom = lerpColor(Color(0xFFE4F7FF), Color(0xFF31476F), nightAmount)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(skyTop, skyBottom)
        ),
        size = Size(screenWidth, screenHeight)
    )

    val orbX = screenWidth * cycleProgress
    val orbY =
        screenHeight * (0.18f + 0.08f * sin(cycleProgress * Math.PI * 2).toFloat())

    drawCircle(
        color = lerpColor(Color(0xFFFFD36A), Color(0xFFE7ECFF), nightAmount),
        radius = 38f,
        center = Offset(orbX, orbY)
    )

    if (nightAmount > 0.25f) {
        repeat(28) { index ->
            val starX = (screenWidth * ((index * 41 % 100) / 100f) + worldTime * 2f) % screenWidth
            val starY = screenHeight * (0.06f + ((index * 23 % 42) / 100f))

            drawCircle(
                color = Color.White.copy(alpha = nightAmount * 0.85f),
                radius = 1.4f + (index % 3),
                center = Offset(starX, starY)
            )
        }
    }

    drawMountainRange(
        screenWidth = screenWidth,
        baseY = screenHeight * 0.58f,
        height = screenHeight * 0.18f,
        worldTime = worldTime,
        speed = 3f,
        color = lerpColor(Color(0xFF8EB9B0), Color(0xFF263655), nightAmount),
        alpha = 0.45f
    )

    drawMountainRange(
        screenWidth = screenWidth,
        baseY = screenHeight * 0.68f,
        height = screenHeight * 0.22f,
        worldTime = worldTime,
        speed = 6f,
        color = lerpColor(Color(0xFF6A9B82), Color(0xFF1E2D46), nightAmount),
        alpha = 0.62f
    )

    drawMountainRange(
        screenWidth = screenWidth,
        baseY = screenHeight * 0.80f,
        height = screenHeight * 0.16f,
        worldTime = worldTime,
        speed = 11f,
        color = lerpColor(Color(0xFF4F7F68), Color(0xFF17243A), nightAmount),
        alpha = 0.78f
    )

    drawMistBand(
        screenWidth = screenWidth,
        screenHeight = screenHeight,
        y = screenHeight * 0.56f,
        worldTime = worldTime,
        speed = 5f,
        alpha = 0.12f + nightAmount * 0.08f
    )

    drawMistBand(
        screenWidth = screenWidth,
        screenHeight = screenHeight,
        y = screenHeight * 0.72f,
        worldTime = worldTime,
        speed = 9f,
        alpha = 0.10f + nightAmount * 0.06f
    )
}

private fun DrawScope.drawMountainRange(
    screenWidth: Float,
    baseY: Float,
    height: Float,
    worldTime: Float,
    speed: Float,
    color: Color,
    alpha: Float
) {
    val segmentWidth = screenWidth / 6f
    val offset = (worldTime * speed) % segmentWidth

    val path = Path()
    path.moveTo(-segmentWidth - offset, baseY)

    var x = -segmentWidth - offset
    var index = 0

    while (x < screenWidth + segmentWidth) {
        val peakHeight = height * (0.45f + ((index * 37 % 55) / 100f))
        val peakX = x + segmentWidth * 0.5f
        val nextX = x + segmentWidth

        path.quadraticBezierTo(
            x + segmentWidth * 0.25f,
            baseY - peakHeight,
            peakX,
            baseY - peakHeight * 0.72f
        )

        path.quadraticBezierTo(
            x + segmentWidth * 0.75f,
            baseY - peakHeight * 0.38f,
            nextX,
            baseY
        )

        x = nextX
        index++
    }

    path.lineTo(screenWidth + segmentWidth, baseY + height)
    path.lineTo(-segmentWidth - offset, baseY + height)
    path.close()

    drawPath(
        path = path,
        color = color.copy(alpha = alpha)
    )
}

private fun DrawScope.drawMistBand(
    screenWidth: Float,
    screenHeight: Float,
    y: Float,
    worldTime: Float,
    speed: Float,
    alpha: Float
) {
    val bandHeight = screenHeight * 0.10f
    val offset = (worldTime * speed) % screenWidth

    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0f),
                Color.White.copy(alpha = alpha),
                Color.White.copy(alpha = alpha * 0.45f),
                Color.White.copy(alpha = 0f)
            ),
            startX = -offset,
            endX = screenWidth - offset
        ),
        topLeft = Offset(0f, y),
        size = Size(screenWidth, bandHeight)
    )
}

private fun lerpColor(
    start: Color,
    end: Color,
    amount: Float
): Color {
    return Color(
        red = start.red + (end.red - start.red) * amount,
        green = start.green + (end.green - start.green) * amount,
        blue = start.blue + (end.blue - start.blue) * amount,
        alpha = start.alpha + (end.alpha - start.alpha) * amount
    )
}

private fun DrawScope.drawGrassBackRow(
    grassSheet: ImageBitmap,
    platform: Platform,
    groundVisualY: Float,
    worldTime: Float,
    cameraOffsetX: Float
) {
    val columns = 4
    val frameWidth = grassSheet.width / columns
    val frameHeight = grassSheet.height
    val frame = ((worldTime * 5f) % columns).toInt()

    drawGrassRow(
        grassSheet = grassSheet,
        frame = frame,
        frameWidth = frameWidth,
        frameHeight = frameHeight,
        platform = platform,
        visualY = groundVisualY + 30f,
        tileWidth = 210f,
        visualHeight = 100f,
        horizontalOffset = 10f,
        cameraOffsetX = cameraOffsetX
    )
}

private fun DrawScope.drawGrassFrontRow(
    grassSheet: ImageBitmap,
    platform: Platform,
    groundVisualY: Float,
    worldTime: Float,
    cameraOffsetX: Float
) {
    val columns = 4
    val frameWidth = grassSheet.width / columns
    val frameHeight = grassSheet.height
    val frame = ((worldTime * 5f + 1f) % columns).toInt()

    drawGrassRow(
        grassSheet = grassSheet,
        frame = frame,
        frameWidth = frameWidth,
        frameHeight = frameHeight,
        platform = platform,
        visualY = groundVisualY + 78f,
        tileWidth = 210f,
        visualHeight = 100f,
        horizontalOffset = 70f,
        cameraOffsetX = cameraOffsetX
    )
}

private fun DrawScope.drawGrassRow(
    grassSheet: ImageBitmap,
    frame: Int,
    frameWidth: Int,
    frameHeight: Int,
    platform: Platform,
    visualY: Float,
    tileWidth: Float,
    visualHeight: Float,
    horizontalOffset: Float,
    cameraOffsetX: Float
) {
    var drawX = platform.x - cameraOffsetX + horizontalOffset
    val rightLimit = platform.x - cameraOffsetX + platform.width - 10f

    while (drawX + tileWidth <= rightLimit) {
        drawImage(
            image = grassSheet,
            srcOffset = IntOffset(
                frame * frameWidth,
                0
            ),
            srcSize = IntSize(
                frameWidth,
                frameHeight
            ),
            dstOffset = IntOffset(
                drawX.toInt(),
                visualY.toInt()
            ),
            dstSize = IntSize(
                tileWidth.toInt(),
                visualHeight.toInt()
            )
        )

        drawX += tileWidth * 0.95f
    }
}

private fun DrawScope.drawGroundLife(
    platform: Platform,
    groundVisualY: Float,
    worldTime: Float,
    screenWidth: Float,
    antSheetBitmap: ImageBitmap,
    cameraOffsetX: Float
) {
    val fireflyCount = (platform.width / 120f).toInt().coerceIn(2, 8)

    repeat(fireflyCount) { index ->
        val baseProgress = (index + 1f) / (fireflyCount + 1f)
        val driftX = sin(worldTime * 0.9f + index * 1.8f).toFloat() * 18f
        val driftY = cos(worldTime * 1.2f + index * 1.3f).toFloat() * 10f

        val fireflyX = (platform.x - cameraOffsetX) + platform.width * baseProgress + driftX
        val fireflyY = groundVisualY - 24f - (index % 3) * 10f + driftY

        if (fireflyX in -24f..screenWidth + 24f) {
            val pulse = sin(worldTime * 3f + index * 2.1f).toFloat()
            val alpha = (0.25f + pulse * 0.20f).coerceIn(0.08f, 0.55f)
            val radius = 2.5f + (index % 2)

            drawCircle(
                color = Color(0xFFFFF5A8).copy(alpha = alpha * 0.35f),
                radius = radius * 3f,
                center = Offset(fireflyX, fireflyY)
            )

            drawCircle(
                color = Color(0xFFFFF176).copy(alpha = alpha),
                radius = radius,
                center = Offset(fireflyX, fireflyY)
            )
        }
    }

    repeat(1) { index ->
        val pulse = sin(worldTime * 1.4f + index * 1.9f).toFloat()
        val alpha = (0.18f + pulse * 0.10f).coerceIn(0.06f, 0.28f)
        val glowX = (platform.x - cameraOffsetX) + platform.width * ((index + 1f) / 5f)
        val glowY = groundVisualY + 22f + (index % 2) * 10f

        if (glowX in -40f..screenWidth + 40f) {
            drawCircle(
                color = Color(0xFFFFF3A3).copy(alpha = alpha),
                radius = 3f + (index % 2),
                center = Offset(glowX, glowY)
            )
        }
    }

    val antCycle = 14f + platform.tileType * 2f
    val antWindow = (worldTime + platform.tileType * 3.7f + (platform.x - cameraOffsetX) * 0.003f) % antCycle
    val antDuration = if (platform.tileType == 2) 4.2f else 6.4f

    val shouldShowAnt =
        antWindow < antDuration &&
                platform.width > screenWidth * 0.45f &&
                (platform.x - cameraOffsetX) < screenWidth * 1.25f &&
                (platform.x - cameraOffsetX) + platform.width > -screenWidth * 0.20f

    if (shouldShowAnt) {
        val progress = antWindow / antDuration
        val antSize = 1.8f
        val antPadding = 28f
        val antX = (platform.x - cameraOffsetX) + antPadding + progress * (platform.width - antPadding * 2f)
        val antY = groundVisualY + 300f + (platform.tileType % 2) * 20f

        drawAntSprite(
            antSheet = antSheetBitmap,
            x = antX,
            y = antY,
            worldTime = worldTime,
            phase = platform.tileType.toFloat()
        )
    }
}

private fun DrawScope.drawAntSprite(
    antSheet: ImageBitmap,
    x: Float,
    y: Float,
    worldTime: Float,
    phase: Float
) {
    val columns = 2
    val rows = 2
    val frameCount = columns * rows

    val frame = ((worldTime * 6f + phase) % frameCount).toInt()

    val frameWidth = antSheet.width / columns
    val frameHeight = antSheet.height / rows

    val column = frame % columns
    val row = frame / columns

    val bob = sin(worldTime * 10f + phase).toFloat() * 2f
    val visualWidth = 54f
    val visualHeight = 42f

    drawImage(
        image = antSheet,
        srcOffset = IntOffset(
            column * frameWidth,
            row * frameHeight
        ),
        srcSize = IntSize(
            frameWidth,
            frameHeight
        ),
        dstOffset = IntOffset(
            (x - visualWidth / 2f).toInt(),
            (y - visualHeight / 2f + bob).toInt()
        ),
        dstSize = IntSize(
            visualWidth.toInt(),
            visualHeight.toInt()
        )
    )
}

private fun DrawScope.drawFloatingPlatformMagic(
    visualX: Float,
    visualY: Float,
    visualWidth: Float,
    visualHeight: Float,
    worldTime: Float
) {
    repeat(9) { index ->
        val progress = (index + 1f) / 10f
        val particleX = visualX + visualWidth * progress
        val bob = sin(worldTime * 1.8f + index * 0.9f).toFloat() * 7f
        val particleY = visualY + visualHeight * 0.72f + (index % 3) * 11f + bob

        val pulse = sin(worldTime * 2.2f + index).toFloat()
        val alpha = (0.20f + pulse * 0.12f).coerceIn(0.08f, 0.34f)

        drawCircle(
            color = Color(0xFF54E6FF).copy(alpha = alpha),
            radius = 2.5f + (index % 3),
            center = Offset(particleX, particleY)
        )
    }
}

private fun loadHighScore(context: Context): Int {
    val preferences = context.getSharedPreferences(
        "platformer_game",
        Context.MODE_PRIVATE
    )

    return preferences.getInt("high_score", 0)
}

private fun DrawScope.drawPlayerWalkAnimation(
    frames: List<ImageBitmap>,
    player: Player,
    worldTime: Float
) {

    val frameSpeed = 6f

    val frameIndex =
        ((worldTime * frameSpeed) % frames.size).toInt()

    val currentFrame = frames[frameIndex]

    drawImage(
        image = currentFrame,

        dstOffset = IntOffset(
            player.x.toInt(),
            (player.y + PlayerVisualYOffset).toInt()
        ),

        dstSize = IntSize(
            player.width.toInt(),
            player.height.toInt()
        )
    )
}

private fun DrawScope.drawPlayerRunAnimation(
    frames: List<ImageBitmap>,
    player: Player,
    worldTime: Float,
    cameraOffsetX: Float
) {

    val frameSpeed = 7f

    val frameIndex =
        ((worldTime * frameSpeed) % frames.size).toInt()

    val currentFrame = frames[frameIndex]

    val verticalBounce =
        sin(worldTime * 18f) * 4f

    val cropLeft = 90
    val cropTop = 40
    val cropRight = 90
    val cropBottom = 20

    val croppedWidth =
        currentFrame.width - cropLeft - cropRight

    val croppedHeight =
        currentFrame.height - cropTop - cropBottom

    drawImage(
        image = currentFrame,

        srcOffset = IntOffset(
            cropLeft,
            cropTop
        ),

        srcSize = IntSize(
            croppedWidth,
            croppedHeight
        ),

        dstOffset = IntOffset(
            (player.x - cameraOffsetX - 22f).toInt(),
            (
                    player.y +
                            PlayerVisualYOffset -
                            90f +
                            verticalBounce
                    ).toInt()
        ),

        dstSize = IntSize(
            (player.width * 1.9f).toInt(),
            (player.height * 1.7f).toInt()
        )
    )
}

private fun DrawScope.drawPlayerJumpFrame(
    frame: ImageBitmap,
    player: Player,
    isJumpingUp: Boolean,
    cameraOffsetX: Float
) {

    val cropLeft = 90
    val cropTop = 40
    val cropRight = 90
    val cropBottom = 20

    val croppedWidth =
        frame.width - cropLeft - cropRight

    val croppedHeight =
        frame.height - cropTop - cropBottom

    val visualWidth =
        if (isJumpingUp)
            player.width * 1.55f
        else
            player.width * 1.75f

    val visualHeight =
        if (isJumpingUp)
            player.height * 2.05f
        else
            player.height * 1.70f

    drawImage(
        image = frame,

        srcOffset = IntOffset(
            cropLeft,
            cropTop
        ),

        srcSize = IntSize(
            croppedWidth,
            croppedHeight
        ),

        dstOffset = IntOffset(
            (player.x - cameraOffsetX - 22f).toInt(),
            (
                    player.y +
                            PlayerVisualYOffset -
                            90f
                    ).toInt()
        ),

        dstSize = IntSize(
            visualWidth.toInt(),
            visualHeight.toInt()
        )
    )
}


private fun DrawScope.drawPlayerDashFrame(
    frame: ImageBitmap,
    player: Player,
    cameraOffsetX: Float
) {

    val cropLeft = 30
    val cropTop = 15
    val cropRight = 30
    val cropBottom = 20

    val croppedWidth =
        frame.width - cropLeft - cropRight

    val croppedHeight =
        frame.height - cropTop - cropBottom

    drawImage(
        image = frame,

        srcOffset = IntOffset(
            cropLeft,
            cropTop
        ),

        srcSize = IntSize(
            croppedWidth,
            croppedHeight
        ),

        dstOffset = IntOffset(
            (player.x - cameraOffsetX - 28f).toInt(),
            (
                    player.y +
                            PlayerVisualYOffset -
                            90f
                    ).toInt()
        ),

        dstSize = IntSize(
            (player.width * 2f).toInt(),
            (player.height * 2.6f).toInt()
        )
    )
}

private fun saveHighScore(
    context: Context,
    highScore: Int
) {
    val preferences = context.getSharedPreferences(
        "platformer_game",
        Context.MODE_PRIVATE
    )

    preferences.edit()
        .putInt("high_score", highScore)
        .apply()
}
