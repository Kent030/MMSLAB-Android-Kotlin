package com.example.lab13

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvMsg: TextView
    private var isReceiverRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            tvMsg.text = intent.getStringExtra(MyService.EXTRA_MSG).orEmpty()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 在 onCreate 快取元件參照，避免每次 onReceive 重複呼叫 findViewById
        tvMsg = findViewById(R.id.tvMsg)

        findViewById<Button>(R.id.btnMusic).setOnClickListener {
            register(MyService.CHANNEL_MUSIC)
        }
        findViewById<Button>(R.id.btnNew).setOnClickListener {
            register(MyService.CHANNEL_NEWS)
        }
        findViewById<Button>(R.id.btnSport).setOnClickListener {
            register(MyService.CHANNEL_SPORT)
        }
    }

    override fun onDestroy() {
        safeUnregisterReceiver()
        super.onDestroy()
    }

    private fun register(channel: String) {
        // 先解除先前的註冊，避免切換頻道時重複註冊造成監聽器疊加
        safeUnregisterReceiver()

        val intentFilter = IntentFilter(channel)
        ContextCompat.registerReceiver(
            this,
            receiver,
            intentFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isReceiverRegistered = true

        val serviceIntent = Intent(this, MyService::class.java).apply {
            putExtra(MyService.EXTRA_CHANNEL, channel)
        }
        startService(serviceIntent)
    }

    private fun safeUnregisterReceiver() {
        if (isReceiverRegistered) {
            unregisterReceiver(receiver)
            isReceiverRegistered = false
        }
    }
}
