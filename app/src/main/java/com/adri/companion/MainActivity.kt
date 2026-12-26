
package com.adri.companion

import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var chatLayout: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
            setPadding(8, 20, 8, 20)
        }

        scrollView = ScrollView(this)

        chatLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
        }

        scrollView.addView(chatLayout)

        val welcome = TextView(this).apply {
            text = "নমস্কার! আমি ADRI AI\n" +
                  "আপনাকে কীভাবে সাহায্য করতে পারি?"
    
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
            scrollView,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )
        root.addView(inputLayout)

        setContentView(root)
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

        addMessage(
            "ADRI AI: আপনার মেসেজ পেয়েছি। " +
            "AI সার্ভার সংযোগ এখনো তৈরি করা হয়নি।"
        )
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
}
