package com.voxscribe.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Minimal system IME proof of concept.
 * It deliberately does not request microphone access or collect typed text.
 */
class VoxscribeImeService : InputMethodService() {
    private val green = Color.rgb(23, 98, 77)
    private val ink = Color.rgb(31, 43, 37)
    private val muted = Color.rgb(105, 120, 111)
    private val keyBackground = Color.WHITE
    private var caps = false
    private var secureEditor = false
    private var voiceDemoButton: Button? = null
    private var secureNotice: TextView? = null

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(8))
            setBackgroundColor(Color.rgb(239, 243, 238))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextView(this).apply {
            text = "VOXSCRIBE"
            textSize = 13f
            setTextColor(green)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = 0.08f
        }, LinearLayout.LayoutParams(0, dp(38), 1f))
        header.addView(TextView(this).apply {
            text = "KEYBOARD · POC"
            textSize = 10f
            setTextColor(muted)
            setTypeface(typeface, Typeface.BOLD)
        })
        root.addView(header)

        secureNotice = TextView(this).apply {
            text = "Voice capture is disabled in secure fields."
            textSize = 12f
            setTextColor(Color.rgb(155, 75, 40))
            setPadding(dp(5), dp(4), dp(5), dp(4))
            visibility = View.GONE
        }
        root.addView(secureNotice)

        val demoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        voiceDemoButton = keyButton("Insert test transcript", green, Color.WHITE, 14f).apply {
            setOnClickListener { insertDemoTranscript() }
        }
        demoRow.addView(voiceDemoButton, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
            marginEnd = dp(5)
        })
        demoRow.addView(keyButton("Next keyboard", Color.WHITE, ink, 12f).apply {
            setOnClickListener {
                if (!switchToNextInputMethod(false)) {
                    Toast.makeText(this@VoxscribeImeService, "No other enabled keyboard found.", Toast.LENGTH_SHORT).show()
                }
            }
        }, LinearLayout.LayoutParams(dp(116), dp(44)))
        root.addView(demoRow)

        addKeyRow(root, listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"))
        addKeyRow(root, listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"), horizontalInset = 12)

        val third = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        third.addView(keyButton("⇧", Color.rgb(221, 229, 221), ink, 17f).apply {
            setOnClickListener { caps = !caps; updateLetterKeys(root) }
        }, keyParams(1.35f))
        listOf("z", "x", "c", "v", "b", "n", "m").forEach { key ->
            third.addView(letterButton(key), keyParams(1f))
        }
        third.addView(keyButton("⌫", Color.rgb(221, 229, 221), ink, 17f).apply {
            setOnClickListener { currentInputConnection?.deleteSurroundingText(1, 0) }
        }, keyParams(1.35f))
        root.addView(third)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        bottom.addView(keyButton("?123", Color.rgb(221, 229, 221), ink, 12f).apply {
            setOnClickListener { Toast.makeText(this@VoxscribeImeService, "Number and symbol layout is planned for the next keyboard pass.", Toast.LENGTH_SHORT).show() }
        }, keyParams(1.4f))
        bottom.addView(keyButton(",", keyBackground, ink, 17f).apply {
            setOnClickListener { commit(",") }
        }, keyParams(0.8f))
        bottom.addView(keyButton("English (US)", keyBackground, muted, 12f).apply {
            setOnClickListener { commit(" ") }
        }, keyParams(4.6f))
        bottom.addView(keyButton(".", keyBackground, ink, 17f).apply {
            setOnClickListener { commit(".") }
        }, keyParams(0.8f))
        bottom.addView(keyButton("↵", Color.rgb(221, 229, 221), ink, 17f).apply {
            setOnClickListener { handleEnter() }
        }, keyParams(1.4f))
        root.addView(bottom)

        updateSecureFieldUi()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        secureEditor = info?.let { isSecureInput(it) } ?: false
        updateSecureFieldUi()
    }

    private fun isSecureInput(info: EditorInfo): Boolean {
        val inputClass = info.inputType and InputType.TYPE_MASK_CLASS
        val variation = info.inputType and InputType.TYPE_MASK_VARIATION
        return when (inputClass) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    private fun updateSecureFieldUi() {
        voiceDemoButton?.apply {
            isEnabled = !secureEditor
            alpha = if (secureEditor) 0.45f else 1f
            text = if (secureEditor) "Voice disabled in secure field" else "Insert test transcript"
        }
        secureNotice?.visibility = if (secureEditor) View.VISIBLE else View.GONE
    }

    private fun insertDemoTranscript() {
        if (secureEditor) {
            Toast.makeText(this, "Voice input is disabled in secure fields.", Toast.LENGTH_SHORT).show()
            return
        }
        val inserted = currentInputConnection?.commitText("This text was inserted by Voxscribe. ", 1) == true
        Toast.makeText(
            this,
            if (inserted) "Text inserted at the cursor." else "Could not reach the text field. Copy or try again.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun addKeyRow(root: LinearLayout, keys: List<String>, horizontalInset: Int = 0) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            if (horizontalInset > 0) {
                setPadding(dp(horizontalInset), 0, dp(horizontalInset), 0)
            }
        }
        keys.forEach { key -> row.addView(letterButton(key), keyParams(1f)) }
        root.addView(row)
    }

    private fun updateLetterKeys(root: LinearLayout) {
        // Refresh text labels without rebuilding the active input view.
        fun update(view: View) {
            if (view is Button && view.tag is String) {
                val value = view.tag as String
                view.text = if (caps) value.uppercase() else value
            } else if (view is LinearLayout) {
                for (i in 0 until view.childCount) update(view.getChildAt(i))
            }
        }
        update(root)
    }

    private fun letterButton(letter: String): Button = keyButton(
        if (caps) letter.uppercase() else letter,
        keyBackground,
        ink,
        17f
    ).apply {
        tag = letter
        setOnClickListener { commit(if (caps) letter.uppercase() else letter) }
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
    }

    private fun handleEnter() {
        val info = currentInputEditorInfo
        val inputClass = info?.inputType?.and(InputType.TYPE_MASK_CLASS)
        val isMultiLine = ((info?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        if (isMultiLine || inputClass == InputType.TYPE_CLASS_TEXT && info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            commit("\n")
        } else {
            sendDefaultEditorAction(false)
        }
    }

    private fun keyButton(textValue: String, fill: Int, textColor: Int, size: Float): Button = Button(this).apply {
        this.text = textValue
        isAllCaps = false
        textSize = size
        setTextColor(textColor)
        typeface = Typeface.DEFAULT
        minHeight = dp(42)
        minimumHeight = dp(42)
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(2), 0, dp(2), 0)
        background = GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(8).toFloat()
            setStroke(dp(1), Color.rgb(229, 234, 228))
        }
        stateListAnimator = null
    }

    private fun keyParams(weight: Float) = LinearLayout.LayoutParams(0, dp(43), weight).apply {
        setMargins(dp(2), dp(3), dp(2), dp(3))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
