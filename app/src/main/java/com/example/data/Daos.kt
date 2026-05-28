package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Update
    suspend fun updateUserProfile(profile: UserProfile)
}

@Dao
interface EcoReportDao {
    @Query("SELECT * FROM local_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<EcoReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: EcoReport)

    @Query("DELETE FROM local_reports WHERE id = :id")
    suspend fun deleteReport(id: Int)
}

@Dao
interface CommunityGroupDao {
    @Query("SELECT * FROM community_groups ORDER BY id ASC")
    fun getAllGroups(): Flow<List<CommunityGroup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<CommunityGroup>)

    @Query("UPDATE community_groups SET isJoined = :joined, membersCount = membersCount + CASE WHEN :joined = 1 THEN 1 ELSE -1 END WHERE id = :groupId")
    suspend fun toggleJoinState(groupId: Int, joined: Int)
}

@Dao
interface GroupPostDao {
    @Query("SELECT * FROM group_posts WHERE groupId = :groupId ORDER BY timestamp DESC")
    fun getPostsByGroup(groupId: Int): Flow<List<GroupPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: GroupPost)

    @Query("DELETE FROM group_posts WHERE id = :postId")
    suspend fun deletePost(postId: Int)
}

@Dao
interface NewsArticleDao {
    @Query("SELECT * FROM news_articles ORDER BY id ASC")
    fun getAllArticles(): Flow<List<NewsArticle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<NewsArticle>)
}
