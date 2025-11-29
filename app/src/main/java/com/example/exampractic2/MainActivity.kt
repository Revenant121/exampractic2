package com.example.exampractic2

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etN: EditText
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var tvStatus: TextView
    private lateinit var tvResult: TextView

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent ?: return

            val type = intent.getStringExtra(FactorialService.EXTRA_TYPE) ?: return
            val msg = intent.getStringExtra(FactorialService.EXTRA_MESSAGE) ?: ""

            when (type) {
                "progress" -> tvStatus.text = "Прогресс: $msg"
                "result" -> {
                    tvStatus.text = "Готово!"
                    tvResult.text = msg
                }
                "stopped" -> tvStatus.text = msg
                "error" -> tvStatus.text = "Ошибка: $msg"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etN = findViewById(R.id.etN)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        tvStatus = findViewById(R.id.tvStatus)
        tvResult = findViewById(R.id.tvResult)

        btnStart.setOnClickListener {
            val n = etN.text.toString().toIntOrNull()
            if (n == null || n < 1) {
                tvStatus.text = "Введите число > 0"
                return@setOnClickListener
            }

            val intent = Intent(this, FactorialService::class.java).apply {
                action = FactorialService.ACTION_START
                putExtra(FactorialService.EXTRA_N, n)
            }
            startService(intent)

            tvResult.text = ""
            tvStatus.text = "Запуск вычисления…"
        }

        btnStop.setOnClickListener {
            startService(
                Intent(this, FactorialService::class.java).apply {
                    action = FactorialService.ACTION_STOP
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(
            receiver,
            IntentFilter(FactorialService.BROADCAST_ACTION),
            Context.RECEIVER_EXPORTED
        )

    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(receiver)
    }
}