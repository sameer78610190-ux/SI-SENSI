package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Pro Players
    @Query("SELECT * FROM pro_players ORDER BY rating DESC")
    fun getAllProPlayers(): Flow<List<ProPlayer>>

    @Query("SELECT * FROM pro_players WHERE isFavorite = 1")
    fun getFavoritePlayers(): Flow<List<ProPlayer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<ProPlayer>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayer(player: ProPlayer)

    @Update
    suspend fun updatePlayer(player: ProPlayer)

    @Query("DELETE FROM pro_players WHERE id = :id")
    suspend fun deletePlayerById(id: Int)

    // HUD Configs
    @Query("SELECT * FROM hud_configs ORDER BY rating DESC")
    fun getAllHuds(): Flow<List<HudConfig>>

    @Query("SELECT * FROM hud_configs WHERE isFavorite = 1")
    fun getFavoriteHuds(): Flow<List<HudConfig>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHuds(huds: List<HudConfig>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHud(hud: HudConfig)

    @Update
    suspend fun updateHud(hud: HudConfig)

    @Query("DELETE FROM hud_configs WHERE id = :id")
    suspend fun deleteHudById(id: Int)

    // Community Posts
    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    fun getAllCommunityPosts(): Flow<List<CommunityPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPost(post: CommunityPost)

    @Update
    suspend fun updateCommunityPost(post: CommunityPost)

    @Query("DELETE FROM community_posts WHERE id = :id")
    suspend fun deleteCommunityPostById(id: Int)

    // Comments
    @Query("SELECT * FROM comments WHERE targetType = :type AND targetId = :targetId ORDER BY timestamp ASC")
    fun getComments(type: String, targetId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Query("DELETE FROM comments WHERE id = :id")
    suspend fun deleteCommentById(id: Int)

    // Reports (Admin panel view & moderation)
    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ContentReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ContentReport)

    @Query("UPDATE reports SET status = :status WHERE id = :id")
    suspend fun updateReportStatus(id: Int, status: String)

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun deleteReportById(id: Int)
}

@Database(
    entities = [
        ProPlayer::class,
        HudConfig::class,
        CommunityPost::class,
        Comment::class,
        ContentReport::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ff_sens_hud_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
