package com.example.neo64

import android.inputmethodservice.Keyboard
import android.inputmethodservice.KeyboardView
import android.view.View

class MyInputMethodService {    private lateinit var keyboardView: KeyboardView
    private lateinit var qwertyKeyboard: Keyboard
    private lateinit var hangulKeyboard: Keyboard
    private val hangulAutomata = HangulAutomata()
    private var isHangulMode = true    override fun onCreateInputView(): View {
        keyboardView = layoutInflater.inflate(R.layout.keyboard_view, null) as KeyboardView
        qwertyKeyboard = Keyboard(this, R.xml.keys_layout)
        hangulKeyboard = Keyboard(this, R.xml.hangul_layout)
        keyboardView.keyboard = hangulKeyboard
        keyboardView.setOnKeyboardActionListener(this)
        return keyboardView
    }

    override fun onKey(primaryCode: Int, keyCodes: IntArray?) {
        val ic = currentInputConnection ?: return

        when (primaryCode) {
            Keyboard.KEYCODE_DELETE -> {
                if (isHangulMode) {
                    val composingText = hangulAutomata.delete()
                    if (composingText.isEmpty()) {
                        ic.deleteSurroundingText(1, 0)
                    } else {
                        ic.setComposingText(composingText, 1)
                    }
                } else {
                    ic.deleteSurroundingText(1, 0)
                }
            }
            Keyboard.KEYCODE_SHIFT -> {
                keyboardView.keyboard.isShifted = !keyboardView.keyboard.isShifted
                keyboardView.invalidateAllKeys()
            }
            -11 -> { // 된소리 키
                if (isHangulMode) {
                    val composingText = hangulAutomata.makeDoubleConsonant()
                    ic.setComposingText(composingText, 1)
                }
            }
            Keyboard.KEYCODE_DONE -> ic.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
            Keyboard.KEYCODE_MODE_CHANGE -> {
                isHangulMode = !isHangulMode
                keyboardView.keyboard = if (isHangulMode) hangulKeyboard else qwertyKeyboard
                hangulAutomata.clear()
            }
            else -> {
                if (isHangulMode) {
                    val composingText = hangulAutomata.commit(primaryCode.toChar())
                    ic.setComposingText(composingText, 1)
                } else {
                    var code = primaryCode.toChar()
                    if (Character.isLetter(code) && keyboardView.keyboard.isShifted) {
                        code = Character.toUpperCase(code)
                    }
                    ic.commitText(code.toString(), 1)
                }
            }
        }
    }

    override fun onPress(primaryCode: Int) {}

    override fun onRelease(primaryCode: Int) {}

    override fun onText(text: CharSequence?) {}

    override fun swipeLeft() {}

    override fun swipeRight() {}

    override fun swipeDown() {}

    override fun swipeUp() {}
}