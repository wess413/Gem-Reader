package com.gemreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class Voice(val id: Int, val name: String)

class MainActivity : ComponentActivity() {
    private val voices = listOf(
        Voice(0, "Heart · American female"), Voice(1, "Bella · American female"),
        Voice(2, "Nicole · American female"), Voice(3, "Sarah · American female"),
        Voice(4, "Sky · American female"), Voice(5, "Adam · American male"),
        Voice(6, "Michael · American male"), Voice(7, "Emma · British female"),
        Voice(8, "Isabella · British female"), Voice(9, "George · British male"),
        Voice(10, "Lewis · British male")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("gem_reader", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                var selectedVoice by remember { mutableIntStateOf(prefs.getInt("voice_id", 0)) }
                var speed by remember { mutableFloatStateOf(prefs.getFloat("speed", 1f)) }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Gem Reader", style = MaterialTheme.typography.headlineLarge)
                    Text("Natural English voices powered by Kokoro, running directly on your phone.")
                    Text("How to read", style = MaterialTheme.typography.titleMedium)
                    Text("Select text in another app, tap the three-dot selection menu, then choose Read with Gem Reader. The first use downloads the voice model once. After that, speech works offline.")
                    Text("Choose a voice", style = MaterialTheme.typography.titleMedium)
                    voices.forEach { voice ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(voice.name, modifier = Modifier.weight(1f))
                            RadioButton(selected = selectedVoice == voice.id, onClick = {
                                selectedVoice = voice.id
                                prefs.edit().putInt("voice_id", voice.id).apply()
                            })
                        }
                    }
                    Text("Reading speed: ${"%.2f".format(speed)}×", style = MaterialTheme.typography.titleMedium)
                    Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.75f..1.25f, onValueChangeFinished = { prefs.edit().putFloat("speed", speed).apply() })
                    Text("The English voice pack is downloaded once from the Sherpa-ONNX model release. Selected text is processed on-device and is not sent to a speech server.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
