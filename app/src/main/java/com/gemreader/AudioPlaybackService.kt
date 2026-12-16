package com.gemreader

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.io.File

class AudioPlaybackService : Service() {
    private var player: MediaPlayer? = null
    private var files: List<String> = emptyList()
    private var index = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { stopPlayback(); return START_NOT_STICKY }
            ACTION_PLAY -> {
                files = intent.getStringArrayListExtra(EXTRA_FILES).orEmpty()
                index = 0
                createChannel()
                startForeground(NOTIFICATION_ID, notification())
                playNext()
            }
        }
        return START_NOT_STICKY
    }

    private fun playNext() {
        player?.release()
        player = null
        if (index >= files.size) { stopPlayback(); return }
        val current = File(files[index++])
        player = MediaPlayer().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            setDataSource(current.absolutePath)
            setOnCompletionListener { current.delete(); playNext() }
            setOnErrorListener { _, _, _ -> current.delete(); playNext(); true }
            prepare()
            start()
        }
    }

    private fun notification(): Notification {
        val stopIntent = PendingIntent.getService(this, 2, Intent(this, AudioPlaybackService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Gem Reader")
            .setContentText("Reading selected text aloud")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopIntent)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Gem Reader playback", NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun stopPlayback() {
        player?.release(); player = null
        files.drop(index).forEach { File(it).delete() }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        player?.release(); player = null
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "gem_reader_playback"
        private const val NOTIFICATION_ID = 7401
        private const val ACTION_PLAY = "com.gemreader.PLAY"
        private const val ACTION_STOP = "com.gemreader.STOP"
        private const val EXTRA_FILES = "audio_files"
        fun play(context: Context, files: List<File>) {
            val intent = Intent(context, AudioPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putStringArrayListExtra(EXTRA_FILES, ArrayList(files.map { it.absolutePath }))
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
