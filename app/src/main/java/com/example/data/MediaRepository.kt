package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MediaRepository(private val mediaDao: MediaDao) {
    val allMediaItems: Flow<List<MediaItem>> = mediaDao.getAllMediaItems()

    suspend fun insert(mediaItem: MediaItem) {
        mediaDao.insertMediaItem(mediaItem)
    }

    suspend fun update(mediaItem: MediaItem) {
        mediaDao.updateMediaItem(mediaItem)
    }

    suspend fun delete(mediaItem: MediaItem) {
        mediaDao.deleteMediaItem(mediaItem)
    }

    suspend fun getById(id: Int): MediaItem? {
        return mediaDao.getMediaItemById(id)
    }

    suspend fun seedDefaultDataIfEmpty() {
        // Run a simple check (e.g., if there are no items in the flow)
        val currentList = allMediaItems.first()
        if (currentList.isEmpty()) {
            val defaultItems = listOf(
                MediaItem(
                    title = "Monumento de los Hokages",
                    description = "El majestuoso monumento esculpido en roca de la Aldea de la Hoja, capturando los rostros de los legendarios líderes ninja.",
                    mediaUri = "img_konoha_village",
                    isVideo = false,
                    jutsufilter = "None",
                    location = "Monumento Hokage",
                    ninjaRank = "S-Rank",
                    chakraCost = 200,
                    favorite = true
                ),
                MediaItem(
                    title = "Ramen Ichiraku",
                    description = "El rincón gastronómico más famoso de Konoha, donde Naruto recarga su chakra con el delicioso ramen de miso de Teuchi.",
                    mediaUri = "img_ichiraku_ramen",
                    isVideo = false,
                    jutsufilter = "None",
                    location = "Calle Principal de Konoha",
                    ninjaRank = "D-Rank",
                    chakraCost = 15,
                    favorite = false
                ),
                MediaItem(
                    title = "Campo de Entrenamiento Secreto",
                    description = "Troncos de madera desgastados donde los jóvenes ninjas practican lanzamientos de kunai, shurikens y ninjutsu elemental.",
                    mediaUri = "img_training_ground",
                    isVideo = false,
                    jutsufilter = "None",
                    location = "Campo de Entrenamiento 3",
                    ninjaRank = "C-Rank",
                    chakraCost = 60,
                    favorite = false
                ),
                MediaItem(
                    title = "El Valle del Fin",
                    description = "Lugar histórico de batallas legendarias entre el Clan Uchiha y el Clan Senju, coronado por colosales estatuas.",
                    mediaUri = "img_valley_of_end",
                    isVideo = false,
                    jutsufilter = "None",
                    location = "Frontera de la Hoja",
                    ninjaRank = "S-Rank",
                    chakraCost = 300,
                    favorite = true
                )
            )
            for (item in defaultItems) {
                mediaDao.insertMediaItem(item)
            }
        }
    }
}
