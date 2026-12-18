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
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val green = Color.rgb(23, 98, 77)
    private val greenDark = Color.rgb(16, 75, 59)
    private val ink = Color.rgb(31, 43, 37)
    private val muted = Color.rgb(105, 120, 111)
    private val paper = Color.rgb(244, 246, 241)
    private val line = Color.rgb(224, 231, 223)

    private var enabledValue: TextView? = null
    private var selectedValue: TextView? = null
    private var enabledDescription: TextView? = null
    private var selectedDescription: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = paper
        window.navigationBarColor = paper
        @Suppress("DEPRECATION")
        run {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }

        val scroll = ScrollView(this).apply { isFillViewport = true }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(28))
            setBackgroundColor(paper)
        }
        scroll.addView(page)

        page.addView(brandHeader())
        page.addView(space(22))
        page.addView(heroCard())
        page.addView(space(24))
        page.addView(sectionLabel("SET UP YOUR KEYBOARD"))
        page.addView(space(10))
        page.addView(statusCard())
        page.addView(space(12))
        page.addView(actionButton("1. Enable Voxscribe Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        page.addView(space(9))
        page.addView(secondaryActionButton("2. Choose Voxscribe Keyboard") {
            val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            manager.showInputMethodPicker()
        })
        page.addView(space(25))
        page.addView(sectionLabel("TRY IT IN THIS FIELD"))
        page.addView(space(8))
        page.addView(bodyText(
            "Tap inside the field. Move the cursor, then use the sample action on the keyboard to test insertion.",
            15f
        ))
        page.addView(space(10))
        val testField = EditText(this).apply {
            hint = "Tap here and place your cursor…"
            setText("The cursor should insert text here.")
            textSize = 17f
            setTextColor(ink)
            setHintTextColor(muted)
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = rounded(Color.WHITE, dp(16), line)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        page.addView(testField, LinearLayout.LayoutParams(-1, dp(126)))
        page.addView(space(22))
        page.addView(nextMilestoneCard())
        page.addView(space(22))
        page.addView(TextView(this).apply {
            text = "VOXSCRIBE  ·  ANDROID KEYBOARD 0.2.0"
            textSize = 11f
            letterSpacing = 0.06f
            setTextColor(muted)
            gravity = Gravity.CENTER
        })

        setContentView(scroll)
        refreshSetupStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshSetupStatus()
    }

    private fun brandHeader(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(ImageView(this@MainActivity).apply {
            setImageResource(R.drawable.voxscribe_mark)
            contentDescription = "Voxscribe icon"
        }, LinearLayout.LayoutParams(dp(52), dp(52)))
        val titles = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            addView(TextView(this@MainActivity).apply {
                text = "Voxscribe"
                textSize = 20f
                setTextColor(ink)
                setTypeface(typeface, Typeface.BOLD)
            })
            addView(TextView(this@MainActivity).apply {
                text = "YOUR VOICE, WHEREVER YOU TYPE"
                textSize = 9f
                letterSpacing = 0.08f
                setTextColor(muted)
                setTypeface(typeface, Typeface.BOLD)
            })
        }
        addView(titles, LinearLayout.LayoutParams(0, -2, 1f))
    }

    private fun heroCard(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(22), dp(20), dp(22))
        background = rounded(greenDark, dp(20))
        addView(TextView(this@MainActivity).apply {
            text = "SPEAK.\nGET IT WRITTEN."
            textSize = 27f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(dp(1).toFloat(), 1f)
        })
        addView(space(9))
        addView(TextView(this@MainActivity).apply {
            text = "A keyboard built around your voice. This version establishes the Android keyboard and reliable cursor insertion before speech capture is added."
            textSize = 14f
            setTextColor(Color.rgb(224, 238, 229))
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        addView(space(13))
        addView(TextView(this@MainActivity).apply {
            text = "FOUNDATION BUILD  ·  0.2.0"
            textSize = 10f
            letterSpacing = 0.07f
            setTextColor(Color.rgb(190, 218, 202))
            setTypeface(typeface, Typeface.BOLD)
        })
    }

    private fun statusCard(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        background = rounded(Color.WHITE, dp(16), line)
        addView(statusColumn("KEYBOARD ENABLED"), LinearLayout.LayoutParams(0, -2, 1f))
        val divider = View(this@MainActivity).apply { setBackgroundColor(line) }
        addView(divider, LinearLayout.LayoutParams(dp(1), dp(48)).apply {
            setMargins(dp(10), 0, dp(10), 0)
        })
        addView(statusColumn("CURRENT KEYBOARD"), LinearLayout.LayoutParams(0, -2, 1f))
    }

    private fun statusColumn(title: String): View {
        val wrapper = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        wrapper.addView(TextView(this).apply {
            text = title
            textSize = 9f
            letterSpacing = 0.05f
            setTextColor(muted)
            setTypeface(typeface, Typeface.BOLD)
        })
        val value = TextView(this).apply {
            text = "Checking…"
            textSize = 16f
            setTextColor(ink)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(5), 0, 0)
        }
        val description = TextView(this).apply {
            text = ""
            textSize = 11f
            setTextColor(muted)
            setPadding(0, dp(2), 0, 0)
        }
        wrapper.addView(value)
        wrapper.addView(description)
        if (title == "KEYBOARD ENABLED") {
            enabledValue = value
            enabledDescription = description
        } else {
            selectedValue = value
            selectedDescription = description
        }
        return wrapper
    }

    private fun refreshSetupStatus() {
        val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabled = manager.enabledInputMethodList.any { it.packageName == packageName }
        val selected = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.startsWith("$packageName/") == true

        enabledValue?.text = if (enabled) "Enabled" else "Not yet"
        enabledDescription?.text = if (enabled) "Ready to select" else "Allow in system settings"
        selectedValue?.text = if (selected) "Selected" else "Not active"
        selectedDescription?.text = if (selected) "Ready to type" else "Choose from keyboard picker"
        enabledValue?.setTextColor(if (enabled) green else ink)
        selectedValue?.setTextColor(if (selected) green else ink)
    }

    private fun nextMilestoneCard(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(15), dp(16), dp(15))
        background = rounded(Color.rgb(232, 239, 231), dp(16))
        addView(TextView(this@MainActivity).apply {
            text = "WHAT COMES NEXT"
            textSize = 11f
            letterSpacing = 0.06f
            setTextColor(green)
            setTypeface(typeface, Typeface.BOLD)
        })
        addView(space(8))
        addView(TextView(this@MainActivity).apply {
            text = "• Microphone capture with clear permission controls\n• Puter speech-to-text and editable transcript preview\n• Insert, save, or send a note to your Voxscribe workspace"
            textSize = 14f
            setTextColor(ink)
            setLineSpacing(dp(4).toFloat(), 1f)
        })
        addView(space(8))
        addView(TextView(this@MainActivity).apply {
            text = "This build does not record or upload audio."
            textSize = 12f
            setTextColor(muted)
        })
    }

    private fun sectionLabel(text: String) = TextView(this).apply {
        this.text = text
        textSize = 11f
        letterSpacing = 0.07f
        setTextColor(muted)
        setTypeface(typeface, Typeface.BOLD)
    }

    private fun bodyText(text: String, size: Float) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(muted)
        setLineSpacing(dp(3).toFloat(), 1f)
    }

    private fun actionButton(text: String, action: () -> Unit): Button = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 15f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = rounded(green, dp(14))
        minHeight = dp(54)
        setPadding(dp(16), dp(10), dp(16), dp(10))
        setOnClickListener { action() }
    }

    private fun secondaryActionButton(text: String, action: () -> Unit): Button = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 15f
        setTextColor(green)
        typeface = Typeface.DEFAULT_BOLD
        background = rounded(Color.WHITE, dp(14), line)
        minHeight = dp(54)
        setPadding(dp(16), dp(10), dp(16), dp(10))
        setOnClickListener { action() }
    }

    private fun space(height: Int) = View(this).apply {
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
