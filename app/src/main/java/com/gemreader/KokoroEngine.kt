package com.gemreader

import android.content.Context
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsKokoroModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL

/** Downloads the official English int8 Kokoro model once, then runs all speech locally. */
class KokoroEngine(private val context: Context) {
    private val modelDir = File(context.filesDir, "kokoro-int8-en-v0_19")
    private var tts: OfflineTts? = null

    suspend fun initialize(onStatus: (String) -> Unit = {}) = withContext(Dispatchers.IO) {
        val model = File(modelDir, "model.int8.onnx")
        val voices = File(modelDir, "voices.bin")
        val tokens = File(modelDir, "tokens.txt")
        val lexicon = File(modelDir, "lexicon-en-us.txt")
        if (!model.exists() || !voices.exists() || !tokens.exists()) {
            onStatus("Downloading the English voice model. This is a one-time download.")
            modelDir.mkdirs()
            val archive = File(context.cacheDir, "kokoro-int8-en-v0_19.tar.bz2")
            download(MODEL_URL, archive)
            onStatus("Installing voice model…")
            extractRequiredFiles(archive)
            archive.delete()
        }
        if (!lexicon.exists()) {
            onStatus("Preparing English pronunciation data…")
            download(LEXICON_URL, lexicon)
        }
        check(model.exists() && voices.exists() && tokens.exists() && lexicon.exists()) {
            "The Kokoro voice model is incomplete. Please retry while connected to Wi-Fi."
        }
        val kokoro = OfflineTtsKokoroModelConfig(
            model = model.absolutePath,
            voices = voices.absolutePath,
            tokens = tokens.absolutePath,
            lexicon = lexicon.absolutePath,
            lang = "en-us"
        )
        tts = OfflineTts(
            config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(kokoro = kokoro, numThreads = 4, provider = "cpu"),
                maxNumSentences = 1
            )
        )
    }

    suspend fun render(text: String, output: File, speakerId: Int, speed: Float) = withContext(Dispatchers.Default) {
        val engine = tts ?: error("Speech engine is not initialized")
        val audio = engine.generate(text = text, sid = speakerId, speed = speed.coerceIn(0.75f, 1.25f))
        check(audio.save(output.absolutePath)) { "Could not save generated audio" }
    }

    fun release() {
        runCatching { tts?.release() }
        tts = null
    }

    private fun download(url: String, destination: File) {
        val temp = File(destination.parentFile, destination.name + ".download")
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 30_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "GemReader-Android")
        }
        try {
            connection.connect()
            check(connection.responseCode in 200..299) { "Download failed: HTTP ${connection.responseCode}" }
            connection.inputStream.use { input -> temp.outputStream().buffered().use { output -> input.copyTo(output) } }
            check(temp.length() > 0) { "Downloaded file was empty" }
            if (destination.exists()) destination.delete()
            check(temp.renameTo(destination)) { "Could not save downloaded model file" }
        } finally {
            connection.disconnect()
            temp.delete()
        }
    }

    private fun extractRequiredFiles(archive: File) {
        val required = setOf("model.int8.onnx", "voices.bin", "tokens.txt", "LICENSE")
        val found = mutableSetOf<String>()
        TarArchiveInputStream(BZip2CompressorInputStream(FileInputStream(archive))).use { tar ->
            while (true) {
                val entry = tar.nextTarEntry ?: break
                if (entry.isDirectory) continue
                val name = entry.name.substringAfterLast('/')
                if (name !in required) continue
                val out = File(modelDir, name)
                out.outputStream().buffered().use { output -> tar.copyTo(output) }
                found += name
            }
        }
        check(found.containsAll(required - "LICENSE")) { "The downloaded Kokoro archive is missing required files" }
    }

    companion object {
        private const val MODEL_URL = "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/kokoro-int8-en-v0_19.tar.bz2"
        private const val LEXICON_URL = "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/lexicon-en-us.txt"
    }
}
