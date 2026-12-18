package com.example.lab04

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SecActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sec)

        val edDrink = findViewById<EditText>(R.id.edDrink)
        val rgSugar = findViewById<RadioGroup>(R.id.rgSugar)
        val rgIce = findViewById<RadioGroup>(R.id.rgIce)
        val btnSend = findViewById<Button>(R.id.btnSend)

        btnSend.setOnClickListener {
            val drinkName = edDrink.text.toString().trim()
            if (drinkName.isEmpty()) {
                Toast.makeText(this, "請輸入飲料名稱", Toast.LENGTH_SHORT).show()
            } else {
                val sugarText = findViewById<RadioButton>(rgSugar.checkedRadioButtonId).text.toString()
                val iceText = findViewById<RadioButton>(rgIce.checkedRadioButtonId).text.toString()

                val intent = Intent().apply {
                    putExtras(Bundle().apply {
                        putString("drink", drinkName)
                        putString("sugar", sugarText)
                        putString("ice", iceText)
                    })
                }
                setResult(Activity.RESULT_OK, intent)
                finish()
            }
        }
    }
}
