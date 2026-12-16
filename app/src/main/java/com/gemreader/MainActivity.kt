package com.gemreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Gem Reader", style = MaterialTheme.typography.headlineLarge)
                    Text("English-only offline reading app prototype.")
                    Text("Select text in another app and choose Read with Gem Reader from the selection menu.")
                    Text("Kokoro-82M voice runtime and model pack are not integrated in this scaffold yet.")
                }
            }
        }
    }
}
