package com.example.tictactoe

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var btnFriend: Button
    private lateinit var btnComputer: Button
    private lateinit var btnExit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        btnFriend = findViewById(R.id.btnFriend)
        btnComputer = findViewById(R.id.btnComputer)
        btnExit = findViewById(R.id.btnExit)

        btnFriend.setOnClickListener {

            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("MODE", "FRIEND")
            startActivity(intent)

        }

        btnComputer.setOnClickListener {

            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("MODE", "AI")
            startActivity(intent)

        }

        btnExit.setOnClickListener {

            finishAffinity()

        }

    }
}