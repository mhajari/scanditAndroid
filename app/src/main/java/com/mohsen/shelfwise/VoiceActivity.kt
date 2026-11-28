package com.mohsen.shelfwise

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged

/** Start screen: the shopper says (or types) what they need, then starts scanning. */
class VoiceActivity : AppCompatActivity() {

    private lateinit var needsText: EditText

    // "Register now, get the answer later": Android calls this block when speech recognition ends.
    private val speechLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                needsText.setText(matches?.firstOrNull() ?: "")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_voice)
        // Keep content clear of the status and navigation bars.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        needsText = findViewById(R.id.needsText)
        val heardText = findViewById<TextView>(R.id.heardText)
        // Read back what we understood every time the text changes (spoken or typed).
        needsText.doAfterTextChanged { heardText.text = NeedsParser.parse(it.toString()).summary() }
        heardText.text = Needs().summary()
        findViewById<Button>(R.id.speakButton).setOnClickListener { startListening() }
        findViewById<Button>(R.id.scanButton).setOnClickListener { openScanner() }
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_hint))
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_speech_service, Toast.LENGTH_LONG).show()
        }
    }

    private fun openScanner() {
        // An Intent is a message "open this screen"; extras carry data to it.
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(MainActivity.EXTRA_NEEDS, needsText.text.toString())
        startActivity(intent)
    }
}
