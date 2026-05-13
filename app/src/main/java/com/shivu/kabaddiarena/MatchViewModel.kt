package com.shivu.kabaddiarena

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class MatchViewModel : ViewModel() {

    var raid = mutableStateOf(0)
    var tackle = mutableStateOf(0)

    var raidAttempts = mutableStateOf(0)
    var tackleAttempts = mutableStateOf(0)

    var leftZone = mutableStateOf(0)
    var midZone = mutableStateOf(0)
    var rightZone = mutableStateOf(0)

    var tackleLeft = mutableStateOf(0)
    var tackleMid = mutableStateOf(0)
    var tackleRight = mutableStateOf(0)

    var selectedZone = mutableStateOf("MID")


    private val history = mutableListOf<Pair<String, String>>()


    fun addRaid() {
        val zone = selectedZone.value

        raid.value++
        raidAttempts.value++

        when (zone) {
            "LEFT" -> leftZone.value++
            "MID" -> midZone.value++
            "RIGHT" -> rightZone.value++
        }

        history.add("raid_success" to zone)
    }

    fun addFailedRaid() {
        raidAttempts.value++
        history.add("raid_fail" to selectedZone.value)
    }

    fun addTackle() {
        val zone = selectedZone.value

        tackle.value++
        tackleAttempts.value++

        when (zone) {
            "LEFT" -> tackleLeft.value++
            "MID" -> tackleMid.value++
            "RIGHT" -> tackleRight.value++
        }

        history.add("tackle_success" to zone)
    }

    fun addFailedTackle() {
        tackleAttempts.value++
        history.add("tackle_fail" to selectedZone.value)
    }

    fun undo() {
        if (history.isEmpty()) return

        val (action, zone) = history.removeAt(history.size - 1)

        when (action) {

            "raid_success" -> {
                if (raid.value > 0) raid.value--
                if (raidAttempts.value > 0) raidAttempts.value--

                when (zone) {
                    "LEFT" -> if (leftZone.value > 0) leftZone.value--
                    "MID" -> if (midZone.value > 0) midZone.value--
                    "RIGHT" -> if (rightZone.value > 0) rightZone.value--
                }
            }

            "raid_fail" -> {
                if (raidAttempts.value > 0) raidAttempts.value--
            }

            "tackle_success" -> {
                if (tackle.value > 0) tackle.value--
                if (tackleAttempts.value > 0) tackleAttempts.value--

                when (zone) {
                    "LEFT" -> if (tackleLeft.value > 0) tackleLeft.value--
                    "MID" -> if (tackleMid.value > 0) tackleMid.value--
                    "RIGHT" -> if (tackleRight.value > 0) tackleRight.value--
                }
            }

            "tackle_fail" -> {
                if (tackleAttempts.value > 0) tackleAttempts.value--
            }
        }
    }

    fun raidSuccess(): Int =
        if (raidAttempts.value == 0) 0
        else (raid.value * 100) / raidAttempts.value

    fun tackleSuccess(): Int =
        if (tackleAttempts.value == 0) 0
        else (tackle.value * 100) / tackleAttempts.value

    fun totalPoints(): Int = raid.value + tackle.value

    fun reset() {
        raid.value = 0
        tackle.value = 0
        raidAttempts.value = 0
        tackleAttempts.value = 0

        leftZone.value = 0
        midZone.value = 0
        rightZone.value = 0

        tackleLeft.value = 0
        tackleMid.value = 0
        tackleRight.value = 0

        selectedZone.value = "MID"

        history.clear()
    }
}