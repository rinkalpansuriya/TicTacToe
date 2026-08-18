package com.example.tictactoe

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.app.AlertDialog
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.view.animation.AnimationUtils
import android.os.Handler
//import android.os.
import android.os.Looper
import androidx.appcompat.app.AppCompatDelegate
import android.content.SharedPreferences
import android.media.MediaPlayer


class MainActivity : AppCompatActivity() {
    private lateinit var cells: Array<ImageView>
    private lateinit var txtTurn: TextView
    private lateinit var btnRestart: Button

    private lateinit var txtXScore: TextView
    private lateinit var txtOScore: TextView
    private lateinit var txtDraw: TextView
    private lateinit var btnHome: Button
    private lateinit var btnTheme: Button
    private lateinit var clickSound: MediaPlayer
    private lateinit var winSound: MediaPlayer
    private lateinit var drawSound: MediaPlayer
    private lateinit var preferences: SharedPreferences
    private var isComputerMode = false

    private var xScore = 0
    private var oScore = 0
    private var drawScore = 0

    private var currentPlayer = "X"
    private var gameOver = false
    private val board = Array(9) { "" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        clickSound = MediaPlayer.create(this, R.raw.click)
        winSound = MediaPlayer.create(this, R.raw.win)
        drawSound = MediaPlayer.create(this, R.raw.draw)

        preferences = getSharedPreferences("ScoreData", MODE_PRIVATE)

        xScore = preferences.getInt("xScore", 0)
        oScore = preferences.getInt("oScore", 0)
        drawScore = preferences.getInt("drawScore", 0)

        txtXScore = findViewById(R.id.txtXScore)
        txtOScore = findViewById(R.id.txtOScore)
        txtDraw = findViewById(R.id.txtDraw)

        txtXScore.text = "X : $xScore"
        txtOScore.text = "O : $oScore"
        txtDraw.text = "Draw : $drawScore"
        isComputerMode = intent.getStringExtra("MODE") == "AI"

        txtTurn = findViewById(R.id.txtTurn)
        btnRestart = findViewById(R.id.btnRestart)
        btnHome = findViewById(R.id.btnHome)
        btnTheme = findViewById(R.id.btnTheme)
        cells = arrayOf(
            findViewById(R.id.cell0),
            findViewById(R.id.cell1),
            findViewById(R.id.cell2),
            findViewById(R.id.cell3),
            findViewById(R.id.cell4),
            findViewById(R.id.cell5),
            findViewById(R.id.cell6),
            findViewById(R.id.cell7),
            findViewById(R.id.cell8)
        )

        for (i in cells.indices) {

            cells[i].setOnClickListener {

                if (board[i].isNotEmpty() || gameOver) return@setOnClickListener

                board[i] = currentPlayer

                if (currentPlayer == "X") {
                    cells[i].setImageResource(R.drawable.x)
                } else {
                    cells[i].setImageResource(R.drawable.o)
                }

                val animation = AnimationUtils.loadAnimation(this, R.anim.pop)
                cells[i].startAnimation(animation)
                try {
                    if (clickSound.isPlaying) {
                        clickSound.seekTo(0)
                    } else {
                        clickSound.start()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                if (checkWinner()) {

                    gameOver = true

                    if (currentPlayer == "X") {
                        xScore++
                        txtXScore.text = "X : $xScore"
                        saveScore()
                    } else {
                        oScore++
                        txtOScore.text = "O : $oScore"
                        saveScore()
                    }

                    txtTurn.text = "Winner : $currentPlayer"

                    try {
                        if (winSound.isPlaying) {
                            winSound.seekTo(0)
                        } else {
                            winSound.start()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    showWinnerDialog(currentPlayer)


                    return@setOnClickListener
                }

                if (board.all { it.isNotEmpty() }) {

                    gameOver = true

                    drawScore++
                    txtDraw.text = "Draw : $drawScore"
                    saveScore()

                    txtTurn.text = "Draw Match"

                    try {
                        if (drawSound.isPlaying) {
                            drawSound.seekTo(0)
                        } else {
                            drawSound.start()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    Toast.makeText(
                        this,
                        "Match Draw",
                        Toast.LENGTH_LONG
                    ).show()

                    return@setOnClickListener
                }

                if (isComputerMode && currentPlayer == "X") {



                    Toast.makeText(this, "AI MODE ON", Toast.LENGTH_SHORT).show()

                    currentPlayer = "O"
                    txtTurn.text = "Computer Turn"

                    Handler(Looper.getMainLooper()).postDelayed({

                        computerMove()

                    }, 500)

                } else if (!isComputerMode) {

                    currentPlayer = if (currentPlayer == "X") "O" else "X"

                    txtTurn.text = "Player $currentPlayer Turn"
                }
            }
        }

        btnRestart.setOnClickListener {

            resetBoard()

        }
        btnHome.setOnClickListener {
            finish()
        }
        btnTheme.setOnClickListener {

            if (AppCompatDelegate.getDefaultNightMode() ==
                AppCompatDelegate.MODE_NIGHT_YES) {

                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )

                btnTheme.text = "🌙 Dark Mode"

            } else {

                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )

                btnTheme.text = "☀ Light Mode"
            }
        }
        if (AppCompatDelegate.getDefaultNightMode() ==
            AppCompatDelegate.MODE_NIGHT_YES) {

            btnTheme.text = "☀ Light Mode"

        } else {

            btnTheme.text = "🌙 Dark Mode"
        }

    }


    private fun checkWinner(): Boolean {

        val win = arrayOf(

            intArrayOf(0, 1, 2),
            intArrayOf(3, 4, 5),
            intArrayOf(6, 7, 8),

            intArrayOf(0, 3, 6),
            intArrayOf(1, 4, 7),
            intArrayOf(2, 5, 8),

            intArrayOf(0, 4, 8),
            intArrayOf(2, 4, 6)

        )

        for (w in win) {

            if (
                board[w[0]].isNotEmpty() &&
                board[w[0]] == board[w[1]] &&
                board[w[1]] == board[w[2]]
            ) {

                highlightWinner(w)

                return true
            }
        }

        return false
    }
    private fun showWinnerDialog(winner: String) {

        val view = LayoutInflater.from(this)
            .inflate(R.layout.dialog_winner, null)

        val txtWinner = view.findViewById<TextView>(R.id.txtWinner)
        val btnPlayAgain = view.findViewById<Button>(R.id.btnPlayAgain)

        txtWinner.text = "🎉 Player $winner Wins!"

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .create()

        btnPlayAgain.setOnClickListener {

            dialog.dismiss()

            resetBoard()

        }

        dialog.show()
    }
    private fun highlightWinner(w: IntArray) {

        val anim = AnimationUtils.loadAnimation(this, R.anim.winner_glow)

        for (i in w) {

            cells[i].setBackgroundResource(R.drawable.winner_bg)

            cells[i].startAnimation(anim)
        }
    }
    private fun checkWinnerWithoutUI(): Boolean {

        val win = arrayOf(

            intArrayOf(0,1,2),
            intArrayOf(3,4,5),
            intArrayOf(6,7,8),

            intArrayOf(0,3,6),
            intArrayOf(1,4,7),
            intArrayOf(2,5,8),

            intArrayOf(0,4,8),
            intArrayOf(2,4,6)

        )

        for (w in win) {

            if (
                board[w[0]].isNotEmpty() &&
                board[w[0]] == board[w[1]] &&
                board[w[1]] == board[w[2]]
            ) {
                return true
            }
        }

        return false
    }
    private fun computerMove() {


        if (!isComputerMode || gameOver) return

        val empty = mutableListOf<Int>()

        for (i in board.indices) {
            if (board[i].isEmpty()) {
                empty.add(i)
            }
        }

        if (empty.isEmpty()) return

        val move = findBestMove(empty)

        board[move] = "O"

        cells[move].setImageResource(R.drawable.o)

        val animation = AnimationUtils.loadAnimation(this, R.anim.pop)
        cells[move].startAnimation(animation)
        try {
            if (clickSound.isPlaying) {
                clickSound.seekTo(0)
            } else {
                clickSound.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (checkWinner()) {

            gameOver = true

            oScore++
            txtOScore.text = "O : $oScore"
            saveScore()

            txtTurn.text = "Computer Wins"

            try {
                if (winSound.isPlaying) {
                    winSound.seekTo(0)
                } else {
                    winSound.start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            showWinnerDialog("Computer")

            return
        }

        if (board.all { it.isNotEmpty() }) {

            gameOver = true

            drawScore++
            txtDraw.text = "Draw : $drawScore"
            saveScore()


            try {
                if (drawSound.isPlaying) {
                    drawSound.seekTo(0)
                } else {
                    drawSound.start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            Toast.makeText(this, "Match Draw", Toast.LENGTH_SHORT).show()

            return
        }

        currentPlayer = "X"

        txtTurn.text = "Player X Turn"
    }
    private fun findBestMove(empty: MutableList<Int>): Int {

        // 1. Computer winning move
        for (i in empty) {

            board[i] = "O"

            if (checkWinnerWithoutUI()) {
                board[i] = ""
                return i
            }

            board[i] = ""
        }

        // 2. Block player winning move
        for (i in empty) {

            board[i] = "X"

            if (checkWinnerWithoutUI()) {
                board[i] = ""
                return i
            }

            board[i] = ""
        }

        // 3. Otherwise random
        return empty.random()
    }
    private fun saveScore() {

        val editor = preferences.edit()

        editor.putInt("xScore", xScore)
        editor.putInt("oScore", oScore)
        editor.putInt("drawScore", drawScore)

        editor.apply()
    }
    override fun onDestroy() {
        super.onDestroy()

        if (::clickSound.isInitialized) {
            clickSound.release()
        }

        if (::winSound.isInitialized) {
            winSound.release()
        }

        if (::drawSound.isInitialized) {
            drawSound.release()
        }
    }
    private fun resetBoard() {

        for (i in board.indices) {

            board[i] = ""

            cells[i].setImageDrawable(null)
            cells[i].clearColorFilter()

            // Winner ka green color remove karo
            cells[i].setBackgroundResource(android.R.color.transparent)
        }

        currentPlayer = "X"
        gameOver = false

        txtTurn.text = "Player X Turn"
    }
}