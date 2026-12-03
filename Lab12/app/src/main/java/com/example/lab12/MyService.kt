package com.example.lab12

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class MyService : Service() {

    companion object {
        private const val DELAY_MILLIS = 3000L
    }

    private val handler = Handler(Looper.getMainLooper())
    private val launchActivityRunnable = Runnable {
        val intent = Intent(this, SecActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
        // 任務執行完畢後主動結束 Service，釋放系統資源
        stopSelf()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 先清除舊排程再重新計時，避免重複觸發
        handler.removeCallbacks(launchActivityRunnable)
        handler.postDelayed(launchActivityRunnable, DELAY_MILLIS)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        // Service 銷毀時移除尚未執行的任務，防止記憶體洩漏
        handler.removeCallbacks(launchActivityRunnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
