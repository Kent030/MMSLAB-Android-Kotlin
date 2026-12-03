package com.example.lab13

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class MyService : Service() {

    companion object {
        const val CHANNEL_MUSIC = "music"
        const val CHANNEL_NEWS = "new"
        const val CHANNEL_SPORT = "sport"
        const val EXTRA_CHANNEL = "channel"
        const val EXTRA_MSG = "msg"
        private const val DELAY_MILLIS = 3000L
    }

    private val handler = Handler(Looper.getMainLooper())
    private var delayedTask: Runnable? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channel = intent?.getStringExtra(EXTRA_CHANNEL).orEmpty()

        // 切換頻道前，先取消尚未執行的延遲廣播，避免舊頻道訊息覆蓋新頻道
        delayedTask?.let { handler.removeCallbacks(it) }

        val welcomeMsg = when (channel) {
            CHANNEL_MUSIC -> "歡迎來到音樂頻道"
            CHANNEL_NEWS -> "歡迎來到新聞頻道"
            CHANNEL_SPORT -> "歡迎來到體育頻道"
            else -> "頻道錯誤"
        }
        sendChannelBroadcast(channel, welcomeMsg)

        val nextMsg = when (channel) {
            CHANNEL_MUSIC -> "即將播放本月TOP10音樂"
            CHANNEL_NEWS -> "即將為您提供獨家新聞"
            CHANNEL_SPORT -> "即將播報本週NBA賽事"
            else -> "頻道錯誤"
        }

        delayedTask = Runnable {
            sendChannelBroadcast(channel, nextMsg)
        }.also {
            handler.postDelayed(it, DELAY_MILLIS)
        }

        // 改用 START_NOT_STICKY，避免系統異常重啟時因 intent 為 null 導致頻道錯誤
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        delayedTask?.let { handler.removeCallbacks(it) }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun sendChannelBroadcast(targetChannel: String, msg: String) {
        val intent = Intent(targetChannel).apply {
            setPackage(packageName) // 限制廣播僅在本 App 內部傳遞，提升安全性
            putExtra(EXTRA_MSG, msg)
        }
        sendBroadcast(intent)
    }
}
