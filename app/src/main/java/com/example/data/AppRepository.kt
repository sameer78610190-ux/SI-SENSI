package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val appDao: AppDao) {

    val allPlayers: Flow<List<ProPlayer>> = appDao.getAllProPlayers()
    val favoritePlayers: Flow<List<ProPlayer>> = appDao.getFavoritePlayers()
    val allHuds: Flow<List<HudConfig>> = appDao.getAllHuds()
    val favoriteHuds: Flow<List<HudConfig>> = appDao.getFavoriteHuds()
    val allPosts: Flow<List<CommunityPost>> = appDao.getAllCommunityPosts()
    val allReports: Flow<List<ContentReport>> = appDao.getAllReports()

    suspend fun insertPlayer(player: ProPlayer) = appDao.insertPlayer(player)
    suspend fun updatePlayer(player: ProPlayer) = appDao.updatePlayer(player)
    suspend fun deletePlayer(id: Int) = appDao.deletePlayerById(id)

    suspend fun insertHud(hud: HudConfig) = appDao.insertHud(hud)
    suspend fun updateHud(hud: HudConfig) = appDao.updateHud(hud)
    suspend fun deleteHud(id: Int) = appDao.deleteHudById(id)

    suspend fun insertCommunityPost(post: CommunityPost) = appDao.insertCommunityPost(post)
    suspend fun updateCommunityPost(post: CommunityPost) = appDao.updateCommunityPost(post)
    suspend fun deletePost(id: Int) = appDao.deleteCommunityPostById(id)

    fun getComments(type: String, id: Int): Flow<List<Comment>> = appDao.getComments(type, id)
    suspend fun insertComment(comment: Comment) = appDao.insertComment(comment)
    suspend fun deleteComment(id: Int) = appDao.deleteCommentById(id)

    suspend fun insertReport(report: ContentReport) = appDao.insertReport(report)
    suspend fun updateReportStatus(id: Int, status: String) = appDao.updateReportStatus(id, status)
    suspend fun deleteReport(id: Int) = appDao.deleteReportById(id)

    suspend fun prepopulateIfNeeded() {
        val players = allPlayers.first()
        if (players.isEmpty()) {
            val defaultPlayers = listOf(
                ProPlayer(
                    name = "Atheer FF",
                    team = "GodLike Esports",
                    device = "iPhone 15 Pro Max",
                    category = "Sniper",
                    generalSens = 95,
                    redDot = 90,
                    scope2x = 88,
                    scope4x = 85,
                    sniperScope = 60,
                    freeLook = 75,
                    likes = 120,
                    commentsCount = 14,
                    rating = 4.9f,
                    isFavorite = true,
                    isOfficial = true
                ),
                ProPlayer(
                    name = "Ruok FF",
                    team = "Free Agent",
                    device = "iPad Pro M4",
                    category = "Drag Headshot",
                    generalSens = 100,
                    redDot = 98,
                    scope2x = 95,
                    scope4x = 92,
                    sniperScope = 50,
                    freeLook = 80,
                    likes = 340,
                    commentsCount = 28,
                    rating = 4.9f,
                    isFavorite = false,
                    isOfficial = true
                ),
                ProPlayer(
                    name = "Jacky",
                    team = "Nigma Galaxy",
                    device = "ROG Phone 8 Pro",
                    category = "Rush",
                    generalSens = 98,
                    redDot = 92,
                    scope2x = 90,
                    scope4x = 88,
                    sniperScope = 45,
                    freeLook = 70,
                    likes = 95,
                    commentsCount = 8,
                    rating = 4.7f,
                    isFavorite = false,
                    isOfficial = true
                ),
                ProPlayer(
                    name = "M8N",
                    team = "M8N Gaming",
                    device = "iPhone 14 Pro",
                    category = "Rush",
                    generalSens = 100,
                    redDot = 95,
                    scope2x = 92,
                    scope4x = 90,
                    sniperScope = 55,
                    freeLook = 85,
                    likes = 210,
                    commentsCount = 19,
                    rating = 4.8f,
                    isFavorite = false,
                    isOfficial = true
                ),
                ProPlayer(
                    name = "Vincenzo",
                    team = "S8UL Esports",
                    device = "iPad Pro 12.9",
                    category = "Drag Headshot",
                    generalSens = 94,
                    redDot = 88,
                    scope2x = 85,
                    scope4x = 82,
                    sniperScope = 40,
                    freeLook = 65,
                    likes = 180,
                    commentsCount = 12,
                    rating = 4.8f,
                    isFavorite = false,
                    isOfficial = true
                ),
                ProPlayer(
                    name = "White FF",
                    team = "EVOS Divine",
                    device = "S24 Ultra",
                    category = "Sniper",
                    generalSens = 90,
                    redDot = 85,
                    scope2x = 82,
                    scope4x = 80,
                    sniperScope = 65,
                    freeLook = 60,
                    likes = 72,
                    commentsCount = 5,
                    rating = 4.6f,
                    isFavorite = false,
                    isOfficial = true
                )
            )
            appDao.insertPlayers(defaultPlayers)
        }

        val huds = allHuds.first()
        if (huds.isEmpty()) {
            val defaultHuds = listOf(
                HudConfig(
                    title = "Pro 3-Finger Claw (Rush)",
                    category = "3 Finger",
                    hudCode = "8829-9231-0193-4729",
                    author = "Atheer FF",
                    description = "Perfect for fast gloo wall shielding and rapid jump shots. Fire button at 55% low left side.",
                    likes = 145,
                    commentsCount = 22,
                    rating = 4.8f,
                    isFavorite = true,
                    isUserUploaded = false
                ),
                HudConfig(
                    title = "AWM Sniper Master Claw",
                    category = "4 Finger",
                    hudCode = "9021-3847-1294-8472",
                    author = "White FF",
                    description = "Specifically designed for instant scoping and shot switching. Right index scopes while left index fires.",
                    likes = 189,
                    commentsCount = 15,
                    rating = 4.9f,
                    isFavorite = false,
                    isUserUploaded = false
                ),
                HudConfig(
                    title = "Full Rush 4-Finger Claw",
                    category = "4 Finger",
                    hudCode = "3029-4857-1092-3842",
                    author = "M8N",
                    description = "Enables lightning fast movement. Separation of looking & firing button sizes are optimized.",
                    likes = 125,
                    commentsCount = 9,
                    rating = 4.7f,
                    isFavorite = false,
                    isUserUploaded = false
                ),
                HudConfig(
                    title = "Drag Headshot Standard",
                    category = "2 Finger",
                    hudCode = "5029-1928-3847-2849",
                    author = "Jacky",
                    description = "Clean screen layout with a 55% sized fire button placed low, giving maximum screen drag area.",
                    likes = 84,
                    commentsCount = 4,
                    rating = 4.4f,
                    isFavorite = false,
                    isUserUploaded = false
                ),
                HudConfig(
                    title = "Casual 2-Finger Layout",
                    category = "2 Finger",
                    hudCode = "1093-4829-3847-1928",
                    author = "Community Pro",
                    description = "Classic layout with enlarged fire button and sprint trigger near left thumb for ease of use.",
                    likes = 45,
                    commentsCount = 2,
                    rating = 4.2f,
                    isFavorite = false,
                    isUserUploaded = false
                )
            )
            appDao.insertHuds(defaultHuds)
        }

        val posts = allPosts.first()
        if (posts.isEmpty()) {
            val defaultPosts = listOf(
                CommunityPost(
                    title = "Insane Sniper Sensitivity for 8GB RAM Phones!",
                    author = "SniperKing_FF",
                    category = "Sniper",
                    description = "Just tested this layout on my Samsung S23 and I am hitting 92% headshots. Set your DPI to 480 and see the magic!",
                    sensGeneral = 95,
                    sensRedDot = 88,
                    sens2x = 92,
                    sens4x = 90,
                    likes = 24,
                    rating = 4.7f
                ),
                CommunityPost(
                    title = "My custom 3-Finger HUD Layout for One-Tap headshots",
                    author = "OneTapHero",
                    category = "3 Finger",
                    description = "Optimized for drag shot and instant sit down gloo wall. Code is working and tested on multiple devices.",
                    hudCode = "7721-3928-1092-4829",
                    likes = 15,
                    rating = 4.5f
                )
            )
            for (post in defaultPosts) {
                appDao.insertCommunityPost(post)
            }
        }
    }
}
