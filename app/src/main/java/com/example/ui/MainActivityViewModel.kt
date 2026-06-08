package com.example.ui

import android.app.Application
import android.content.ContentUris
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MediaDatabase
import com.example.data.MediaItem
import com.example.data.MediaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainActivityViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MediaRepository
    
    // UI flows
    val allMediaItems: StateFlow<List<MediaItem>>
    
    // Filter and search selectors
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedJutsuFilter = MutableStateFlow("Todos")
    val selectedJutsuFilter = _selectedJutsuFilter.asStateFlow()

    private val _selectedRankFilter = MutableStateFlow("Todos")
    val selectedRankFilter = _selectedRankFilter.asStateFlow()

    private val _onlyFavorites = MutableStateFlow(false)
    val onlyFavorites = _onlyFavorites.asStateFlow()

    // Thematic Chakra Pool (starts at 100%, regenerates or drains!)
    private val _chakraPool = MutableStateFlow(100)
    val chakraPool = _chakraPool.asStateFlow()
    
    // Filtered gallery items
    val filteredMediaItems: StateFlow<List<MediaItem>>

    // Current detail / viewer screen state
    private val _activeMediaItem = MutableStateFlow<MediaItem?>(null)
    val activeMediaItem = _activeMediaItem.asStateFlow()

    init {
        val mediaDao = MediaDatabase.getDatabase(application).mediaDao()
        repository = MediaRepository(mediaDao)
        
        // Seed default Naruto visuals on launch
        viewModelScope.launch {
            repository.seedDefaultDataIfEmpty()
        }

        allMediaItems = repository.allMediaItems
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Combine all criteria to filter the items reactively
        filteredMediaItems = combine(
            allMediaItems,
            _searchQuery,
            _selectedJutsuFilter,
            _selectedRankFilter,
            _onlyFavorites
        ) { list, query, jutsu, rank, fav ->
            list.filter { item ->
                val matchesQuery = item.title.contains(query, ignoreCase = true) ||
                        item.description.contains(query, ignoreCase = true) ||
                        item.location.contains(query, ignoreCase = true)
                val matchesJutsu = jutsu == "Todos" || item.jutsufilter.equals(jutsu, ignoreCase = true)
                val matchesRank = rank == "Todos" || item.ninjaRank.equals(rank, ignoreCase = true)
                val matchesFav = !fav || item.favorite
                
                matchesQuery && matchesJutsu && matchesRank && matchesFav
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setJutsuFilter(jutsu: String) {
        _selectedJutsuFilter.value = jutsu
    }

    fun setRankFilter(rank: String) {
        _selectedRankFilter.value = rank
    }

    fun toggleFavoritesFilter() {
        _onlyFavorites.value = !_onlyFavorites.value
    }

    fun setActiveMediaItem(item: MediaItem?) {
        _activeMediaItem.value = item
    }

    // Spend chakra to execute jutsus
    fun useChakra(amount: Int): Boolean {
        return if (_chakraPool.value >= amount) {
            _chakraPool.value -= amount
            true
        } else {
            false
        }
    }

    // Concentrate chakra (training)
    fun chargeChakra() {
        _chakraPool.value = (_chakraPool.value + 35).coerceAtMost(100)
    }

    // Save item
    fun addMediaItem(
        title: String,
        description: String,
        uri: String,
        isVideo: Boolean,
        location: String,
        rank: String,
        jutsu: String,
        cost: Int
    ) {
        viewModelScope.launch {
            val newItem = MediaItem(
                title = title.ifBlank { "Misión Ninja Desconocida" },
                description = description.ifBlank { "Registro archivado de operaciones Shinobi de la Hoja." },
                mediaUri = uri,
                isVideo = isVideo,
                jutsufilter = jutsu,
                location = location.ifBlank { "Aldea de la Hoja" },
                ninjaRank = rank,
                chakraCost = cost,
                timestamp = System.currentTimeMillis()
            )
            repository.insert(newItem)
        }
    }

    // Update existing item (e.g. applying a jutsu or editing metadata)
    fun updateMediaItem(item: MediaItem) {
        viewModelScope.launch {
            if (item.id < 0) {
                _activeMediaItem.value = item
            } else {
                repository.update(item)
                // Update active detail item if it corresponds to the edited one
                if (_activeMediaItem.value?.id == item.id) {
                    _activeMediaItem.value = item
                }
            }
        }
    }

    // Save temporary phone photo to the database permanently with chosen jutsus
    fun saveTemporaryMediaItem(item: MediaItem) {
        viewModelScope.launch {
            val permanentItem = item.copy(id = 0)
            repository.insert(permanentItem)
            _activeMediaItem.value = null
        }
    }

    // Toggle favorite
    fun toggleFavorite(item: MediaItem) {
        viewModelScope.launch {
            val updated = item.copy(favorite = !item.favorite)
            repository.update(updated)
            if (_activeMediaItem.value?.id == item.id) {
                _activeMediaItem.value = updated
            }
        }
    }

    // Apply a Jutsu filter to current active item with animations
    fun applyJutsuToActive(jutsuName: String, chakraCost: Int): Boolean {
        val activeItem = _activeMediaItem.value ?: return false
        if (useChakra(chakraCost)) {
            val updated = activeItem.copy(
                jutsufilter = jutsuName,
                chakraCost = activeItem.chakraCost + chakraCost
            )
            updateMediaItem(updated)
            return true
        }
        return false
    }

    // Delete item
    fun deleteMediaItem(item: MediaItem) {
        viewModelScope.launch {
            repository.delete(item)
            if (_activeMediaItem.value?.id == item.id) {
                _activeMediaItem.value = null
            }
        }
    }

    // Local device media query state and logic
    private val _localDeviceMedia = MutableStateFlow<List<DeviceMedia>>(emptyList())
    val localDeviceMedia = _localDeviceMedia.asStateFlow()

    fun loadLocalDevicePhotos() {
        viewModelScope.launch {
            try {
                val list = mutableListOf<DeviceMedia>()
                val context = getApplication<Application>().applicationContext
                val projection = arrayOf(
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.MIME_TYPE,
                    MediaStore.Images.Media.DATE_ADDED
                )
                
                val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
                
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    null,
                    null,
                    sortOrder
                )?.use { cursor ->
                    val idColumn = cursor.getColumnIndex(MediaStore.Images.Media._ID)
                    val nameColumn = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                    val mimeColumn = cursor.getColumnIndex(MediaStore.Images.Media.MIME_TYPE)
                    val dateColumn = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                    
                    while (cursor.moveToNext()) {
                        val id = if (idColumn != -1) cursor.getLong(idColumn) else -1L
                        if (id == -1L) continue
                        val name = if (nameColumn != -1) cursor.getString(nameColumn) else null
                        val mime = if (mimeColumn != -1) cursor.getString(mimeColumn) else null
                        val date = if (dateColumn != -1) cursor.getLong(dateColumn) else 0L
                        
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            id
                        ).toString()
                        
                        list.add(
                            DeviceMedia(
                                id = id,
                                uriString = contentUri,
                                title = name ?: "Foto del dispositivo",
                                mimeType = mime ?: "image/*",
                                isVideo = false,
                                dateAdded = date
                            )
                        )
                    }
                }
                
                try {
                    val videoProjection = arrayOf(
                        MediaStore.Video.Media._ID,
                        MediaStore.Video.Media.DISPLAY_NAME,
                        MediaStore.Video.Media.MIME_TYPE,
                        MediaStore.Video.Media.DATE_ADDED
                    )
                    context.contentResolver.query(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        videoProjection,
                        null,
                        null,
                        "${MediaStore.Video.Media.DATE_ADDED} DESC"
                    )?.use { cursor ->
                        val idColumn = cursor.getColumnIndex(MediaStore.Video.Media._ID)
                        val nameColumn = cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
                        val mimeColumn = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE)
                        val dateColumn = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
                        
                        while (cursor.moveToNext()) {
                            val id = if (idColumn != -1) cursor.getLong(idColumn) else -1L
                            if (id == -1L) continue
                            val name = if (nameColumn != -1) cursor.getString(nameColumn) ?: "Video" else "Video"
                            val mime = if (mimeColumn != -1) cursor.getString(mimeColumn) ?: "video/*" else "video/*"
                            val date = if (dateColumn != -1) cursor.getLong(dateColumn) else 0L
                            
                            val contentUri = ContentUris.withAppendedId(
                                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                                id
                            ).toString()
                            
                            list.add(
                                DeviceMedia(
                                    id = id,
                                    uriString = contentUri,
                                    title = name,
                                    mimeType = mime,
                                    isVideo = true,
                                    dateAdded = date
                                )
                            )
                        }
                    }
                } catch (videoEx: Exception) {
                    Log.e("MainActivityViewModel", "Incapaz de leer videos: ${videoEx.message}")
                }

                list.sortByDescending { it.dateAdded }
                _localDeviceMedia.value = list
                Log.d("MainActivityViewModel", "Cargadas ${list.size} fotos del dispositivo.")
            } catch (e: Exception) {
                Log.e("MainActivityViewModel", "Error al leer MediaStore", e)
            }
        }
    }
}

data class DeviceMedia(
    val id: Long,
    val uriString: String,
    val title: String,
    val mimeType: String,
    val isVideo: Boolean,
    val dateAdded: Long
)
