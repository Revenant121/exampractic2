package com.example.exampractic2

import android.app.Service
import android.content.Intent
import android.os.IBinder
import java.math.BigInteger

class FactorialService : Service() {

    companion object {
        const val ACTION_START = "com.example.exampractic2.action.START"
        const val ACTION_STOP = "com.example.exampractic2.action.STOP"
        const val EXTRA_N = "com.example.exampractic2.extra.N"

        const val BROADCAST_ACTION = "com.example.exampractic2.broadcast.FACTORIAL"
        const val EXTRA_TYPE = "type"
        const val EXTRA_MESSAGE = "message"
    }

    @Volatile
    private var isRunning = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent ?: return START_NOT_STICKY

        when (intent.action) {
            ACTION_START -> {
                val n = intent.getIntExtra(EXTRA_N, 1)
                startFactorial(n)
            }
            ACTION_STOP -> stopFactorial("Остановлено пользователем")
        }

        return START_STICKY
    }

    private fun startFactorial(n: Int) {
        if (isRunning) return
        isRunning = true

        Thread {
            try {
                var result = BigInteger.ONE

                for (i in 1..n) {
                    if (!isRunning) break

                    result = result.multiply(BigInteger.valueOf(i.toLong()))

                    sendBroadcast(
                        Intent(BROADCAST_ACTION).apply {
                            putExtra(EXTRA_TYPE, "progress")
                            putExtra(EXTRA_MESSAGE, "$i! = $result")
                        }
                    )

                    Thread.sleep(10)
                }

                if (isRunning) {
                    sendBroadcast(
                        Intent(BROADCAST_ACTION).apply {
                            putExtra(EXTRA_TYPE, "result")
                            putExtra(EXTRA_MESSAGE, result.toString())
                        }
                    )
                }

            } catch (e: Exception) {
                sendBroadcast(
                    Intent(BROADCAST_ACTION).apply {
                        putExtra(EXTRA_TYPE, "error")
                        putExtra(EXTRA_MESSAGE, e.message ?: "Ошибка")
                    }
                )
            } finally {
                isRunning = false
            }

        }.start()
    }

    private fun stopFactorial(msg: String) {
        isRunning = false
        sendBroadcast(
            Intent(BROADCAST_ACTION).apply {
                putExtra(EXTRA_TYPE, "stopped")
                putExtra(EXTRA_MESSAGE, msg)
            }
        )
    }
}
