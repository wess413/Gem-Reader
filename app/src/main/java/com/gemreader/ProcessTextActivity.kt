package com.gemreader

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

class ProcessTextActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
        val message = if (text.isBlank()) "No text was provided." else
            "Gem Reader received ${text.length} characters. Offline speech is not integrated yet."
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
