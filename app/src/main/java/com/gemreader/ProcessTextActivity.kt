package com.gemreader

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.io.File

class ProcessTextActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val selectedText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()?.trim().orEmpty()
        if (selectedText.isBlank()) { finish(); return }
        lifecycleScope.launch {
            val engine = KokoroEngine(this@ProcessTextActivity)
            try {
                val prefs = getSharedPreferences("gem_reader", MODE_PRIVATE)
                val voice = prefs.getInt("voice_id", 0).coerceIn(0, 10)
                val speed = prefs.getFloat("speed", 1f)
                Toast.makeText(this@ProcessTextActivity, "Gem Reader is preparing your voice…", Toast.LENGTH_SHORT).show()
                engine.initialize { status -> runOnUiThread { Toast.makeText(this@ProcessTextActivity, status, Toast.LENGTH_LONG).show() } }
                val audioFiles = TextChunker.split(selectedText).mapIndexed { index, chunk ->
                    val output = File(cacheDir, "gem-reader-${System.currentTimeMillis()}-$index.wav")
                    engine.render(chunk, output, voice, speed)
                    output
                }
                check(audioFiles.isNotEmpty()) { "There was no text to read" }
                AudioPlaybackService.play(this@ProcessTextActivity, audioFiles)
            } catch (error: Throwable) {
                android.util.Log.e("GemReader", "Speech generation failed", error)
                Toast.makeText(this@ProcessTextActivity, "Gem Reader: ${error.message ?: "Speech failed"}", Toast.LENGTH_LONG).show()
            } finally {
                engine.release()
                finish()
            }
        }
    }
}
