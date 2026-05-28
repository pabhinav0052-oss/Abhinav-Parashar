package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EcoRepository(private val db: AppDatabase) {

    val userProfile: Flow<UserProfile?> = db.userProfileDao().getUserProfile()
    val allReports: Flow<List<EcoReport>> = db.ecoReportDao().getAllReports()
    val allGroups: Flow<List<CommunityGroup>> = db.communityGroupDao().getAllGroups()
    val allNews: Flow<List<NewsArticle>> = db.newsArticleDao().getAllArticles()

    fun getPostsForGroup(groupId: Int): Flow<List<GroupPost>> = db.groupPostDao().getPostsByGroup(groupId)

    suspend fun insertReport(report: EcoReport) = withContext(Dispatchers.IO) {
        db.ecoReportDao().insertReport(report)
        
        // Award points and carbon credits on submission!
        val currentProfile = db.userProfileDao().getUserProfile().firstOrNull()
        if (currentProfile != null) {
            val updated = currentProfile.copy(
                score = currentProfile.score + 50,
                carbonSavedKg = currentProfile.carbonSavedKg + 12.5,
                currentLevel = calculateLevel(currentProfile.score + 50)
            )
            db.userProfileDao().updateUserProfile(updated)
        }
    }

    suspend fun initializeDefaultUser(username: String) = withContext(Dispatchers.IO) {
        val startupProfile = UserProfile(
            id = 1,
            username = username,
            bio = "Determined planet citizen. Passionate about air quality, water health, and municipal waste transparency.",
            score = 150,
            carbonSavedKg = 35.0,
            currentLevel = "Eco Catalyst"
        )
        db.userProfileDao().insertUserProfile(startupProfile)
    }

    suspend fun awardQuizScore(additionalScore: Int, carbonBenefit: Double) = withContext(Dispatchers.IO) {
        val currentProfile = db.userProfileDao().getUserProfile().firstOrNull()
        if (currentProfile != null) {
            val updated = currentProfile.copy(
                score = currentProfile.score + additionalScore,
                carbonSavedKg = currentProfile.carbonSavedKg + carbonBenefit,
                currentLevel = calculateLevel(currentProfile.score + additionalScore)
            )
            db.userProfileDao().updateUserProfile(updated)
        }
    }

    suspend fun createGroupPost(post: GroupPost) = withContext(Dispatchers.IO) {
        db.groupPostDao().insertPost(post)
    }

    suspend fun deleteGroupPost(postId: Int) = withContext(Dispatchers.IO) {
        db.groupPostDao().deletePost(postId)
    }

    suspend fun toggleGroupJoin(groupId: Int, isJoined: Boolean) = withContext(Dispatchers.IO) {
        db.communityGroupDao().toggleJoinState(groupId, if (isJoined) 1 else 0)
    }

    suspend fun updateUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        db.userProfileDao().updateUserProfile(profile)
    }

    private fun calculateLevel(score: Int): String {
        return when {
            score >= 1000 -> "Planet Guardian ⭐⭐⭐"
            score >= 600 -> "Climate Champion ⭐⭐"
            score >= 300 -> "Eco Catalyst ⭐"
            score >= 100 -> "Active Defender"
            else -> "Eco Novice"
        }
    }

    // Populate initial environmental info
    suspend fun prepopulateDatabase() = withContext(Dispatchers.IO) {
        // 1. Initial User
        val profile = db.userProfileDao().getUserProfile().firstOrNull()
        if (profile == null) {
            initializeDefaultUser("EcoWarrior2026")
        }

        // 2. Initial Local Reports
        val reports = db.ecoReportDao().getAllReports().firstOrNull()
        if (reports.isNullOrEmpty()) {
            val demoReports = listOf(
                EcoReport(
                    category = "Trash & Litter",
                    severity = 4,
                    location = "Central Park Estuary",
                    description = "Found significant accumulation of non-biodegradable polymer packaging and household trash floating near the primary storm drain feed.",
                    reporterName = "GreenPioneer",
                    status = "Investigating",
                    timestamp = System.currentTimeMillis() - 7200000 // 2 hours ago
                ),
                EcoReport(
                    category = "Air Quality",
                    severity = 5,
                    location = "Downtown Highway Access",
                    description = "Severe visible soot emissions coming from the nearby warehouse exhaust ports. Air odor is extremely chemical, triggering breathing alerts.",
                    reporterName = "EcoCitizen",
                    status = "Submitted",
                    timestamp = System.currentTimeMillis() - 14400000 // 4 hours ago
                ),
                EcoReport(
                    category = "Wildlife Sighting",
                    severity = 2,
                    location = "North Ridge Sanctuary",
                    description = "Observed nesting sequence of the endangered Peregrine Falcon on the power transmission towers. Advising local tower managers.",
                    reporterName = "FalconWatcher",
                    status = "Addressed",
                    timestamp = System.currentTimeMillis() - 86400000 // 1 day ago
                )
            )
            for (report in demoReports) {
                db.ecoReportDao().insertReport(report)
            }
        }

        // 3. Initial Community Groups
        val groups = db.communityGroupDao().getAllGroups().firstOrNull()
        if (groups.isNullOrEmpty()) {
            val demoGroups = listOf(
                CommunityGroup(
                    id = 1,
                    name = "Ocean Cleanse Coalition",
                    description = "Our collective is dedicated to patrolling harbor zones, hosting beach sweeps, and reporting toxic refinery leakage streams.",
                    location = "Coastal Ports & Harbors",
                    membersCount = 342,
                    iconName = "water",
                    isJoined = true
                ),
                CommunityGroup(
                    id = 2,
                    name = "Urban Forestry Pioneers",
                    description = "Combating municipal concrete heat retention by implementing micro-gardens, planting native flora, and tracking soil nutrients.",
                    location = "Downtown Green Belt",
                    membersCount = 189,
                    iconName = "nature",
                    isJoined = false
                ),
                CommunityGroup(
                    id = 3,
                    name = "Zero Waste Circle",
                    description = "Empowering sustainable grocery cooperatives, leading circular packaging classes, and building compost programs for blocks.",
                    location = "East End Civic Center",
                    membersCount = 275,
                    iconName = "recycle",
                    isJoined = false
                ),
                CommunityGroup(
                    id = 4,
                    name = "Fauna Protection Society",
                    description = "Keeping watch on migratory nesting sites, mapping urban wildlife obstacles, and monitoring local pollution risks affecting habitats.",
                    location = "Suburban Wetland Buffer",
                    membersCount = 120,
                    iconName = "pets",
                    isJoined = false
                )
            )
            db.communityGroupDao().insertGroups(demoGroups)

            // Inject initial forum posts for Group 1!
            val group1Posts = db.groupPostDao().getPostsByGroup(1).firstOrNull()
            if (group1Posts.isNullOrEmpty()) {
                val demoPosts = listOf(
                    GroupPost(
                        groupId = 1,
                        authorName = "ActiveDefender",
                        content = "Organized beach cleanout scheduled for Saturday at 8 AM. We have biosack supplies, just bring boots and water!",
                        timestamp = System.currentTimeMillis() - 3600000 // 1 hr ago
                    ),
                    GroupPost(
                        groupId = 1,
                        authorName = "OceanCare",
                        content = "Reported the fuel slick near Pier 4 to the state water team. They are deploying a skimmer vessel soon.",
                        timestamp = System.currentTimeMillis() - 18000000 // 5 hrs ago
                    )
                )
                for (p in demoPosts) {
                    db.groupPostDao().insertPost(p)
                }
            }
        }

        // 4. Initial News Articles
        val articles = db.newsArticleDao().getAllArticles().firstOrNull()
        if (articles.isNullOrEmpty()) {
            val demoNews = listOf(
                NewsArticle(
                    id = 1,
                    title = "Urban Heat Dome Alleviated by 12% via Native Tree Canopy Initiatives",
                    summary = "Local citizen coalitions in key metros lead visual progress by planting native groves, decreasing standard tarmac heat capture.",
                    body = "A review published today indicates that cities can drop local heat levels up to 3 degrees Celsius by introducing native vegetation patches. Our Urban Forestry Pioneers have been hard at work, contributing to a 12% micro-climate cooling on urban margins.",
                    source = "ScienceEco",
                    urgency = "General",
                    readTime = "3 min read",
                    publishedAt = "2 hrs ago"
                ),
                NewsArticle(
                    id = 2,
                    title = "AQI Action Advisory: Downtown Particulate Surcharges Exceed Bounds",
                    summary = "High chemical pressure front combines with freight emissions to spike hazardous PM2.5 levels in regional valleys.",
                    body = "Public safety and environmental agencies have activated Yellow grade warnings. All sensitive groups should minimize extended heavy workouts outside. Citizens can use the EcoAware submission form to report heavy smoke vents in their corridors.",
                    source = "Agency Bulletin",
                    urgency = "Critical Alert",
                    readTime = "2 min read",
                    publishedAt = "3 hrs ago"
                ),
                NewsArticle(
                    id = 3,
                    title = "Historic Global Pact Enters Force to Eliminate Microplastic Feeds",
                    summary = "Over 140 nations agree to immediate reductions in single-use consumer pellets and manufacturing runoffs.",
                    body = "An international treaty has banned common primary polymer beads and microparticulates. Citizens are organizing massive local stream sweeps to log existing contaminants before rivers dump them into harbor currents.",
                    source = "PlanetPress",
                    urgency = "High Alert",
                    readTime = "5 min read",
                    publishedAt = "Yesterday"
                )
            )
            db.newsArticleDao().insertArticles(demoNews)
        }
    }
}
