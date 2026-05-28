package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val username: String,
    val bio: String,
    val score: Int = 0,
    val carbonSavedKg: Double = 0.0,
    val currentLevel: String = "Eco Novice",
    val joinDate: String = "May 2026"
)

@Entity(tableName = "local_reports")
data class EcoReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Air Quality", "Water Quality", "Wildlife Sighting", "Litter/Pollution", "Recycling Idea"
    val severity: Int, // 1 (Minor) to 5 (Critical)
    val location: String,
    val description: String,
    val reporterName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Submitted", // "Submitted", "Investigating", "Addressed"
    val mediaUrl: String? = null // For simulated photo uploads
)

@Entity(tableName = "community_groups")
data class CommunityGroup(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val location: String,
    val membersCount: Int,
    val iconName: String, // "nature", "water", "recycle", "pets"
    val isJoined: Boolean = false
)

@Entity(tableName = "group_posts")
data class GroupPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val authorName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "news_articles")
data class NewsArticle(
    @PrimaryKey val id: Int,
    val title: String,
    val summary: String,
    val body: String,
    val source: String,
    val urgency: String, // "Critical Alert", "High Alert", "General"
    val readTime: String,
    val publishedAt: String
)
