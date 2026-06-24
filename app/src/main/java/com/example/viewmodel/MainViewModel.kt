package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AiState {
    object Idle : AiState
    object Loading : AiState
    data class Success(val data: SensitivityRecommendation) : AiState
    data class Error(val message: String) : AiState
}

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
        }
    }

    // --- Data Flows ---
    val allPlayers: StateFlow<List<ProPlayer>> = repository.allPlayers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHuds: StateFlow<List<HudConfig>> = repository.allHuds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityPosts: StateFlow<List<CommunityPost>> = repository.allPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritePlayers: StateFlow<List<ProPlayer>> = repository.favoritePlayers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteHuds: StateFlow<List<HudConfig>> = repository.favoriteHuds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ContentReport>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Selected Detail States ---
    private val _selectedType = MutableStateFlow<String?>(null) // "PLAYER", "HUD", "COMMUNITY"
    val selectedType: StateFlow<String?> = _selectedType.asStateFlow()

    private val _selectedId = MutableStateFlow<Int?>(null)
    val selectedId: StateFlow<Int?> = _selectedId.asStateFlow()

    val activeComments: StateFlow<List<Comment>> = combine(_selectedType, _selectedId) { type, id ->
        if (type != null && id != null) {
            repository.getComments(type, id)
        } else {
            flowOf(emptyList())
        }
    }.flatMapLatest { it }
     .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Recommendation State ---
    private val _aiState = MutableStateFlow<AiState>(AiState.Idle)
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    // --- Notification Toggles ---
    private val _notifyTrending = MutableStateFlow(true)
    val notifyTrending = _notifyTrending.asStateFlow()

    private val _notifyDaily = MutableStateFlow(false)
    val notifyDaily = _notifyDaily.asStateFlow()

    private val _inAppNotifications = MutableStateFlow<List<String>>(
        listOf(
            "🔥 Atheer FF just updated their Sniper custom HUD layout code!",
            "⚡ Recommended DPI values updated for low-end device chipsets.",
            "🏆 Garena Pro League Tournament settings are now available."
        )
    )
    val inAppNotifications = _inAppNotifications.asStateFlow()

    // --- User Profile Details ---
    private val _userName = MutableStateFlow("GamingPro_99")
    val userName = _userName.asStateFlow()

    private val _userDevice = MutableStateFlow("Galaxy S23")
    val userDevice = _userDevice.asStateFlow()

    private val _userRam = MutableStateFlow("8")
    val userRam = _userRam.asStateFlow()

    private val _userPlayStyle = MutableStateFlow("Rush")
    val userPlayStyle = _userPlayStyle.asStateFlow()

    // --- Admin Authentication ---
    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated = _isAdminAuthenticated.asStateFlow()

    fun authenticateAdmin(password: String): Boolean {
        return if (password == "admin123") {
            _isAdminAuthenticated.value = true
            true
        } else {
            false
        }
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
    }

    // --- Actions ---

    fun selectItem(type: String?, id: Int?) {
        _selectedType.value = type
        _selectedId.value = id
    }

    fun togglePlayerFavorite(player: ProPlayer) {
        viewModelScope.launch {
            repository.updatePlayer(player.copy(isFavorite = !player.isFavorite))
        }
    }

    fun toggleHudFavorite(hud: HudConfig) {
        viewModelScope.launch {
            repository.updateHud(hud.copy(isFavorite = !hud.isFavorite))
        }
    }

    fun likePlayer(player: ProPlayer) {
        viewModelScope.launch {
            repository.updatePlayer(player.copy(likes = player.likes + 1))
        }
    }

    fun likeHud(hud: HudConfig) {
        viewModelScope.launch {
            repository.updateHud(hud.copy(likes = hud.likes + 1))
        }
    }

    fun likePost(post: CommunityPost) {
        viewModelScope.launch {
            repository.updateCommunityPost(
                post.copy(
                    likes = if (post.isLiked) post.likes - 1 else post.likes + 1,
                    isLiked = !post.isLiked
                )
            )
        }
    }

    fun addComment(type: String, targetId: Int, author: String, content: String) {
        viewModelScope.launch {
            repository.insertComment(
                Comment(
                    targetType = type,
                    targetId = targetId,
                    author = author,
                    content = content
                )
            )
            // Increment comment count inside parent entities
            if (type == "PLAYER") {
                val player = allPlayers.value.find { it.id == targetId }
                if (player != null) {
                    repository.updatePlayer(player.copy(commentsCount = player.commentsCount + 1))
                }
            } else if (type == "HUD") {
                val hud = allHuds.value.find { it.id == targetId }
                if (hud != null) {
                    repository.updateHud(hud.copy(commentsCount = hud.commentsCount + 1))
                }
            }
        }
    }

    fun deleteComment(commentId: Int) {
        viewModelScope.launch {
            repository.deleteComment(commentId)
        }
    }

    fun uploadHud(title: String, category: String, hudCode: String, author: String, description: String) {
        viewModelScope.launch {
            repository.insertHud(
                HudConfig(
                    title = title,
                    category = category,
                    hudCode = hudCode,
                    author = author,
                    description = description,
                    likes = 1,
                    rating = 4.0f,
                    isUserUploaded = true
                )
            )
            addInAppNotification("🚀 New community HUD uploaded by $author: $title")
        }
    }

    fun uploadCommunitySens(title: String, author: String, category: String, description: String, general: Int, redDot: Int, scope2x: Int, scope4x: Int) {
        viewModelScope.launch {
            repository.insertCommunityPost(
                CommunityPost(
                    title = title,
                    author = author,
                    category = category,
                    description = description,
                    sensGeneral = general,
                    sensRedDot = redDot,
                    sens2x = scope2x,
                    sens4x = scope4x,
                    likes = 1
                )
            )
            addInAppNotification("🔥 New custom sensitivity profile posted by $author!")
        }
    }

    fun submitReport(type: String, id: Int, reason: String) {
        viewModelScope.launch {
            repository.insertReport(
                ContentReport(
                    targetType = type,
                    targetId = id,
                    reason = reason
                )
            )
        }
    }

    fun resolveReport(report: ContentReport, action: String) {
        viewModelScope.launch {
            if (action == "DELETE_CONTENT") {
                when (report.targetType) {
                    "PLAYER" -> repository.deletePlayer(report.targetId)
                    "HUD" -> repository.deleteHud(report.targetId)
                    "COMMUNITY" -> repository.deletePost(report.targetId)
                }
                repository.deleteReport(report.id)
            } else {
                repository.updateReportStatus(report.id, "RESOLVED_SAFE")
            }
        }
    }

    fun getAiRecommendation(device: String, ram: String, style: String, category: String) {
        _aiState.value = AiState.Loading
        viewModelScope.launch {
            try {
                val recommendation = GeminiClient.getSensitivityRecommendation(device, ram, style, category)
                _aiState.value = AiState.Success(recommendation)
            } catch (e: Exception) {
                _aiState.value = AiState.Error(e.localizedMessage ?: "Network connection error")
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiState.Idle
    }

    fun updateProfile(name: String, device: String, ram: String, style: String) {
        _userName.value = name
        _userDevice.value = device
        _userRam.value = ram
        _userPlayStyle.value = style
    }

    fun toggleTrendingNotification() {
        _notifyTrending.value = !_notifyTrending.value
    }

    fun toggleDailyNotification() {
        _notifyDaily.value = !_notifyDaily.value
    }

    fun clearNotifications() {
        _inAppNotifications.value = emptyList()
    }

    private fun addInAppNotification(text: String) {
        val currentList = _inAppNotifications.value.toMutableList()
        currentList.add(0, text)
        _inAppNotifications.value = currentList
    }
}

class MainViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
