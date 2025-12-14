package com.example.coldwar

import Direction
import GameState
import Projectile
import TankClass
import Wall
import WallType
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.TableLayout
import androidx.compose.foundation.interaction.Interaction
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.*
import kotlin.math.abs
import kotlin.random.Random


val TILE_SIZE = 40
var MAP_WIDTH  = 0
var MAP_HEIGHT = 0
var GameOption : Int = 0
val handler: Handler = Handler(Looper.getMainLooper())
var runnable: Runnable = Runnable {}
var Delay : Long = 500
var Counter = 0
//-0 Testing
//-1 Single Player
//-2 Two Players


class MainActivity : ComponentActivity() {
    private lateinit var EndScreen: RelativeLayout
    private lateinit var EndScreenText: TextView
    private lateinit var ReturnButton: ImageButton
    private lateinit var MapArea : RelativeLayout
    private lateinit var UpButton: ImageButton
    private lateinit var DownButton: ImageButton
    private lateinit var LeftButton: ImageButton
    private lateinit var RightButton: ImageButton
    private lateinit var FireButton: ImageButton
    private lateinit var FirstUpButton: ImageButton
    private lateinit var FirstDownButton: ImageButton
    private lateinit var FirstLeftButton: ImageButton
    private lateinit var FirstRightButton: ImageButton
    private lateinit var FirstFireButton: ImageButton
    private lateinit var SecondUpButton: ImageButton
    private lateinit var SecondDownButton: ImageButton
    private lateinit var SecondLeftButton: ImageButton
    private lateinit var SecondRightButton: ImageButton
    private lateinit var SecondFireButton: ImageButton
    private lateinit var PlayerLives: TextView
    private lateinit var Player1Lives: TextView
    private lateinit var Player2Lives: TextView
    lateinit var soundPool: SoundPool
    var interactionId: Int = 0
    var hurtId: Int = 0
    var explodeId: Int = 0

    val tankImages = mutableMapOf<TankClass, ImageView>()
    val wallImages = mutableMapOf<Wall, ImageView>()
    val projectileImages = mutableMapOf<Projectile, ImageView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        hideSystemUI()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            soundPool = SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build()
        } else {
            soundPool = SoundPool(5, AudioManager.STREAM_MUSIC, 0)
        }

        interactionId = soundPool.load(this, R.raw.interaction, 1)
        hurtId = soundPool.load(this, R.raw.hurt, 1)
        explodeId = soundPool.load(this, R.raw.explode, 1)

        when (GameOption){
            0 -> { //Testing
                setContentView(R.layout.testlayout)
                var MainLayout = findViewById<RelativeLayout>(R.id.MainLayout)

                UpButton = findViewById(R.id.UpButton)
                DownButton = findViewById(R.id.DownButton)
                LeftButton = findViewById(R.id.LeftButton)
                RightButton = findViewById(R.id.RightButton)
                FireButton = findViewById(R.id.FireButton)
                PlayerLives = findViewById(R.id.PlayerLives)

                EndScreen= findViewById(R.id.EndScreen)
                EndScreenText= findViewById(R.id.WinnerText)
                ReturnButton= findViewById(R.id.ReturnButton)



                var LocationText: TextView = findViewById(R.id.LocationText)
                MapArea = findViewById(R.id.MapGrid)

                MapArea.post {
                    MAP_WIDTH = MapArea.width
                    MAP_HEIGHT = MapArea.height
                }

                var Wall = Wall()
                Wall.Position = Pair(160, 160)
                Wall.Type = WallType.Brick

                var WallImage = ImageView(this).apply {
                    layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
                    translationX = Wall.Position.first.toFloat()
                    translationY = Wall.Position.second.toFloat()
                }
                SetWallImage(WallImage, Wall)
                MapArea.addView(WallImage)
                wallImages[Wall] = WallImage

                var TestTank = TankClass()
                TestTank.Type = TankType.WestTank
                TestTank.Position = Pair(80, 80)

                var TestGameState = GameState()

                var TestTankImage = ImageView(this).apply {
                    layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
                    translationX = TestTank.Position.first.toFloat()
                    translationY = TestTank.Position.second.toFloat()
                }
                SetTankImage(TestTankImage, TestTank)
                MapArea.addView(TestTankImage)
                tankImages[TestTank] = TestTankImage

                ReturnButton.setOnClickListener {
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                    endGame(TestGameState)
                }

                LocationText.text = "Location: ${TestTank.Position.first}, ${TestTank.Position.second}"

                UpButton.setOnClickListener {
                    UpButton.isEnabled = false
                    UpButton.postDelayed({ UpButton.isEnabled = true }, Delay)
                    TankMove(TestTank, TestTankImage, Direction.Up, TestGameState)
                    LocationText.text = "Location: ${TestTank.Position.first}, ${TestTank.Position.second}"
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                DownButton.setOnClickListener {
                    DownButton.isEnabled = false
                    DownButton.postDelayed({ DownButton.isEnabled = true }, Delay)
                    TankMove(TestTank, TestTankImage, Direction.Down, TestGameState)
                    LocationText.text = "Location: ${TestTank.Position.first}, ${TestTank.Position.second}"
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                LeftButton.setOnClickListener {
                    LeftButton.isEnabled = false
                    LeftButton.postDelayed({ LeftButton.isEnabled = true }, Delay)
                    TankMove(TestTank, TestTankImage, Direction.Left, TestGameState)
                    LocationText.text = "Location: ${TestTank.Position.first}, ${TestTank.Position.second}"
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                RightButton.setOnClickListener {
                    RightButton.isEnabled = false
                    RightButton.postDelayed({ RightButton.isEnabled = true }, Delay)
                    TankMove(TestTank, TestTankImage, Direction.Right, TestGameState)
                    LocationText.text = "Location: ${TestTank.Position.first}, ${TestTank.Position.second}"
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                FireButton.setOnClickListener {
                    FireButton.isEnabled = false
                    FireButton.postDelayed({ FireButton.isEnabled = true }, Delay)
                    FireProjectile(TestTank, TestTankImage, TestGameState, this, MapArea)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                MainLayout.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        MainLayout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                        TestGameState.tanks.add(TestTank)
                        TestGameState.walls.add(Wall)
                        PlayerLives.text = "Live(s): ${TestTank.Lives}"
                        SpawnEnemy(1, TestGameState, MapArea)
                        SpawnWalls(20, TestGameState, MapArea)
                        RunGame(TestTank, TestGameState, MapArea)
                        StartEnemyAI(TestGameState, MapArea, this@MainActivity)
                    }
                })
            }

            1 ->{
                setContentView(R.layout.onelayout)//for 1 player layout
                var MainLayout = findViewById<RelativeLayout>(R.id.MainLayout)
                
                var OnePlayerGameState = GameState()

                UpButton = findViewById(R.id.UpButton)
                DownButton = findViewById(R.id.DownButton)
                LeftButton = findViewById(R.id.LeftButton)
                RightButton = findViewById(R.id.RightButton)
                FireButton = findViewById(R.id.FireButton)
                PlayerLives = findViewById(R.id.PlayerLives)

                EndScreen= findViewById(R.id.EndScreen)
                EndScreenText= findViewById(R.id.WinnerText)
                ReturnButton= findViewById(R.id.ReturnButton)


                MapArea = findViewById(R.id.MapGrid)

                MapArea.post {
                    MAP_WIDTH = MapArea.width
                    MAP_HEIGHT = MapArea.height
                }

                var PlayerTank = TankClass()
                PlayerTank.Type = TankType.WestTank
                PlayerTank.Position = Pair(520, 800)
                PlayerTank.TankDirection = Direction.Up


                var PlayerTankImage = ImageView(this).apply {
                    layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
                    translationX = PlayerTank.Position.first.toFloat()
                    translationY = PlayerTank.Position.second.toFloat()
                }
                SetTankImage(PlayerTankImage, PlayerTank)

                tankImages[PlayerTank] = PlayerTankImage

                MapArea.addView(PlayerTankImage) //Change this later

                ReturnButton.setOnClickListener {
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                    endGame(OnePlayerGameState)
                }

                UpButton.setOnClickListener {
                    UpButton.isEnabled = false
                    UpButton.postDelayed({ UpButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank, PlayerTankImage, Direction.Up, OnePlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                DownButton.setOnClickListener {
                    DownButton.isEnabled = false
                    DownButton.postDelayed({ DownButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank, PlayerTankImage, Direction.Down, OnePlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                LeftButton.setOnClickListener {
                    LeftButton.isEnabled = false
                    LeftButton.postDelayed({ LeftButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank, PlayerTankImage, Direction.Left, OnePlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                RightButton.setOnClickListener {
                    RightButton.isEnabled = false
                    RightButton.postDelayed({ RightButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank, PlayerTankImage, Direction.Right, OnePlayerGameState)
                }

                FireButton.setOnClickListener {
                    FireButton.isEnabled = false
                    FireButton.postDelayed({ FireButton.isEnabled = true }, Delay)
                    FireProjectile(PlayerTank, PlayerTankImage, OnePlayerGameState, this, MapArea)
                }

                MainLayout.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        MainLayout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                        OnePlayerGameState.tanks.add(PlayerTank)
                        PlayerLives.text = "Live(s): ${PlayerTank.Lives}"
                        SpawnEnemy(5, OnePlayerGameState, MapArea)
                        SpawnWalls(20, OnePlayerGameState, MapArea)
                        RunGame(PlayerTank, OnePlayerGameState, MapArea)
                        StartEnemyAI(OnePlayerGameState, MapArea, this@MainActivity)
                    }
                })
            }

            2 -> {
                setContentView(R.layout.twolayout)
                var MainLayout = findViewById<RelativeLayout>(R.id.MainLayout)

                var TwoPlayerGameState = GameState()
                //First Player Controls
                FirstUpButton = findViewById(R.id.FirstUpButton)
                FirstDownButton = findViewById(R.id.FirstDownButton)
                FirstLeftButton = findViewById(R.id.FirstLeftButton)
                FirstRightButton = findViewById(R.id.FirstRightButton)
                FirstFireButton = findViewById(R.id.FirstFireButton)
                Player1Lives = findViewById(R.id.Player1Lives)

                //Second Player Controls
                SecondUpButton = findViewById(R.id.SecondUpButton)
                SecondDownButton = findViewById(R.id.SecondDownButton)
                SecondLeftButton = findViewById(R.id.SecondLeftButton)
                SecondRightButton = findViewById(R.id.SecondRightButton)
                SecondFireButton = findViewById(R.id.SecondFireButton)
                Player2Lives = findViewById(R.id.Player2Lives)

                EndScreen= findViewById(R.id.EndScreen)
                EndScreenText= findViewById(R.id.WinnerText)
                ReturnButton= findViewById(R.id.ReturnButton)

                MapArea = findViewById(R.id.MapGrid)

                MapArea.post {
                    MAP_WIDTH = MapArea.width
                    MAP_HEIGHT = MapArea.height
                }

                var PlayerTank1 = TankClass()
                PlayerTank1.Type = TankType.WestTank
                PlayerTank1.Position = Pair(40, 440)
                PlayerTank1.TankDirection = Direction.Right

                var PlayerTank2 = TankClass()
                PlayerTank2.Type = TankType.EastTank
                PlayerTank2.Position = Pair(1000, 440)
                PlayerTank2.TankDirection = Direction.Left


                var PlayerTank1Image = ImageView(this).apply {
                    layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
                    translationX = PlayerTank1.Position.first.toFloat()
                    translationY = PlayerTank1.Position.second.toFloat()
                    rotation = 90f
                }
                SetTankImage(PlayerTank1Image, PlayerTank1)
                MapArea.addView(PlayerTank1Image)

                var PlayerTank2Image = ImageView(this).apply {
                    layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
                    translationX = PlayerTank2.Position.first.toFloat()
                    translationY = PlayerTank2.Position.second.toFloat()
                    rotation = 270f
                }
                SetTankImage(PlayerTank2Image, PlayerTank2)

                tankImages[PlayerTank1] = PlayerTank1Image
                tankImages[PlayerTank2] = PlayerTank2Image

                MapArea.addView(PlayerTank2Image)

                ReturnButton.setOnClickListener {
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                    endGame(TwoPlayerGameState)
                }

                //==========//First Player Control\\==========\\
                FirstUpButton.setOnClickListener {
                    FirstUpButton.isEnabled = false
                    FirstUpButton.postDelayed({ FirstUpButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank1, PlayerTank1Image, Direction.Up, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                FirstDownButton.setOnClickListener {
                    FirstDownButton.isEnabled = false
                    FirstDownButton.postDelayed({ FirstDownButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank1, PlayerTank1Image, Direction.Down, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                FirstLeftButton.setOnClickListener {
                    FirstLeftButton.isEnabled = false
                    FirstLeftButton.postDelayed({ FirstLeftButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank1, PlayerTank1Image, Direction.Left, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                FirstRightButton.setOnClickListener {
                    FirstRightButton.isEnabled = false
                    FirstRightButton.postDelayed({ FirstRightButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank1, PlayerTank1Image, Direction.Right, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                FirstFireButton.setOnClickListener {
                    FirstFireButton.isEnabled = false
                    FirstFireButton.postDelayed({ FirstFireButton.isEnabled = true }, Delay)
                    FireProjectile(PlayerTank1, PlayerTank1Image, TwoPlayerGameState, this, MapArea)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }
                //==========//First Player Control\\==========\\

                //==========//Second Player Control\\==========\\
                SecondUpButton.setOnClickListener {
                    SecondUpButton.isEnabled = false
                    SecondUpButton.postDelayed({ SecondUpButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank2, PlayerTank2Image, Direction.Up, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                SecondDownButton.setOnClickListener {
                    SecondDownButton.isEnabled = false
                    SecondDownButton.postDelayed({ SecondDownButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank2, PlayerTank2Image, Direction.Down, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                SecondLeftButton.setOnClickListener {
                    SecondLeftButton.isEnabled = false
                    SecondLeftButton.postDelayed({ SecondLeftButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank2, PlayerTank2Image, Direction.Left, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                SecondRightButton.setOnClickListener {
                    SecondRightButton.isEnabled = false
                    SecondRightButton.postDelayed({ SecondRightButton.isEnabled = true }, Delay)
                    TankMove(PlayerTank2, PlayerTank2Image, Direction.Right, TwoPlayerGameState)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }

                SecondFireButton.setOnClickListener {
                    SecondFireButton.isEnabled = false
                    SecondFireButton.postDelayed({ SecondFireButton.isEnabled = true }, Delay)
                    FireProjectile(PlayerTank2, PlayerTank2Image, TwoPlayerGameState, this, MapArea)
                    soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
                }
                //==========//Second Player Control\\==========\\
                MainLayout.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        MainLayout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                        TwoPlayerGameState.tanks.add(PlayerTank1)
                        TwoPlayerGameState.tanks.add(PlayerTank2)
                        Player1Lives.append(PlayerTank1.Lives.toString())
                        Player2Lives.append(PlayerTank2.Lives.toString())
                        SpawnWalls(20, TwoPlayerGameState, MapArea)
                        RunGame(PlayerTank1, PlayerTank2, TwoPlayerGameState, MapArea)
                    }
                })

            }
        }


    }

    //====================//System UI Stuff\\====================\\
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())

        // Alternative behavior to make UI hide automatically
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
    //====================//System UI Stuff\\====================\\


    fun TankMove(Tank : TankClass, TankImage : ImageView, TankDirection : Direction, GameState: GameState) {
        var newX = Tank.Position.first
        var newY = Tank.Position.second

        when (TankDirection) {
            Direction.Up -> newY -= TILE_SIZE
            Direction.Down -> newY += TILE_SIZE
            Direction.Left -> newX -= TILE_SIZE
            Direction.Right -> newX += TILE_SIZE
        }


        val newPosition = Pair(newX, newY)

        if (ValidMove(newPosition, Tank, GameState)) {
            Tank.Position = newPosition

            when (TankDirection) {
                Direction.Up -> {
                    TankImage.rotation = 0f
                    TankImage.translationY -= TILE_SIZE
                    Tank.TankDirection = Direction.Up

                }
                Direction.Down -> {
                    TankImage.rotation = 180f
                    TankImage.translationY += TILE_SIZE
                    Tank.TankDirection = Direction.Down
                }
                Direction.Left -> {
                    TankImage.rotation = 270f
                    TankImage.translationX -= TILE_SIZE
                    Tank.TankDirection = Direction.Left
                }
                Direction.Right -> {
                    TankImage.rotation = 90f
                    TankImage.translationX += TILE_SIZE
                    Tank.TankDirection = Direction.Right
                }
            }
        }
    }


    fun ValidMove(position: Pair<Int, Int>, Tank: TankClass, GameState: GameState): Boolean {
        if (position.first < 0 || position.first >= MAP_WIDTH ||
            position.second < 0 || position.second >= MAP_HEIGHT) {
            return false
        }

        val hitTank = GameState.tanks.find { it.Position == position && it != Tank }
        if (hitTank != null) {
            return false
        }

        val hitWall = GameState.walls.find { it.Position == position }
        if (hitWall != null) {
            return false
        }


        return true
    }

    fun FireProjectile(Tank : TankClass, TankImage : ImageView, GameState: GameState, context : Context, Map: RelativeLayout){
        var Bullet = Projectile()
        Bullet.Position = Pair(Tank.Position.first, Tank.Position.second)
        Bullet.Owner = Tank
        Bullet.Trajectory = Tank.TankDirection

        var BulletImage = ImageView(context).apply {
            layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
            translationX = Bullet.Position.first.toFloat()
            translationY = Bullet.Position.second.toFloat()
            setImageResource(R.drawable.projectile)
        }
        Map.addView(BulletImage)
        GameState.projectiles.add(Bullet)
        projectileImages[Bullet] = BulletImage



        runnable = object : Runnable {
            override fun run() {
                if (MoveProjectile(Bullet, BulletImage, Tank, GameState, Map)) {
                    handler.postDelayed(this, Bullet.Speed)
                } else {
                    handler.removeCallbacks(this)
                    Map.removeView(BulletImage)
                    GameState.projectiles.remove(Bullet)
                    projectileImages.remove(Bullet)
                }
            }
        }
        handler.post(runnable)
    }

    fun MoveProjectile(Projectile : Projectile, ProjectileImage : ImageView, Tank: TankClass, GameState: GameState, Map: RelativeLayout): Boolean {
        var newX = Projectile.Position.first
        var newY = Projectile.Position.second


        when (Projectile.Trajectory) {
            Direction.Up -> newY -= TILE_SIZE
            Direction.Down -> newY += TILE_SIZE
            Direction.Left -> newX -= TILE_SIZE
            Direction.Right -> newX += TILE_SIZE
        }

        var newPosition = Pair(newX, newY)

        if (ProjectileValid(newPosition, Tank, GameState, Map)){
            when (Projectile.Trajectory) {
                Direction.Up -> {
                    Projectile.Position =
                        Pair(Projectile.Position.first, Projectile.Position.second - TILE_SIZE)
                    ProjectileImage.translationY -= TILE_SIZE
                }

                Direction.Down -> {
                    Projectile.Position =
                        Pair(Projectile.Position.first, Projectile.Position.second + TILE_SIZE)
                    ProjectileImage.translationY += TILE_SIZE
                }

                Direction.Left -> {
                    Projectile.Position =
                        Pair(Projectile.Position.first - TILE_SIZE, Projectile.Position.second)
                    ProjectileImage.translationX -= TILE_SIZE
                }

                Direction.Right -> {
                    Projectile.Position =
                        Pair(Projectile.Position.first + TILE_SIZE, Projectile.Position.second)
                    ProjectileImage.translationX += TILE_SIZE
                }
            }
            return true
        }

        return false
    }

    fun ProjectileValid(position: Pair<Int, Int>, Tank: TankClass, GameState: GameState, Map: RelativeLayout): Boolean {
        if (position.first < 0 || position.first > MAP_WIDTH-40||
            position.second < 0 || position.second > MAP_HEIGHT-40) {
            return false
        }

        if (Tank.Lives <= 0){
            return false
        }

        val hitTank = GameState.tanks.find { it.Position == position && it != Tank }
        if (hitTank != null) {
            soundPool.play(hurtId, 4f, 4f, 0, 0, 1f)
            hitTank.Lives -= 1
            if (hitTank.Lives <= 0) {
                soundPool.play(explodeId, 4f, 4f, 0, 0, 1f)
                GameState.tanks.remove(hitTank)
                tankImages[hitTank]?.let { Map.removeView(it) }
                tankImages.remove(hitTank)
            }
            return false
        }

        val hitWall = GameState.walls.find { it.Position == position }
        if (hitWall != null) {
            if (GameState.walls.any { it.Position == position && it.Type == WallType.Brick }){
                soundPool.play(hurtId, 2f, 2f, 0, 0, 1f)
                GameState.walls.remove(hitWall)
                Map.removeView(wallImages[hitWall]!!)
                wallImages.remove(hitWall)
            }
            return false
        }

        val hitProjectile = GameState.projectiles.find { it.Position == position }
        if (hitProjectile != null) {
            soundPool.play(hurtId, 2f, 2f, 0, 0, 1f)
            GameState.projectiles.remove(hitProjectile)
            Map.removeView(projectileImages[hitProjectile]!!)
            projectileImages.remove(hitProjectile)
            return false
        }

        return true
    }

    fun SpawnEnemy(Count: Int, GameState: GameState, Map: RelativeLayout) {
        for (i in 0 until Count) {
            var EnemyPosition: Pair<Int, Int>

            do {
                EnemyPosition = Pair(
                    Random.nextInt(Map.width/TILE_SIZE) * TILE_SIZE,
                    Random.nextInt(Map.height/TILE_SIZE) * TILE_SIZE
                )
            } while (GameState.tanks.any { it.Position == EnemyPosition && GameState.walls.any { it.Position == EnemyPosition } })



            val Enemy = TankClass().apply {
                Type = TankType.EnemyTank
                Lives = 1
                Position = EnemyPosition
                TankDirection = Direction.values().random()
            }

            val EnemyImage = ImageView(Map.context).apply {
                layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
                translationX = Enemy.Position.first.toFloat()
                translationY = Enemy.Position.second.toFloat()
                rotation = getRotation(Enemy.TankDirection)
            }

            Map.post {
                SetTankImage(EnemyImage, Enemy)
                Map.addView(EnemyImage)
            }

            GameState.tanks.add(Enemy)
            tankImages[Enemy] = EnemyImage
        }
    }
    
    fun SpawnWalls(Count: Int, GameState: GameState, Map: RelativeLayout){
        for (i in 0 until Count) {
            var WallPosition : Pair<Int, Int>
            
            do{
                WallPosition = Pair(
                    Random.nextInt(Map.width/TILE_SIZE) * TILE_SIZE,
                    Random.nextInt(Map.height/TILE_SIZE) * TILE_SIZE
                )
            }while (GameState.walls.any { it.Position == WallPosition && GameState.tanks.any { it.Position == WallPosition }})
            
            val Wall = Wall().apply {
                Position = WallPosition
                Type = WallType.values().random()
            }
            
            val WallImage = ImageView(Map.context).apply {
                layoutParams = RelativeLayout.LayoutParams(TILE_SIZE, TILE_SIZE)
                translationX = Wall.Position.first.toFloat()
                translationY = Wall.Position.second.toFloat()
            }
            
            Map.post {
                SetWallImage(WallImage, Wall)
                Map.addView(WallImage)
            }
            
            GameState.walls.add(Wall)
            wallImages[Wall] = WallImage
            
            }

        }
    

    fun getRotation(direction: Direction): Float {
        return when (direction) {
            Direction.Up -> 0f
            Direction.Right -> 90f
            Direction.Down -> 180f
            Direction.Left -> 270f
        }
    }


    private fun RunGame(Tank: TankClass, gameState: GameState, Map: RelativeLayout){
        CoroutineScope(Dispatchers.Main).launch {
            //SpawnEnemy(20, gameState, Map)
            while(isActive){
                PlayerLives.text = "Live(s): ${Tank.Lives}"
                if (Tank.Lives <= 0) {
                    EndScreen.visibility = View.VISIBLE
                    EndScreenText.text = "The Enemy Wins"
                    ReturnButton.visibility = View.VISIBLE
                    UpButton.isEnabled = false
                    DownButton.isEnabled = false
                    LeftButton.isEnabled = false
                    RightButton.isEnabled = false
                    FireButton.isEnabled = false

                    ClearState(gameState)
                    break
                }

                val deadEnemies = gameState.tanks.filter { it.Type == TankType.EnemyTank && it.Lives <= 0 }
                for (enemy in deadEnemies) {
                    gameState.tanks.remove(enemy) // Remove from list
                    tankImages[enemy]?.let { MapArea.removeView(it) } // Remove the image
                    tankImages.remove(enemy) // Remove from tracking map
                }

                if (gameState.tanks.none { it.Type == TankType.EnemyTank }) {
                    EndScreen.visibility = View.VISIBLE
                    EndScreenText.text = "You Win!"
                    ReturnButton.visibility = View.VISIBLE
                    UpButton.isEnabled = false
                    DownButton.isEnabled = false
                    LeftButton.isEnabled = false
                    RightButton.isEnabled = false
                    FireButton.isEnabled = false

                    ClearState(gameState)
                    break
                }


//                if (Counter <= 4){ for spawining in game slowly, better to just seperate this
//                    SpawnEnemy(1, gameState, Map)
//                    Counter++
//                }
                delay(200)
            }
        }
    }

    private fun RunGame(Tank1: TankClass, Tank2: TankClass, gameState: GameState, Map: RelativeLayout) { //Checking for multiplayer
        CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                Player1Lives.text = "Live(s): ${Tank1.Lives}"
                Player2Lives.text = "Live(s): ${Tank2.Lives}"

                if (Tank1.Lives <= 0 || Tank2.Lives <= 0) {
                    EndScreen.visibility = View.VISIBLE
                    EndScreenText.text = if (Tank1.Lives <= 0) "East Tank Wins" else "West Tank Wins"
                    ReturnButton.visibility = View.VISIBLE

                    if (Tank1.Lives <= 0) {
                        gameState.tanks.remove(Tank1)
                        tankImages[Tank1]?.let { MapArea.removeView(it) }
                        tankImages.remove(Tank1)
                    }
                    if (Tank2.Lives <= 0) {
                        gameState.tanks.remove(Tank2)
                        tankImages[Tank2]?.let { MapArea.removeView(it) }
                        tankImages.remove(Tank2)
                    }

                    FirstUpButton.isEnabled = false
                    FirstDownButton.isEnabled = false
                    FirstLeftButton.isEnabled = false
                    FirstRightButton.isEnabled = false
                    FirstFireButton.isEnabled = false
                    SecondUpButton.isEnabled = false
                    SecondDownButton.isEnabled = false
                    SecondLeftButton.isEnabled = false
                    SecondRightButton.isEnabled = false
                    SecondFireButton.isEnabled = false

                    ClearState(gameState)
                    break
                }
                delay(200)
            }
        }
    }

    fun StartEnemyAI(GameState: GameState, Map: RelativeLayout, context: Context) {
        CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                delay(1000)

                for (enemy in GameState.tanks.filter { it.Type == TankType.EnemyTank }) {
                    MoveAI(enemy, GameState, Map, context)
                }
            }
        }
    }

    fun MoveAI(enemy: TankClass, GameState: GameState, Map: RelativeLayout, context: Context) {
        val playerTank = GameState.tanks.find { it.Type == TankType.WestTank } ?: return
        val enemyImage = tankImages[enemy] ?: return

        val distanceToPlayer = GetDistance(enemy.Position, playerTank.Position)

        if (distanceToPlayer <= 5 * TILE_SIZE) {

            FireProjectile(enemy, enemyImage, GameState, context, Map)
            soundPool.play(interactionId, 2f, 2f, 0, 0, 1f)
        } else {

            val direction = GetDirectionToPlayer(enemy, playerTank.Position, GameState)
            if (direction != null) {
                TankMove(enemy, enemyImage, direction, GameState)
                soundPool.play(interactionId, 2f, 2f, 0, 0, 1f)
            }
        }
    }

    fun GetDirectionToPlayer(enemy: TankClass, playerPos: Pair<Int, Int>, GameState: GameState): Direction? {
        val directions = listOf(Direction.Up, Direction.Down, Direction.Left, Direction.Right)


        val sortedDirections = directions.sortedBy {
            val newPos = it.getNewPosition(enemy.Position)
            GetDistance(newPos, playerPos)
        }


        return sortedDirections.firstOrNull { ValidMove(it.getNewPosition(enemy.Position), enemy, GameState) }
    }


    fun Direction.getNewPosition(pos: Pair<Int, Int>): Pair<Int, Int> {
        return when (this) {
            Direction.Up -> Pair(pos.first, pos.second - TILE_SIZE)
            Direction.Down -> Pair(pos.first, pos.second + TILE_SIZE)
            Direction.Left -> Pair(pos.first - TILE_SIZE, pos.second)
            Direction.Right -> Pair(pos.first + TILE_SIZE, pos.second)
        }
    }

    fun GetDistance(a: Pair<Int, Int>, b: Pair<Int, Int>): Int {
        return abs(a.first - b.first) + abs(a.second - b.second)
    }


    private fun endGame(GameState: GameState) {
        ClearState(GameState)
        finish()
        val intent = Intent(this, Front::class.java)
        startActivity(intent)
    }

    fun SetWallImage(WallImage: ImageView, Wall: Wall) {
        when (Wall.Type) {
            WallType.Brick -> {
                WallImage.setImageResource(R.drawable.tilebrick)
            }
            WallType.Steel -> {
                WallImage.setImageResource(R.drawable.tilesteel)
            }
        }
    }

    fun SetTankImage(TankImage: ImageView, Tank: TankClass) {
        when (Tank.Type) {
            TankType.WestTank -> {
                TankImage.setImageResource(R.drawable.west_tank)
            }

            TankType.EastTank -> {
                TankImage.setImageResource(R.drawable.east_tank)
            }

            TankType.EnemyTank -> {
                TankImage.setImageResource(R.drawable.enemy_tank)
            }
        }
    }

    fun ClearState(GameState : GameState){
        GameState.tanks.clear()
        GameState.projectiles.clear()
        GameState.walls.clear()
    }

    override fun onPause() {
        super.onPause()
        soundPool.release()
    }

    override fun onResume() {
        super.onResume()
        soundPool = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build()
        } else {
            SoundPool(5, AudioManager.STREAM_MUSIC, 0)
        }

        interactionId = soundPool.load(this, R.raw.interaction, 1)
        hurtId = soundPool.load(this, R.raw.hurt, 1)
        explodeId = soundPool.load(this, R.raw.explode, 1)
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }
}







