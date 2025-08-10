package com.example.viewsMusic

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.Runnable
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private var mediaPlayer: MediaPlayer? = null

    private lateinit var seekBar: SeekBar
    private lateinit var currentTime: TextView
    private lateinit var totalTime: TextView
    private lateinit var playButton: ImageView
    private lateinit var pauseButton: ImageView
    private lateinit var stopButton: ImageView

    private val handler: Handler = Handler(Looper.getMainLooper())
    private val updateSeekBar: Runnable = object : Runnable {
        override fun run() {
            if(mediaPlayer != null && mediaPlayer!!.isPlaying) {
                seekBar.progress = mediaPlayer!!.currentPosition
                currentTime.text = formatTime(mediaPlayer!!.currentPosition)

                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        seekBar = findViewById(R.id.seekBar)
        currentTime = findViewById(R.id.textCurrentTime)
        totalTime = findViewById(R.id.textTotalTime)
        playButton = findViewById(R.id.buttonPlay)
        pauseButton = findViewById(R.id.buttonPause)
        stopButton = findViewById(R.id.buttonStop)

        mediaPlayer = MediaPlayer.create(this, R.raw.queen_bohemian_rhapsody)
        mediaPlayer?.setOnPreparedListener({
            seekBar.max = it.duration
            totalTime.text = formatTime(it.duration)
        })

        playButton.setOnClickListener {
            mediaPlayer?.start()
            handler.post(updateSeekBar)
        }

        pauseButton.setOnClickListener {
            mediaPlayer?.pause()
        }

        stopButton.setOnClickListener {
            mediaPlayer?.stop()
            mediaPlayer = MediaPlayer.create(this, R.raw.queen_bohemian_rhapsody)
            seekBar.progress = 0
            currentTime.text = "0:00"
            totalTime.text = formatTime(mediaPlayer?.duration ?: 0)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                if(fromUser) {
                    mediaPlayer?.seekTo(progress)
                    currentTime.text = formatTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}

        })
    }

    fun formatTime(millis: Int): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis.toLong())
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis.toLong()) % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateSeekBar)
        mediaPlayer?.release()
    }
}