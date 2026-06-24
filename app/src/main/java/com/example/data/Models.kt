package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pro_players")
data class ProPlayer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val team: String,
    val device: String,
    val category: String, // Sniper, Rush, Drag Headshot
    val generalSens: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val likes: Int = 0,
    val commentsCount: Int = 0,
    val rating: Float = 4.5f,
    val isFavorite: Boolean = false,
    val isOfficial: Boolean = true
)

@Entity(tableName = "hud_configs")
data class HudConfig(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // 2 Finger, 3 Finger, 4 Finger
    val hudCode: String,
    val author: String,
    val description: String,
    val likes: Int = 0,
    val commentsCount: Int = 0,
    val rating: Float = 4.0f,
    val isFavorite: Boolean = false,
    val isUserUploaded: Boolean = false,
    val imageResName: String? = null // local resource key or simulated drawable
)

@Entity(tableName = "community_posts")
data class CommunityPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val category: String, // Sniper, Rush, Drag Headshot, 2 Finger, 3 Finger, 4 Finger
    val description: String,
    val sensGeneral: Int? = null,
    val sensRedDot: Int? = null,
    val sens2x: Int? = null,
    val sens4x: Int? = null,
    val hudCode: String? = null,
    val likes: Int = 0,
    val rating: Float = 0.0f,
    val isLiked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetType: String, // "PLAYER", "HUD", "COMMUNITY"
    val targetId: Int,
    val author: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ContentReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetType: String, // "HUD", "PLAYER", "COMMUNITY"
    val targetId: Int,
    val reason: String,
    val status: String = "PENDING", // PENDING, ACTIONED, IGNORED
    val timestamp: Long = System.currentTimeMillis()
)
