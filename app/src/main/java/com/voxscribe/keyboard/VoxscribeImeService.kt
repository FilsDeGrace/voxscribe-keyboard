package com.voxscribe.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Native Android keyboard foundation for Voxscribe.
 * This version intentionally does not request microphone access or collect typed text.
 */
class VoxscribeImeService : InputMethodService() {
    private val green = Color.rgb(23, 98, 77)
    private val ink = Color.rgb(31, 43, 37)
    private val muted = Color.rgb(105, 120, 111)
    private val keyBackground = Color.WHITE
    private var caps = false
    private var symbolMode = false
    private var secureEditor = false
    private var sampleButton: Button? = null
    private var secureNotice: TextView? = null

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(6), dp(7), dp(8))
            setBackgroundColor(Color.rgb(239, 243, 238))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(ImageView(this).apply {
            setImageResource(R.drawable.voxscribe_mark)
            contentDescription = "Voxscribe"
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(27), dp(27)).apply {
            marginEnd = dp(7)
        })
        header.addView(TextView(this).apply {
            text = "VOXSCRIBE"
            textSize = 12f
            setTextColor(green)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = 0.08f
        }, LinearLayout.LayoutParams(0, dp(36), 1f))
        header.addView(TextView(this).apply {
            text = "VOICE INPUT · NEXT"
            textSize = 9f
            setTextColor(muted)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = 0.03f
        })
        root.addView(header)

        secureNotice = TextView(this).apply {
            text = "Sample insertion is disabled in secure fields."
            textSize = 11f
            setTextColor(Color.rgb(155, 75, 40))
            setPadding(dp(5), dp(3), dp(5), dp(3))
            visibility = View.GONE
        }
        root.addView(secureNotice)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        sampleButton = keyButton("Insert sample text", green, Color.WHITE, 13f).apply {
            setOnClickListener { insertSampleText() }
        }
        actionRow.addView(sampleButton, LinearLayout.LayoutParams(0, dp(43), 1f).apply {
            marginEnd = dp(5)
        })
        actionRow.addView(keyButton("Next keyboard", Color.WHITE, ink, 11f).apply {
            setOnClickListener {
                if (!switchToNextInputMethod(false)) {
                    Toast.makeText(this@VoxscribeImeService, "No other enabled keyboard found.", Toast.LENGTH_SHORT).show()
                }
            }
        }, LinearLayout.LayoutParams(dp(112), dp(43)))
        root.addView(actionRow)

        val keyArea = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(keyArea)
        renderKeys(keyArea)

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
        sampleButton?.apply {
            isEnabled = !secureEditor
            alpha = if (secureEditor) 0.45f else 1f
            text = if (secureEditor) "Disabled in secure field" else "Insert sample text"
        }
        secureNotice?.visibility = if (secureEditor) View.VISIBLE else View.GONE
    }

    private fun insertSampleText() {
        if (secureEditor) {
            Toast.makeText(this, "Sample insertion is disabled in secure fields.", Toast.LENGTH_SHORT).show()
            return
        }
        val inserted = currentInputConnection?.commitText("This text was inserted by Voxscribe. ", 1) == true
        Toast.makeText(
            this,
            if (inserted) "Text inserted at the cursor." else "Could not reach the text field. Try again.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun renderKeys(target: LinearLayout) {
        target.removeAllViews()
        if (!symbolMode) {
            addKeyRow(target, listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"))
            addKeyRow(target, listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"), horizontalInset = 12)

            val third = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            third.addView(keyButton("⇧", Color.rgb(221, 229, 221), ink, 16f).apply {
                setOnClickListener { caps = !caps; updateLetterKeys(target) }
            }, keyParams(1.35f))
            listOf("z", "x", "c", "v", "b", "n", "m").forEach { key ->
                third.addView(letterButton(key, target), keyParams(1f))
            }
            third.addView(backspaceButton(), keyParams(1.35f))
            target.addView(third)
        } else {
            addKeyRow(target, listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"))
            addKeyRow(target, listOf("@", "#", "\$", "%", "&", "-", "+", "(", ")", "/"))

            val third = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            third.addView(keyButton("ABC", Color.rgb(221, 229, 221), ink, 12f).apply {
                setOnClickListener { symbolMode = false; renderKeys(target) }
            }, keyParams(1.35f))
            listOf("*", "\"", "'", ":", ";", "!", "?").forEach { key ->
                third.addView(keyButton(key, keyBackground, ink, 16f).apply {
                    setOnClickListener { commit(key) }
                }, keyParams(1f))
            }
            third.addView(backspaceButton(), keyParams(1.35f))
            target.addView(third)
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        bottom.addView(keyButton(if (symbolMode) "ABC" else "?123", Color.rgb(221, 229, 221), ink, 12f).apply {
            setOnClickListener { symbolMode = !symbolMode; renderKeys(target) }
        }, keyParams(1.35f))
        bottom.addView(keyButton(",", keyBackground, ink, 16f).apply {
            setOnClickListener { commit(",") }
        }, keyParams(0.8f))
        bottom.addView(keyButton("English (US)", keyBackground, muted, 11f).apply {
            setOnClickListener { commit(" ") }
        }, keyParams(4.5f))
        bottom.addView(keyButton(".", keyBackground, ink, 16f).apply {
            setOnClickListener { commit(".") }
        }, keyParams(0.8f))
        bottom.addView(keyButton("↵", Color.rgb(221, 229, 221), ink, 16f).apply {
            setOnClickListener { handleEnter() }
        }, keyParams(1.35f))
        target.addView(bottom)
    }

    private fun addKeyRow(root: LinearLayout, keys: List<String>, horizontalInset: Int = 0) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            if (horizontalInset > 0) setPadding(dp(horizontalInset), 0, dp(horizontalInset), 0)
        }
        keys.forEach { key -> row.addView(letterButton(key, root), keyParams(1f)) }
        root.addView(row)
    }

    private fun updateLetterKeys(root: LinearLayout) {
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

    private fun letterButton(letter: String, keyRoot: LinearLayout): Button = keyButton(
        if (caps) letter.uppercase() else letter,
        keyBackground,
        ink,
        17f
    ).apply {
        tag = letter
        setOnClickListener {
            commit(if (caps) letter.uppercase() else letter)
            if (caps) {
                caps = false
                updateLetterKeys(keyRoot)
            }
        }
    }

    private fun backspaceButton(): Button = keyButton("⌫", Color.rgb(221, 229, 221), ink, 17f).apply {
        setOnClickListener {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
    }

    private fun handleEnter() {
        val info = currentInputEditorInfo
        val inputClass = (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
        val isMultiLine = ((info?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val noEnterAction = ((info?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (isMultiLine || inputClass == InputType.TYPE_CLASS_TEXT && noEnterAction) {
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
        elevation = 0f
    }

    private fun keyParams(weight: Float) = LinearLayout.LayoutParams(0, dp(43), weight).apply {
        setMargins(dp(2), dp(3), dp(2), dp(3))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
