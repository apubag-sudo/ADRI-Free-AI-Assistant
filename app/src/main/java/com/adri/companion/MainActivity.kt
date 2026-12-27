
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

class MainActivity : AppCompatActivity() {

    private lateinit var chatLayout: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView
    private lateinit var avatar: ImageView
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            Toast.makeText(
                this,
                "মেসেজ লিখুন",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        addMessage("আপনি: $message")
        messageInput.text.clear()

        

        val reply = "আপনার মেসেজ পেয়েছি। AI সার্ভার সংযোগ এখনো তৈরি করা হয়নি।"

addMessage("ADRI AI: $reply")

speakText(reply)

        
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

class RobotFaceView(context: android.content.Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    private var talking = false

    init {
        
    setBackgroundColor(Color.LTGRAY)
    
    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        

        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = LinearInterpolator()

            addUpdateListener {
                phase = it.animatedValue as Float
                invalidate()
            }

            start()
        }
    }

    fun setTalking(active: Boolean) {
        talking = active
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h / 2f

        val size = min(w * 0.55f, h * 0.75f)

        canvas.save()
        canvas.translate(cx, cy)

        // Blue outer glow
        paint.color = Color.rgb(100, 190, 255)
        paint.style = Paint.Style.FILL
        paint.setShadowLayer(25f, 0f, 0f,
            Color.rgb(50, 150, 255))

        canvas.drawCircle(0f, 0f, size * 0.62f, paint)
        paint.clearShadowLayer()

        // Robot head
        paint.color = Color.rgb(35, 105, 210)
        canvas.drawRoundRect(
            -size * 0.48f,
            -size * 0.42f,
            size * 0.48f,
            size * 0.42f,
            size * 0.18f,
            size * 0.18f,
            paint
        )

        // Face screen
        paint.color = Color.rgb(15, 35, 75)

        canvas.drawRoundRect(
            -size * 0.38f,
            -size * 0.30f,
            size * 0.38f,
            size * 0.30f,
            size * 0.12f,
            size * 0.12f,
            paint
        )

        // Antenna
        paint.color = Color.CYAN
        paint.strokeWidth = size * 0.035f
        paint.style = Paint.Style.STROKE

        canvas.drawLine(
            0f, -size * 0.42f,
            0f, -size * 0.62f, paint
        )

        paint.style = Paint.Style.FILL
        canvas.drawCircle(
            0f, -size * 0.67f,
            size * 0.07f, paint
        )

        // Eyes blink animation
        val blink =
            SystemClock.uptimeMillis() % 3500L < 160L

        paint.color = Color.CYAN

        val eyeY = -size * 0.08f

        if (blink) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = size * 0.035f

            canvas.drawLine(
                -size * 0.23f, eyeY,
                -size * 0.08f, eyeY, paint
            )

            canvas.drawLine(
                size * 0.08f, eyeY,
                size * 0.23f, eyeY, paint
            )

            paint.style = Paint.Style.FILL
        } else {
            canvas.drawCircle(
                -size * 0.16f,
                eyeY,
                size * 0.065f, paint
            )

            canvas.drawCircle(
                size * 0.16f,
                eyeY,
                size * 0.065f, paint
            )
        }

        // Cheeks
        paint.color = Color.rgb(255, 120, 160)

        canvas.drawCircle(
            -size * 0.28f,
            size * 0.10f,
            size * 0.045f, paint
        )

        canvas.drawCircle(
            size * 0.28f,
            size * 0.10f,
            size * 0.045f, paint
        )

        // Animated smiling mouth
        paint.color = Color.CYAN
        paint.strokeWidth = size * 0.035f
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND

        val mouth = Path()

        val opening = if (talking) {
            size * 0.12f * abs(sin(phase * PI)).toFloat()
        } else {
            size * 0.09f
        }

        mouth.moveTo(-size * 0.15f, size * 0.19f)

        mouth.quadTo(
            0f,
            size * (0.19f + opening),
            size * 0.15f,
            size * 0.19f
        )

        canvas.drawPath(mouth, paint)

        paint.style = Paint.Style.FILL

        canvas.restore()
    }
}
