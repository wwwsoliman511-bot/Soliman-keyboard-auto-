package com.example.autotypekeyboard

import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import kotlinx.coroutines.*

class AutoTypeKeyboardService : InputMethodService() {

    private var typingJob: Job? = null
    private var delayMillis: Long = 100L

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)
        
        val speedLabel = view.findViewById<TextView>(R.id.speedLabel)
        val speedSeekBar = view.findViewById<SeekBar>(R.id.speedSeekBar)
        val btnStart = view.findViewById<Button>(R.id.btnStart)
        val btnStop = view.findViewById<Button>(R.id.btnStop)

        speedSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                delayMillis = progress.coerceAtLeast(10).toLong()
                speedLabel.text = "السرعة: $delayMillis مللي ثانية لكل حرف"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnStart.setOnClickListener {
            startTypingFromClipboard()
        }

        btnStop.setOnClickListener {
            typingJob?.cancel()
        }

        return view
    }

    private fun startTypingFromClipboard() {
        typingJob?.cancel()
        
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val textToType = clipboard.primaryClip?.getItemAt(0)?.text?.toString() ?: return

        typingJob = CoroutineScope(Dispatchers.Main).launch {
            for (char in textToType) {
                currentInputConnection?.commitText(char.toString(), 1)
                delay(delayMillis)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        typingJob?.cancel()
    }
}
          
