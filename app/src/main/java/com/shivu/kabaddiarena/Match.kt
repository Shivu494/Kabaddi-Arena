package com.shivu.kabaddiarena

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class Match(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val opponent: String,
    val points: Int,

    val raidPoints: Int,
    val tacklePoints: Int,

    val raidSuccess: Int,
    val tackleSuccess: Int,

    val date: String
)