
package com.onlyalert.safety

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.DKGRAY)
            setPadding(40, 80, 40, 40)
        }

        val title = TextView(this).apply {
            text = "ONLY ALERT"
            textSize = 28f
            setTextColor(Color.WHITE)
        }

        val status = TextView(this).apply {
            text = "App is working!"
            textSize = 18f
            setTextColor(Color.YELLOW)
        }

        val btn = Button(this).apply {
            text = "Test Alert"
            setOnClickListener {
                Toast.makeText(this@MainActivity, "Alert button works!", Toast.LENGTH_SHORT).show()
            }
        }

        root.addView(title)
        root.addView(status)
        root.addView(btn)

        setContentView(root)
    }
}
