package com.example.diceroller.navigation

sealed class Screens(val route: String) {
    object Roll : Screens("roll_screen/{result}")
    object DiceResult : Screens("result_screen/{result}")
    object Dice3 : Screens("dice3/{result}")
    object Dice5 : Screens("dice5/{result}")
    object Dice6 : Screens("dice6/{result}")
    object Dice4 : Screens("dice4")
    object BusinessCard: Screens("businesscard")
}