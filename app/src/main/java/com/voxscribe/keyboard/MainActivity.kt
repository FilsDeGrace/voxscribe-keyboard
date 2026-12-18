package com.voxscribe.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val green = Color.rgb(23, 98, 77)
    private val ink = Color.rgb(31, 43, 37)
    private val muted = Color.rgb(105, 120, 111)
    private val paper = Color.rgb(244, 246, 241)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = paper
        window.navigationBarColor = paper
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
            setBackgroundColor(paper)
        }
        scroll.addView(page)

        page.addView(label("VOXSCRIBE", 13f, green, true))
        page.addView(space(10))
        page.addView(label("Your voice, wherever you type.", 27f, ink, true))
        page.addView(space(8))
        page.addView(label(
            "This first prototype proves the Android keyboard can place text into the field that currently has your cursor. Voice recording and Puter transcription come next.",
            16f, muted, false
        ))
        page.addView(space(24))

        page.addView(actionButton("1. Enable Voxscribe Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        page.addView(space(10))
        page.addView(actionButton("2. Choose Voxscribe Keyboard") {
            val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            manager.showInputMethodPicker()
        })
        page.addView(space(24))
        page.addView(label("TEST THE CURSOR INSERTION", 12f, muted, true))
        page.addView(space(9))
        page.addView(label(
            "Tap this field, place the cursor between words, then press the Voxscribe demo button on the keyboard.",
            15f, muted, false
        ))
        page.addView(space(10))
        val testField = EditText(this).apply {
            hint = "Tap here, then test Voxscribe…"
            setText("The cursor should insert text here.")
            textSize = 17f
            setTextColor(ink)
            setHintTextColor(muted)
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(Color.WHITE, dp(14), Color.rgb(221, 228, 221))
        }
        page.addView(testField, LinearLayout.LayoutParams(-1, dp(116)))
        page.addView(space(22))
        page.addView(label("WHAT THIS BUILD DOES NOT DO YET", 12f, muted, true))
        page.addView(space(8))
        page.addView(label(
            "• No microphone permission is requested yet.\n• No audio is recorded or uploaded.\n• The demo button inserts a fixed test sentence only.\n\nThat lets us verify the system keyboard and cursor insertion independently before adding microphone and AI complexity.",
            15f, ink, false
        ))
        page.addView(space(22))
        page.addView(label("Voxscribe Keyboard · Android proof of concept 0.1.0", 12f, muted, false))

        setContentView(scroll)
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(dp(3).toFloat(), 1f)
        }

    private fun actionButton(text: String, action: () -> Unit): Button = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 16f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = rounded(green, dp(13))
        minHeight = dp(54)
        setPadding(dp(16), dp(10), dp(16), dp(10))
        setOnClickListener { action() }
    }

    private fun space(height: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int? = null) =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radius.toFloat()
            if (stroke != null) setStroke(dp(1), stroke)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
