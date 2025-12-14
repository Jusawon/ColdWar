package com.example.coldwar

import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class Front : ComponentActivity() {
    lateinit var mediaPlayer: MediaPlayer
    var isMediaPlayerInitialized = false
    lateinit var soundPool: SoundPool
    var interactionId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemUI()
        setContentView(R.layout.startscreen)

        var StartButton: ImageButton = findViewById(R.id.StartButton)
        var ExitButton: ImageButton = findViewById(R.id.ExitButton)
        var SinglePlayer: ImageButton = findViewById(R.id.SinglePlayer)
        var MultiPlayer: ImageButton = findViewById(R.id.MultiPlayer)
        var CancelButton: ImageButton = findViewById(R.id.CancelButton)
        var OptionsBase: LinearLayout = findViewById(R.id.OptionsBase)
        if (!isMediaPlayerInitialized) {
            mediaPlayer = MediaPlayer.create(this, R.raw.title)
            mediaPlayer.isLooping = true
            mediaPlayer.start()
            isMediaPlayerInitialized = true
        }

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

        StartButton.setOnClickListener {
            StartButton.visibility = ImageButton.INVISIBLE
            OptionsBase.visibility = LinearLayout.VISIBLE
            CancelButton.visibility = ImageButton.VISIBLE
            ExitButton.visibility = ImageButton.INVISIBLE
            soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
        }

        CancelButton.setOnClickListener {
            StartButton.visibility = ImageButton.VISIBLE
            OptionsBase.visibility = LinearLayout.INVISIBLE
            CancelButton.visibility = ImageButton.INVISIBLE
            ExitButton.visibility = ImageButton.VISIBLE
            soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
        }

        SinglePlayer.setOnClickListener {
            GameOption = 1
            mediaPlayer.stop()
            mediaPlayer.release()
            isMediaPlayerInitialized = false
            finish()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
        }

        MultiPlayer.setOnClickListener {
            GameOption = 2
            mediaPlayer.stop()
            mediaPlayer.release()
            isMediaPlayerInitialized = false
            finish()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
        }

        ExitButton.setOnClickListener {
            soundPool.play(interactionId, 4f, 4f, 0, 0, 1f)
            mediaPlayer.stop()
            mediaPlayer.release()
            isMediaPlayerInitialized = false
            finish()
        }

    }

    //====================//System UI Stuff\\====================\\
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())

        // Alternative behavior to make UI hide automatically
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::mediaPlayer.isInitialized && isMediaPlayerInitialized) {
            try {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                }
            } catch (e: IllegalStateException) {
                // Safe catch in case mediaPlayer is already released
                e.printStackTrace()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::mediaPlayer.isInitialized && !mediaPlayer.isPlaying) {
            mediaPlayer.start()
        }
    }

    //====================//System UI Stuff\\====================\\

}