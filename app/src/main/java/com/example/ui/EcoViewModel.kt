package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.EcoReport
import com.example.data.EcoRepository
import com.example.data.GroupPost
import com.example.data.UserProfile
import com.example.data.QuizData
import com.example.data.QuizQuestion
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EcoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EcoRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = EcoRepository(database)
        
        // Seed default parameters for chapters, alerts and sample reports offline
        viewModelScope.launch {
            repository.prepopulateDatabase()
        }
    }

    // --- State Observables ---
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allReports: StateFlow<List<EcoReport>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGroups = repository.allGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNews = repository.allNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Group context for feed CRUD
    private val _activeGroupId = MutableStateFlow<Int?>(null)
    val activeGroupId: StateFlow<Int?> = _activeGroupId.asStateFlow()

    val activeGroupPosts: StateFlow<List<GroupPost>> = _activeGroupId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getPostsForGroup(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Authentication ---
    fun loginUser(username: String) {
        viewModelScope.launch {
            repository.initializeDefaultUser(username)
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            // Delete user or simulate logout by updating profile ID or creating anonymous session
            val db = AppDatabase.getDatabase(getApplication())
            db.userProfileDao().insertUserProfile(UserProfile(id = 1, username = "", bio = "", score = 0))
        }
    }

    // --- Report Form Submission ---
    var rCategory by mutableStateOf("Air Quality")
    var rSeverity by mutableStateOf(3)
    var rLocation by mutableStateOf("")
    var rDescription by mutableStateOf("")
    var rSimulatedPhoto by mutableStateOf<String?>(null)

    fun resetReportForm() {
        rCategory = "Air Quality"
        rSeverity = 3
        rLocation = ""
        rDescription = ""
        rSimulatedPhoto = null
    }

    fun submitReport(reporterName: String, onComplete: () -> Unit) {
        if (rLocation.isBlank() || rDescription.isBlank()) return
        viewModelScope.launch {
            val report = EcoReport(
                category = rCategory,
                severity = rSeverity,
                location = rLocation,
                description = rDescription,
                reporterName = reporterName,
                mediaUrl = rSimulatedPhoto
            )
            repository.insertReport(report)
            resetReportForm()
            onComplete()
        }
    }

    // --- Group Joining & Message Boards CRUD ---
    fun toggleGroupJoin(groupId: Int, currentJoined: Boolean) {
        viewModelScope.launch {
            repository.toggleGroupJoin(groupId, !currentJoined)
        }
    }

    fun selectActiveGroup(groupId: Int?) {
        _activeGroupId.value = groupId
    }

    fun postToActiveGroup(author: String, content: String) {
        val groupId = _activeGroupId.value ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            val post = GroupPost(
                groupId = groupId,
                authorName = author,
                content = content
            )
            repository.createGroupPost(post)
        }
    }

    fun deletePost(postId: Int) {
        viewModelScope.launch {
            repository.deleteGroupPost(postId)
        }
    }

    // --- Educational Quiz Game State ---
    var quizIndex by mutableStateOf(0)
    var selectedAnswerIndex by mutableStateOf<Int?>(null)
    var hasAgreedAnswer by mutableStateOf(false)
    var quizPointsAccumulated by mutableStateOf(0)
    var quizCarbonSavedAccumulated by mutableStateOf(0.0)
    var isQuizDone by mutableStateOf(false)

    val currentQuestion: QuizQuestion?
        get() = if (quizIndex < QuizData.quizQuestions.size) QuizData.quizQuestions[quizIndex] else null

    fun selectQuizChoice(index: Int) {
        if (hasAgreedAnswer) return
        selectedAnswerIndex = index
    }

    fun submitQuizChoice() {
        val question = currentQuestion ?: return
        val selected = selectedAnswerIndex ?: return
        hasAgreedAnswer = true

        if (selected == question.correctIndex) {
            quizPointsAccumulated += question.scoreReward
            quizCarbonSavedAccumulated += question.carbonBenefitKg
        }
    }

    fun advanceQuiz() {
        if (quizIndex + 1 < QuizData.quizQuestions.size) {
            quizIndex++
            selectedAnswerIndex = null
            hasAgreedAnswer = false
        } else {
            // End of Quiz, submit score to profile
            viewModelScope.launch {
                repository.awardQuizScore(quizPointsAccumulated, quizCarbonSavedAccumulated)
                isQuizDone = true
            }
        }
    }

    fun resetQuizGame() {
        quizIndex = 0
        selectedAnswerIndex = null
        hasAgreedAnswer = false
        quizPointsAccumulated = 0
        quizCarbonSavedAccumulated = 0.0
        isQuizDone = false
    }

    // --- World AQI Search & Filters State ---
    private val _aqiSearchQuery = MutableStateFlow("")
    val aqiSearchQuery = _aqiSearchQuery.asStateFlow()

    private val _aqiSelectedContinent = MutableStateFlow("All")
    val aqiSelectedContinent = _aqiSelectedContinent.asStateFlow()

    private val _aqiSelectedStatus = MutableStateFlow("All")
    val aqiSelectedStatus = _aqiSelectedStatus.asStateFlow()

    fun updateAqiSearchQuery(query: String) {
        _aqiSearchQuery.value = query
    }

    fun updateAqiSelectedContinent(continent: String) {
        _aqiSelectedContinent.value = continent
    }

    fun updateAqiSelectedStatus(status: String) {
        _aqiSelectedStatus.value = status
    }

    val filteredWorldAqi: StateFlow<List<com.example.data.WorldAqiItem>> = combine(
        flowOf(com.example.data.WorldAqiDataProvider.worldCities),
        _aqiSearchQuery,
        _aqiSelectedContinent,
        _aqiSelectedStatus
    ) { cities, query, continent, status ->
        cities.filter { city ->
            val matchesQuery = city.cityName.contains(query, ignoreCase = true) ||
                    city.country.contains(query, ignoreCase = true)
            val matchesContinent = continent == "All" || city.continent.equals(continent, ignoreCase = true)
            val matchesStatus = status == "All" || city.status.equals(status, ignoreCase = true)
            matchesQuery && matchesContinent && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.WorldAqiDataProvider.worldCities)

    // --- Factory Provider ---
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(EcoViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return EcoViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
