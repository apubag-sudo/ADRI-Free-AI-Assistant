
package com.adri.companion

import android.animation.ValueAnimator
import android.os.Bundle
import android.os.SystemClock
import android.graphics.*
import android.view.View
import android.view.Gravity
import android.view.animation.LinearInterpolator
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*
import android.speech.tts.TextToSpeech
import java.util.Locale
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
class MainActivity : AppCompatActivity() {

    private lateinit var chatLayout: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView
    private lateinit var avatar: ImageView
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

FirebaseAppCheck.getInstance()
    .installAppCheckProviderFactory(
        PlayIntegrityAppCheckProviderFactory.getInstance()
    )
        tts = TextToSpeech(this) { status ->
    if (status == TextToSpeech.SUCCESS) {
        val result = tts.setLanguage(Locale("bn", "IN"))

        if (result == TextToSpeech.LANG_MISSING_DATA ||
            result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.language = Locale.US
        }

        tts.setSpeechRate(0.95f)
        tts.setPitch(1.05f)
    tts.setOnUtteranceProgressListener(
    object : android.speech.tts.UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {}
        override fun onDone(utteranceId: String?) {}
        override fun onError(utteranceId: String?) {}
    }
)
    }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(245, 247, 250))
            setPadding(16, 16, 16, 16)
        }

        val title = TextView(this).apply {
            text = "ADRI AI"
            textSize = 26f
            setTextColor(Color.rgb(30, 80, 160))
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        }

        avatar = ImageView(this).apply {
    setImageResource(R.drawable.adri_avatar)
    scaleType = ImageView.ScaleType.FIT_CENTER
    contentDescription = "ADRI AI Avatar"
}
                    
        scrollView = ScrollView(this)

        chatLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
        }

        scrollView.addView(chatLayout)

        val welcome = TextView(this).apply {
            text = "নমস্কার! আমি ADRI AI\nআপনাকে কীভাবে সাহায্য করতে পারি?"
            textSize = 18f
            setTextColor(Color.DKGRAY)
            setPadding(12, 20, 12, 20)
        }

        chatLayout.addView(welcome)

        val inputLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        messageInput = EditText(this).apply {
            hint = "আপনার মেসেজ লিখুন..."
            textSize = 16f
            setSingleLine(true)
        }

        val sendButton = Button(this).apply {
            text = "Send"
            setOnClickListener {
                sendMessage()
            }
        }

        inputLayout.addView(
            messageInput,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        inputLayout.addView(sendButton)

        root.addView(title)

        root.addView(
    avatar,
    LinearLayout.LayoutParams(
        -1, dp(230)
    )
)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        root.addView(inputLayout)

        setContentView(root)
    }

    private fun dp(value: Int): Int {
    return (value * resources.displayMetrics.density).toInt()
}

private fun sendMessage() {
    val message = messageInput.text.toString().trim()

    if (message.isEmpty()) {
        Toast.makeText(this, "মেসেজ লিখুন", Toast.LENGTH_SHORT).show()
        return
    }

    addMessage("আপনি: $message")
    messageInput.text.clear()

    lifecycleScope.launch {
        try {
            addMessage("ADRI AI: ভাবছি...")

            val model = Firebase.ai(
                backend = GenerativeBackend.googleAI()
            ).generativeModel("gemini-2.5-flash")

            val response = model.generateContent(
                "You are ADRI, a friendly bilingual AI assistant. " +
                "Reply in Bengali when the user writes Bengali, " +
                "and in English when the user writes English. " +
                "User message: $message"
            )

            val reply = response.text
                ?: "দুঃখিত, উত্তর পাওয়া যায়নি।"

            addMessage("ADRI AI: $reply")
            speakText(reply)

        } catch (e: Exception) {
            addMessage("ADRI AI Error: ${e.message}")
        }
    }
}


    private fun addMessage(message: String) {
        val textView = TextView(this).apply {
            text = message
            textSize = 16f
            setTextColor(Color.DKGRAY)
            setPadding(12, 12, 12, 12)
        }

        chatLayout.addView(textView)

        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

       private fun speakText(text: String) {
    val language = if (
        text.any { it in '\u0980'..'\u09FF' }
    ) Locale("bn", "IN") else Locale.US

    val result = tts.setLanguage(language)

    if (result >= TextToSpeech.LANG_AVAILABLE) {
        tts.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "ADRI_VOICE"
        )
    }
 }
}

        
