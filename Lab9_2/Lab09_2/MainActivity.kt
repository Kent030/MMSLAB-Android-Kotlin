package com.example.lab09_2

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    private lateinit var btnCalculate: Button
    private lateinit var edHeight: EditText
    private lateinit var edWeight: EditText
    private lateinit var edAge: EditText
    private lateinit var tvWeight: TextView
    private lateinit var tvFat: TextView
    private lateinit var tvBmi: TextView
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var llProgress: LinearLayout
    private lateinit var btnBoy: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnCalculate = findViewById(R.id.btnCalculate)
        edHeight = findViewById(R.id.edHeight)
        edWeight = findViewById(R.id.edWeight)
        edAge = findViewById(R.id.edAge)
        tvWeight = findViewById(R.id.tvWeight)
        tvFat = findViewById(R.id.tvFat)
        tvBmi = findViewById(R.id.tvBmi)
        tvProgress = findViewById(R.id.tvProgress)
        progressBar = findViewById(R.id.progressBar)
        llProgress = findViewById(R.id.llProgress)
        btnBoy = findViewById(R.id.btnBoy)

        btnCalculate.setOnClickListener {
            when {
                edHeight.length() < 1 -> showToast("請輸入身高")
                edWeight.length() < 1 -> showToast("請輸入體重")
                edAge.length() < 1 -> showToast("請輸入年齡")
                else -> runCoroutines()
            }
        }
    }

    private fun runCoroutines() {
        tvWeight.text = "標準體重\n無"
        tvFat.text = "體脂肪\n無"
        tvBmi.text = "BMI\n無"
        progressBar.progress = 0
        tvProgress.text = "0%"
        llProgress.visibility = View.VISIBLE
        btnCalculate.isEnabled = false

        lifecycleScope.launch(Dispatchers.Main) {
            for (progress in 1..100) {
                delay(50)
                progressBar.progress = progress
                tvProgress.text = "$progress%"
            }

            llProgress.visibility = View.GONE
            btnCalculate.isEnabled = true

            val height = edHeight.text.toString().toDouble()
            val weight = edWeight.text.toString().toDouble()
            val age = edAge.text.toString().toDouble()
            val bmi = weight / ((height / 100).pow(2))

            val (standWeight, bodyFat) = if (btnBoy.isChecked) {
                Pair((height - 80) * 0.7, 1.39 * bmi + 0.16 * age - 19.34)
            } else {
                Pair((height - 70) * 0.6, 1.39 * bmi + 0.16 * age - 9)
            }

            tvWeight.text = "標準體重\n${String.format("%.2f", standWeight)}"
            tvFat.text = "體脂肪\n${String.format("%.2f", bodyFat)}"
            tvBmi.text = "BMI\n${String.format("%.2f", bmi)}"
        }
    }

    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
