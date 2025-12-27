package com.mig.keyboard

import android.inputmethodservice.InputMethodService
import android.inputmethodservice.Keyboard
import android.inputmethodservice.KeyboardView
import android.view.LayoutInflater
import android.view.View
import android.util.Log
import android.widget.FrameLayout
import android.widget.TextView
import android.view.ViewGroup
import android.content.Context

class MigInputMethodService : InputMethodService(), KeyboardView.OnKeyboardActionListener {

    private var keyboardView: KeyboardView? = null
    private var keyboard: Keyboard? = null
    private var isShifted: Boolean = false

    private fun writeLogToFile(text: String) {
        try {
            openFileOutput("ime_log.txt", Context.MODE_APPEND).use { fos ->
                fos.write((text + "\n").toByteArray())
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    override fun onCreateInputView(): View? {
        writeLogToFile("onCreateInputView: start")
        // Build the input view programmatically to avoid inflation issues
        try {
            val container = android.widget.LinearLayout(this)
            container.orientation = android.widget.LinearLayout.VERTICAL
            container.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

            val tv = TextView(this)
            tv.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            tv.text = "MigBoard"
            tv.setPadding(8, 8, 8, 8)
            tv.gravity = android.view.Gravity.CENTER
            container.addView(tv)

            // Create KeyboardView programmatically
            val kv = KeyboardView(this, null)
            kv.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            keyboardView = kv
            keyboard = Keyboard(this, R.xml.qwerty)
            keyboardView?.keyboard = keyboard
            keyboardView?.setOnKeyboardActionListener(this)
            keyboardView?.visibility = View.VISIBLE
            keyboardView?.isEnabled = true
            try {
                keyboardView?.isPreviewEnabled = true
            } catch (e: Exception) {
                // ignore
            }
            keyboardView?.invalidateAllKeys()
            container.addView(keyboardView)
            Log.i("MigInputMethodService", "onCreateInputView: programmatic view created")
            writeLogToFile("onCreateInputView: programmatic view created")
            return container
        } catch (e: Exception) {
            Log.e("MigInputMethodService", "Erreur lors de onCreateInputView programmatique", e)
            writeLogToFile("onCreateInputView exception: " + e.stackTraceToString())
            return createFallbackView(this)
        }
    }

    private fun createFallbackView(context: Context): View {
        val root = FrameLayout(context)
        root.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        val tv = TextView(context)
        tv.layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        tv.text = "MigBoard"
        tv.setPadding(8, 8, 8, 8)
        root.addView(tv)
        try {
            val kv = KeyboardView(context, null)
            kv.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            val kb = Keyboard(context, R.xml.qwerty)
            kv.keyboard = kb
            kv.setOnKeyboardActionListener(this)
            kv.visibility = View.VISIBLE
            kv.isEnabled = true
            try { kv.isPreviewEnabled = true } catch (e: Exception) {}
            kv.invalidateAllKeys()
            val lp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.topMargin = 48
            root.addView(kv, lp)
        } catch (e: Exception) {
            // if even fallback keyboard fails, ignore and keep text only
        }
        return root
    }

    override fun onKey(primaryCode: Int, keyCodes: IntArray?) {
        val ic = currentInputConnection ?: return
        when (primaryCode) {
            Keyboard.KEYCODE_DELETE -> ic.deleteSurroundingText(1, 0)
            Keyboard.KEYCODE_DONE -> ic.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
            Keyboard.KEYCODE_SHIFT -> {
                // Toggle shift state
                isShifted = !isShifted
                keyboardView?.isShifted = isShifted
                keyboardView?.invalidateAllKeys()
            }
            else -> {
                var c = primaryCode.toChar()
                if (isShifted) {
                    c = c.uppercaseChar()
                }
                ic.commitText(c.toString(), 1)
                // One-shot shift: turn off after committing a character
                if (isShifted) {
                    isShifted = false
                    keyboardView?.isShifted = false
                    keyboardView?.invalidateAllKeys()
                }
            }
        }
    }

    override fun onPress(primaryCode: Int) {}
    override fun onRelease(primaryCode: Int) {}
    override fun onText(text: CharSequence?) {}

    override fun swipeLeft() {}
    override fun swipeRight() {}
    override fun swipeUp() {}
    override fun swipeDown() {}

}
