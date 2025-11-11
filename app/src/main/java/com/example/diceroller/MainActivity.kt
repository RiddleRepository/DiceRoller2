package com.example.diceroller

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var diceImage1: ImageView
    private lateinit var diceImage2: ImageView
    private lateinit var diceImage3: ImageView
    private lateinit var diceImage4: ImageView
    private lateinit var diceImage5: ImageView
    private lateinit var rollInfoText: TextView
    private lateinit var rollButton: Button

    private val diceValues = IntArray(5) { 1 }
    private val diceHeld = BooleanArray(5) { false }

    // rolls already used this turn (0–3)
    private var rollCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rollButton = findViewById(R.id.roll_button)
        rollInfoText = findViewById(R.id.roll_info_text)

        diceImage1 = findViewById(R.id.dice_image_1)
        diceImage2 = findViewById(R.id.dice_image_2)
        diceImage3 = findViewById(R.id.dice_image_3)
        diceImage4 = findViewById(R.id.dice_image_4)
        diceImage5 = findViewById(R.id.dice_image_5)

        val diceViews = listOf(diceImage1, diceImage2, diceImage3, diceImage4, diceImage5)

        // tap die to hold/unhold – but NOT allowed on roll 0
        diceViews.forEachIndexed { index, imageView ->
            imageView.setOnClickListener {
                if (rollCount == 0) {
                    // can't hold on roll 0
                    return@setOnClickListener
                }
                diceHeld[index] = !diceHeld[index]
                updateDiceImage(imageView, diceValues[index], diceHeld[index])
            }
        }

        rollButton.setOnClickListener {
            handleRollClick()
        }

        // start at 0 of 3
        startNewTurn()
    }

    private fun handleRollClick() {
        // If 3 rolls already used, this click ONLY resets and does not roll
        if (rollCount >= 3) {
            startNewTurn()
            return
        }

        // Normal roll
        rollDice()
        rollCount++
        updateRollInfo()
    }

    private fun startNewTurn() {
        rollCount = 0
        for (i in diceHeld.indices) {
            diceHeld[i] = false
            diceValues[i] = rollSingleDie()
        }

        val diceViews = listOf(diceImage1, diceImage2, diceImage3, diceImage4, diceImage5)
        diceViews.forEachIndexed { index, imageView ->
            updateDiceImage(imageView, diceValues[index], diceHeld[index])
        }

        updateRollInfo()  // shows "Rolls this turn: 0 of 3"
    }

    private fun rollDice() {
        val diceViews = listOf(diceImage1, diceImage2, diceImage3, diceImage4, diceImage5)

        diceViews.forEachIndexed { index, imageView ->
            if (!diceHeld[index]) {
                diceValues[index] = rollSingleDie()
            }
            updateDiceImage(imageView, diceValues[index], diceHeld[index])
        }
    }

    private fun rollSingleDie(): Int =
        Random.nextInt(from = 1, until = 7)

    private fun updateDiceImage(imageView: ImageView, value: Int, isHeld: Boolean) {
        val drawableRes = when (value) {
            1 -> R.drawable.dice_1
            2 -> R.drawable.dice_2
            3 -> R.drawable.dice_3
            4 -> R.drawable.dice_4
            5 -> R.drawable.dice_5
            else -> R.drawable.dice_6
        }

        imageView.setImageResource(drawableRes)
        imageView.contentDescription = value.toString()
        imageView.alpha = if (isHeld) 0.5f else 1.0f
    }

    private fun updateRollInfo() {
        rollInfoText.text =
            "Tap dice to hold/unhold after the first roll.\n" +
                    "Rolls this turn: $rollCount of 3.\n" +
                    "After 3 rolls, the next press starts a new turn."
    }
}
