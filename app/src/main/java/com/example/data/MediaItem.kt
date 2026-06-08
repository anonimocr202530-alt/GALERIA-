package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val mediaUri: String,               // drawable resource name or local device file URI
    val isVideo: Boolean = false,
    val jutsufilter: String = "None",    // Applied Jutsu filter ("None", "Sharingan", "Rasengan", "Byakugan", "Katon", "Mokuton", "KageBunshin")
    val location: String = "Aldea de la Hoja",
    val ninjaRank: String = "B-Rank",   // "D-Rank", "C-Rank", "B-Rank", "A-Rank", "S-Rank"
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,       // 0 for photos
    val chakraCost: Int = 50,           // Visual thematic chakra cost (e.g. 50, 100, 150)
    val favorite: Boolean = false
)
