package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.api.NetworkState
import com.example.data.api.NetworkErrorHandler
import com.example.data.repository.FootballNotificationManager
import com.example.data.repository.FootballRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab {
    MATCHES,
    COMPETITIONS,
    AI_ANALYST,
    SEARCH,
    SETTINGS
}

data class ChatMessage(
    val sender: ChatSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class ChatSender {
    USER,
    JARVIS
}

enum class MatchMode {
    HOY,
    LIVE,
    CALENDAR,
    FAVORITOS
}

class FootballViewModel : ViewModel() {

    private val repository = FootballRepository

    // Global States
    private val _selectedTab = MutableStateFlow(AppTab.MATCHES)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedDate = MutableStateFlow(Date())
    val selectedDate: StateFlow<Date> = _selectedDate.asStateFlow()

    private val _matchMode = MutableStateFlow(MatchMode.HOY)
    val matchMode: StateFlow<MatchMode> = _matchMode.asStateFlow()

    // API Configurations
    val isApiFootballConfigured: Boolean = repository.isApiFootballConfigured
    val isGeminiConfigured: Boolean = repository.isGeminiConfigured

    // --- Tab 1: Matches Screen State ---
    private val _matches = MutableStateFlow<List<FixtureContainer>>(emptyList())
    val matches: StateFlow<List<FixtureContainer>> = _matches.asStateFlow()

    private val _isMatchesLoading = MutableStateFlow(false)
    val isMatchesLoading: StateFlow<Boolean> = _isMatchesLoading.asStateFlow()

    private val _matchesError = MutableStateFlow<String?>(null)
    val matchesError: StateFlow<String?> = _matchesError.asStateFlow()

    // --- Tab 2: Competitions Screen State ---
    private val _leagues = MutableStateFlow<List<LeagueResponseItem>>(emptyList())
    val leagues: StateFlow<List<LeagueResponseItem>> = _leagues.asStateFlow()

    private val _selectedLeagueId = MutableStateFlow<Int?>(null)
    val selectedLeagueId: StateFlow<Int?> = _selectedLeagueId.asStateFlow()

    private val _standings = MutableStateFlow<List<StandingItem>>(emptyList())
    val standings: StateFlow<List<StandingItem>> = _standings.asStateFlow()

    private val _topScorers = MutableStateFlow<List<TopScorerContainer>>(emptyList())
    val topScorers: StateFlow<List<TopScorerContainer>> = _topScorers.asStateFlow()

    private val _topAssists = MutableStateFlow<List<TopScorerContainer>>(emptyList())
    val topAssists: StateFlow<List<TopScorerContainer>> = _topAssists.asStateFlow()

    private val _isCompetitionsLoading = MutableStateFlow(false)
    val isCompetitionsLoading: StateFlow<Boolean> = _isCompetitionsLoading.asStateFlow()

    private val _competitionsError = MutableStateFlow<String?>(null)
    val competitionsError: StateFlow<String?> = _competitionsError.asStateFlow()

    // --- Tab 3: Search / Explorer Screen State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchTeamResults = MutableStateFlow<List<TeamContainer>>(emptyList())
    val searchTeamResults: StateFlow<List<TeamContainer>> = _searchTeamResults.asStateFlow()

    private val _isSearchLoading = MutableStateFlow(false)
    val isSearchLoading: StateFlow<Boolean> = _isSearchLoading.asStateFlow()

    // --- Tab 4: JARVIS AI Analyst Chat ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = ChatSender.JARVIS,
                text = "Bienvenido a JARVIS Football AI, tu analista deportivo personal de élite. Estoy listo para procesar datos estadísticos reales de Football-Data.org y TheSportsDB para resolver tus dudas tácticas, comparar jugadores o generar estimaciones de partidos de la fecha de hoy (${formatLocalDate(Date())})."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // --- Tab 5: Google News RSS Flow ---
    private val _news = MutableStateFlow<List<com.example.data.api.SoccerNewsItem>>(emptyList())
    val news: StateFlow<List<com.example.data.api.SoccerNewsItem>> = _news.asStateFlow()

    private val _isNewsLoading = MutableStateFlow(false)
    val isNewsLoading: StateFlow<Boolean> = _isNewsLoading.asStateFlow()

    fun loadNews() {
        viewModelScope.launch(Dispatchers.IO) {
            _isNewsLoading.value = true
            try {
                var results = com.example.data.api.GoogleNewsRssParser.fetchSoccerNews()
                val footballDao: com.example.data.db.FootballDao = org.koin.core.context.GlobalContext.get().get()
                val moshi: com.squareup.moshi.Moshi = org.koin.core.context.GlobalContext.get().get()
                if (results.isEmpty()) {
                    val cached = footballDao.getNews()
                    if (cached != null) {
                        results = moshi.adapter<List<com.example.data.api.SoccerNewsItem>>(
                            com.squareup.moshi.Types.newParameterizedType(List::class.java, com.example.data.api.SoccerNewsItem::class.java)
                        ).fromJson(cached.rawJson) ?: emptyList()
                    }
                } else {
                    val rawJson = moshi.adapter<List<com.example.data.api.SoccerNewsItem>>(
                        com.squareup.moshi.Types.newParameterizedType(List::class.java, com.example.data.api.SoccerNewsItem::class.java)
                    ).toJson(results)
                    footballDao.insertNews(com.example.data.db.CachedNews(rawJson = rawJson))
                }
                _news.value = results
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error loading news", e)
            } finally {
                _isNewsLoading.value = false
            }
        }
    }

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    // --- Dialogs & Bottom Sheet Details State ---
    private val _selectedMatchDetail = MutableStateFlow<FixtureContainer?>(null)
    val selectedMatchDetail: StateFlow<FixtureContainer?> = _selectedMatchDetail.asStateFlow()

    private val _selectedTeamDetail = MutableStateFlow<TeamContainer?>(null)
    val selectedTeamDetail: StateFlow<TeamContainer?> = _selectedTeamDetail.asStateFlow()

    private val _selectedTeamSquad = MutableStateFlow<List<TopScorerContainer>>(emptyList())
    val selectedTeamSquad: StateFlow<List<TopScorerContainer>> = _selectedTeamSquad.asStateFlow()

    private val _selectedPlayerDetail = MutableStateFlow<TopScorerContainer?>(null)
    val selectedPlayerDetail: StateFlow<TopScorerContainer?> = _selectedPlayerDetail.asStateFlow()

    private val _isDetailsLoading = MutableStateFlow(false)
    val isDetailsLoading: StateFlow<Boolean> = _isDetailsLoading.asStateFlow()

    // --- Favorites Logic with Room ---
    private val _favoriteMatches = MutableStateFlow<List<FixtureContainer>>(emptyList())
    val favoriteMatches: StateFlow<List<FixtureContainer>> = _favoriteMatches.asStateFlow()

    private val _favoriteTeams = MutableStateFlow<List<TeamDetailInfo>>(emptyList())
    val favoriteTeams: StateFlow<List<TeamDetailInfo>> = _favoriteTeams.asStateFlow()

    fun loadFavorites() {
        viewModelScope.launch(Dispatchers.IO) {
            _favoriteMatches.value = repository.getFavoriteMatches()
            _favoriteTeams.value = repository.getFavoriteTeams()
        }
    }

    fun toggleFavoriteMatch(container: FixtureContainer) {
        viewModelScope.launch(Dispatchers.IO) {
            val isFav = repository.isFavoriteMatch(container.fixture.id)
            if (isFav) {
                repository.removeFavoriteMatch(container.fixture.id)
            } else {
                repository.addFavoriteMatch(container)
            }
            loadFavorites()
        }
    }

    fun toggleFavoriteTeam(team: TeamDetailInfo) {
        viewModelScope.launch(Dispatchers.IO) {
            val isFav = repository.isFavoriteTeam(team.id)
            if (isFav) {
                repository.removeFavoriteTeam(team.id)
            } else {
                repository.addFavoriteTeam(team)
            }
            loadFavorites()
        }
    }

    fun isMatchFavorite(matchId: Int): Boolean {
        return _favoriteMatches.value.any { it.fixture.id == matchId }
    }

    fun isTeamFavorite(teamId: Int): Boolean {
        return _favoriteTeams.value.any { it.id == teamId }
    }

    init {
        loadFavorites()
        refreshAll()
        startNotificationPolling()
    }

    private fun startNotificationPolling() {
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                try {
                    val context = com.example.AppContextHolder.context
                    if (context != null) {
                        val followedIds = FootballNotificationManager.getFollowedMatches(context)
                        if (followedIds.isNotEmpty()) {
                            Log.d("FootballViewModel", "Polling events for followed matches: $followedIds")
                            followedIds.forEach { idStr ->
                                val id = idStr.toIntOrNull()
                                if (id != null) {
                                    val matchDetails = repository.getFixtureDetails(id)
                                    if (matchDetails != null) {
                                        FootballNotificationManager.checkAndNotifyEvents(context, matchDetails)
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("FootballViewModel", "Error polling match notifications", e)
                }
                kotlinx.coroutines.delay(30000) // Poll every 30 seconds
            }
        }
    }

    // Refresh all datasets directly from API
    fun refreshAll() {
        loadFavorites()
        loadMatchesForSelectedDate()
        loadLeagues()
        loadNews()
    }

    // Tab Selection
    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    // Matches Date Selector
    fun changeDate(offsetDays: Int) {
        val calendar = Calendar.getInstance()
        calendar.time = _selectedDate.value
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays)
        _selectedDate.value = calendar.time
        _matchMode.value = MatchMode.CALENDAR
        loadMatchesForSelectedDate()
    }

    fun selectDate(date: Date) {
        _selectedDate.value = date
        _matchMode.value = MatchMode.CALENDAR
        loadMatchesForSelectedDate()
    }

    fun changeMatchMode(mode: MatchMode) {
        _matchMode.value = mode
        loadMatchesForSelectedDate()
    }

    fun loadMatchesForSelectedDate() {
        viewModelScope.launch(Dispatchers.IO) {
            _isMatchesLoading.value = true
            _matchesError.value = null
            try {
                val results = when (_matchMode.value) {
                    MatchMode.HOY -> {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val todayStr = sdf.format(Date())
                        repository.getMatchesByDate(todayStr)
                    }
                    MatchMode.LIVE -> {
                        repository.getLiveMatches()
                    }
                    MatchMode.CALENDAR -> {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val dateStr = sdf.format(_selectedDate.value)
                        repository.getMatchesByDate(dateStr)
                    }
                    MatchMode.FAVORITOS -> {
                        repository.getFavoriteMatches()
                    }
                }
                _matches.value = results
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error loading matches in mode ${_matchMode.value}", e)
                _matchesError.value = e.localizedMessage ?: "Error desconocido"
                _matches.value = emptyList()
            } finally {
                _isMatchesLoading.value = false
            }
        }
    }

    // Dynamic Leagues Loader
    fun loadLeagues() {
        viewModelScope.launch(Dispatchers.IO) {
            _isCompetitionsLoading.value = true
            _competitionsError.value = null
            try {
                val results = repository.getLeagues()
                _leagues.value = results
                if (results.isNotEmpty() && _selectedLeagueId.value == null) {
                    _selectedLeagueId.value = results.first().league.id
                }
                loadCompetitionsData()
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error loading leagues", e)
                _competitionsError.value = e.localizedMessage ?: "Error desconocido"
                _leagues.value = emptyList()
            } finally {
                _isCompetitionsLoading.value = false
            }
        }
    }

    // Competitions Loader
    fun changeLeague(leagueId: Int) {
        _selectedLeagueId.value = leagueId
        loadCompetitionsData()
    }

    fun loadCompetitionsData() {
        val leagueId = _selectedLeagueId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            _isCompetitionsLoading.value = true
            _competitionsError.value = null
            try {
                // Find active season dynamically from the selected league
                val activeLeague = _leagues.value.find { it.league.id == leagueId }
                val season = activeLeague?.seasons?.find { it.current }?.year ?: Calendar.getInstance().get(Calendar.YEAR)

                val standingsResult = repository.getStandings(leagueId, season)
                _standings.value = standingsResult

                val scorersResult = repository.getTopScorers(leagueId, season)
                _topScorers.value = scorersResult

                val assistsResult = repository.getTopAssists(leagueId, season)
                _topAssists.value = assistsResult
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error loading competitions data", e)
                _competitionsError.value = e.localizedMessage ?: "Error desconocido"
                _standings.value = emptyList()
                _topScorers.value = emptyList()
                _topAssists.value = emptyList()
            } finally {
                _isCompetitionsLoading.value = false
            }
        }
    }

    // Team and Player Search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.length >= 3) {
            performSearch()
        } else if (query.isEmpty()) {
            _searchTeamResults.value = emptyList()
        }
    }

    private fun performSearch() {
        viewModelScope.launch(Dispatchers.IO) {
            _isSearchLoading.value = true
            try {
                val results = repository.searchTeams(_searchQuery.value)
                _searchTeamResults.value = results
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error searching teams", e)
                _searchTeamResults.value = emptyList()
            } finally {
                _isSearchLoading.value = false
            }
        }
    }

    // Detail Modals Loaders
    fun showMatchDetails(fixtureId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _isDetailsLoading.value = true
            try {
                val result = repository.getFixtureDetails(fixtureId)
                _selectedMatchDetail.value = result
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error loading fixture details", e)
                _selectedMatchDetail.value = null
            } finally {
                _isDetailsLoading.value = false
            }
        }
    }

    fun dismissMatchDetails() {
        _selectedMatchDetail.value = null
    }

    fun showTeamDetails(teamId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _isDetailsLoading.value = true
            try {
                val team = repository.getTeamDetails(teamId)
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                // Defaulting squad to current/recent season
                val squad = repository.getTeamPlayers(teamId, currentYear - 1)
                _selectedTeamDetail.value = team
                _selectedTeamSquad.value = squad
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error loading team details", e)
                _selectedTeamDetail.value = null
                _selectedTeamSquad.value = emptyList()
            } finally {
                _isDetailsLoading.value = false
            }
        }
    }

    fun dismissTeamDetails() {
        _selectedTeamDetail.value = null
        _selectedTeamSquad.value = emptyList()
    }

    fun showPlayerDetails(playerContainer: TopScorerContainer) {
        _selectedPlayerDetail.value = playerContainer
    }

    fun dismissPlayerDetails() {
        _selectedPlayerDetail.value = null
    }

    // JARVIS Chat Agent
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return

        val userMsg = ChatMessage(sender = ChatSender.USER, text = text)
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch(Dispatchers.IO) {
            _isAiGenerating.value = true
            try {
                // Gather rich context dynamically based on active screens or loaded matches to pass to Gemini
                val contextData = StringBuilder()
                contextData.append("Fecha del dispositivo: ${formatLocalDate(_selectedDate.value)}\n")
                contextData.append("Modo de API: Producción Real API-Football\n")
                
                contextData.append("\nPartidos de hoy:\n")
                _matches.value.take(5).forEach { match ->
                    val status = match.fixture.status.short
                    val elapsed = match.fixture.status.elapsed
                    val homeTeam = match.teams.home.name
                    val awayTeam = match.teams.away.name
                    val homeScore = match.goals.home ?: 0
                    val awayScore = match.goals.away ?: 0
                    contextData.append("- $homeTeam $homeScore - $awayScore $awayTeam ($status${if (elapsed != null) " '$elapsed" else ""})\n")
                }

                contextData.append("\nTabla de Posiciones actual (Top 4):\n")
                _standings.value.take(4).forEach { item ->
                    contextData.append("${item.rank}. ${item.team.name} - Pts: ${item.points}, PJ: ${item.all.played}, DG: ${item.goalsDiff}\n")
                }

                contextData.append("\nGoleadores Top:\n")
                _topScorers.value.take(3).forEach { container ->
                    val stats = container.statistics.firstOrNull()
                    contextData.append("- ${container.player.name} (${stats?.team?.name}): ${stats?.goals?.total ?: 0} goles\n")
                }

                val jarvisReplyText = repository.askJarvis(text, contextData.toString())
                
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    sender = ChatSender.JARVIS,
                    text = jarvisReplyText
                )
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error in chat agent", e)
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    sender = ChatSender.JARVIS,
                    text = "Lo siento, ha ocurrido un error al procesar la respuesta: ${e.localizedMessage}"
                )
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                sender = ChatSender.JARVIS,
                text = "He limpiado el búfer táctico. Estoy listo para procesar una nueva consulta en tiempo real."
            )
        )
    }

    // --- Tactical Comparer States ---
    private val _compareTeam1 = MutableStateFlow<TeamContainer?>(null)
    val compareTeam1: StateFlow<TeamContainer?> = _compareTeam1.asStateFlow()

    private val _compareTeam2 = MutableStateFlow<TeamContainer?>(null)
    val compareTeam2: StateFlow<TeamContainer?> = _compareTeam2.asStateFlow()

    private val _compareTeam1Query = MutableStateFlow("")
    val compareTeam1Query: StateFlow<String> = _compareTeam1Query.asStateFlow()

    private val _compareTeam2Query = MutableStateFlow("")
    val compareTeam2Query: StateFlow<String> = _compareTeam2Query.asStateFlow()

    private val _compareTeam1Results = MutableStateFlow<List<TeamContainer>>(emptyList())
    val compareTeam1Results: StateFlow<List<TeamContainer>> = _compareTeam1Results.asStateFlow()

    private val _compareTeam2Results = MutableStateFlow<List<TeamContainer>>(emptyList())
    val compareTeam2Results: StateFlow<List<TeamContainer>> = _compareTeam2Results.asStateFlow()

    private val _compareH2HResults = MutableStateFlow<List<FixtureContainer>>(emptyList())
    val compareH2HResults: StateFlow<List<FixtureContainer>> = _compareH2HResults.asStateFlow()

    private val _isCompareTeamsLoading = MutableStateFlow(false)
    val isCompareTeamsLoading: StateFlow<Boolean> = _isCompareTeamsLoading.asStateFlow()

    private val _compareTeamsError = MutableStateFlow<String?>(null)
    val compareTeamsError: StateFlow<String?> = _compareTeamsError.asStateFlow()

    private val _comparePlayer1 = MutableStateFlow<TopScorerContainer?>(null)
    val comparePlayer1: StateFlow<TopScorerContainer?> = _comparePlayer1.asStateFlow()

    private val _comparePlayer2 = MutableStateFlow<TopScorerContainer?>(null)
    val comparePlayer2: StateFlow<TopScorerContainer?> = _comparePlayer2.asStateFlow()

    private val _comparePlayer1TeamQuery = MutableStateFlow("")
    val comparePlayer1TeamQuery: StateFlow<String> = _comparePlayer1TeamQuery.asStateFlow()

    private val _comparePlayer2TeamQuery = MutableStateFlow("")
    val comparePlayer2TeamQuery: StateFlow<String> = _comparePlayer2TeamQuery.asStateFlow()

    private val _comparePlayer1TeamResults = MutableStateFlow<List<TeamContainer>>(emptyList())
    val comparePlayer1TeamResults: StateFlow<List<TeamContainer>> = _comparePlayer1TeamResults.asStateFlow()

    private val _comparePlayer2TeamResults = MutableStateFlow<List<TeamContainer>>(emptyList())
    val comparePlayer2TeamResults: StateFlow<List<TeamContainer>> = _comparePlayer2TeamResults.asStateFlow()

    private val _comparePlayer1Squad = MutableStateFlow<List<TopScorerContainer>>(emptyList())
    val comparePlayer1Squad: StateFlow<List<TopScorerContainer>> = _comparePlayer1Squad.asStateFlow()

    private val _comparePlayer2Squad = MutableStateFlow<List<TopScorerContainer>>(emptyList())
    val comparePlayer2Squad: StateFlow<List<TopScorerContainer>> = _comparePlayer2Squad.asStateFlow()

    private val _isComparePlayersLoading = MutableStateFlow(false)
    val isComparePlayersLoading: StateFlow<Boolean> = _isComparePlayersLoading.asStateFlow()

    private val _comparePlayersError = MutableStateFlow<String?>(null)
    val comparePlayersError: StateFlow<String?> = _comparePlayersError.asStateFlow()

    private val _comparisonAiResponse = MutableStateFlow<String?>(null)
    val comparisonAiResponse: StateFlow<String?> = _comparisonAiResponse.asStateFlow()

    private val _isComparisonAiLoading = MutableStateFlow(false)
    val isComparisonAiLoading: StateFlow<Boolean> = _isComparisonAiLoading.asStateFlow()

    // --- Team Selection and Query Functions ---
    fun updateCompareTeam1Query(query: String) {
        _compareTeam1Query.value = query
        if (query.length >= 3) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    _compareTeam1Results.value = repository.searchTeams(query)
                } catch (e: Exception) {
                    _compareTeam1Results.value = emptyList()
                }
            }
        } else if (query.isEmpty()) {
            _compareTeam1Results.value = emptyList()
        }
    }

    fun updateCompareTeam2Query(query: String) {
        _compareTeam2Query.value = query
        if (query.length >= 3) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    _compareTeam2Results.value = repository.searchTeams(query)
                } catch (e: Exception) {
                    _compareTeam2Results.value = emptyList()
                }
            }
        } else if (query.isEmpty()) {
            _compareTeam2Results.value = emptyList()
        }
    }

    fun selectCompareTeam1(teamContainer: TeamContainer) {
        _compareTeam1.value = teamContainer
        _compareTeam1Query.value = ""
        _compareTeam1Results.value = emptyList()
        _comparisonAiResponse.value = null
        checkAndLoadH2H()
    }

    fun selectCompareTeam2(teamContainer: TeamContainer) {
        _compareTeam2.value = teamContainer
        _compareTeam2Query.value = ""
        _compareTeam2Results.value = emptyList()
        _comparisonAiResponse.value = null
        checkAndLoadH2H()
    }

    fun clearCompareTeam1() {
        _compareTeam1.value = null
        _compareH2HResults.value = emptyList()
        _comparisonAiResponse.value = null
    }

    fun clearCompareTeam2() {
        _compareTeam2.value = null
        _compareH2HResults.value = emptyList()
        _comparisonAiResponse.value = null
    }

    private fun checkAndLoadH2H() {
        val t1 = _compareTeam1.value?.team?.id ?: return
        val t2 = _compareTeam2.value?.team?.id ?: return
        viewModelScope.launch(Dispatchers.IO) {
            _isCompareTeamsLoading.value = true
            _compareTeamsError.value = null
            try {
                val results = repository.getHeadToHead(t1, t2)
                _compareH2HResults.value = results
            } catch (e: Exception) {
                Log.e("FootballViewModel", "Error loading H2H", e)
                _compareTeamsError.value = e.localizedMessage
            } finally {
                _isCompareTeamsLoading.value = false
            }
        }
    }

    // --- Player Comparison Functions ---
    fun updateComparePlayer1TeamQuery(query: String) {
        _comparePlayer1TeamQuery.value = query
        if (query.length >= 3) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    _comparePlayer1TeamResults.value = repository.searchTeams(query)
                } catch (e: Exception) {
                    _comparePlayer1TeamResults.value = emptyList()
                }
            }
        } else if (query.isEmpty()) {
            _comparePlayer1TeamResults.value = emptyList()
        }
    }

    fun updateComparePlayer2TeamQuery(query: String) {
        _comparePlayer2TeamQuery.value = query
        if (query.length >= 3) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    _comparePlayer2TeamResults.value = repository.searchTeams(query)
                } catch (e: Exception) {
                    _comparePlayer2TeamResults.value = emptyList()
                }
            }
        } else if (query.isEmpty()) {
            _comparePlayer2TeamResults.value = emptyList()
        }
    }

    fun selectComparePlayer1Team(teamContainer: TeamContainer) {
        _comparePlayer1TeamQuery.value = ""
        _comparePlayer1TeamResults.value = emptyList()
        viewModelScope.launch(Dispatchers.IO) {
            _isComparePlayersLoading.value = true
            _comparePlayersError.value = null
            try {
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                val squad = repository.getTeamPlayers(teamContainer.team.id, currentYear - 1)
                _comparePlayer1Squad.value = squad
            } catch (e: Exception) {
                _comparePlayersError.value = e.localizedMessage
                _comparePlayer1Squad.value = emptyList()
            } finally {
                _isComparePlayersLoading.value = false
            }
        }
    }

    fun selectComparePlayer2Team(teamContainer: TeamContainer) {
        _comparePlayer2TeamQuery.value = ""
        _comparePlayer2TeamResults.value = emptyList()
        viewModelScope.launch(Dispatchers.IO) {
            _isComparePlayersLoading.value = true
            _comparePlayersError.value = null
            try {
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                val squad = repository.getTeamPlayers(teamContainer.team.id, currentYear - 1)
                _comparePlayer2Squad.value = squad
            } catch (e: Exception) {
                _comparePlayersError.value = e.localizedMessage
                _comparePlayer2Squad.value = emptyList()
            } finally {
                _isComparePlayersLoading.value = false
            }
        }
    }

    fun selectComparePlayer1(player: TopScorerContainer) {
        _comparePlayer1.value = player
        _comparePlayer1Squad.value = emptyList()
        _comparisonAiResponse.value = null
    }

    fun selectComparePlayer2(player: TopScorerContainer) {
        _comparePlayer2.value = player
        _comparePlayer2Squad.value = emptyList()
        _comparisonAiResponse.value = null
    }

    fun clearComparePlayer1() {
        _comparePlayer1.value = null
        _comparePlayer1Squad.value = emptyList()
        _comparisonAiResponse.value = null
    }

    fun clearComparePlayer2() {
        _comparePlayer2.value = null
        _comparePlayer2Squad.value = emptyList()
        _comparisonAiResponse.value = null
    }

    // --- Cognitive AI Analyzer for Comparisons ---
    fun runCognitiveComparison() {
        val promptBuilder = StringBuilder()
        val contextBuilder = StringBuilder()

        val p1 = _comparePlayer1.value
        val p2 = _comparePlayer2.value
        val t1 = _compareTeam1.value
        val t2 = _compareTeam2.value

        if (p1 != null && p2 != null) {
            contextBuilder.append("COMPARACIÓN DE JUGADORES:\n")
            val s1 = p1.statistics.firstOrNull()
            val s2 = p2.statistics.firstOrNull()

            contextBuilder.append("Jugador 1: ${p1.player.name}, Edad: ${p1.player.age ?: "N/D"}, Nac: ${p1.player.nationality ?: "N/D"}, Posición: ${s1?.games?.position ?: "N/D"}\n")
            contextBuilder.append("Goles: ${s1?.goals?.total ?: 0}, Asistencias: ${s1?.goals?.assists ?: 0}, Rating: ${s1?.games?.rating ?: "N/D"}\n\n")

            contextBuilder.append("Jugador 2: ${p2.player.name}, Edad: ${p2.player.age ?: "N/D"}, Nac: ${p2.player.nationality ?: "N/D"}, Posición: ${s2?.games?.position ?: "N/D"}\n")
            contextBuilder.append("Goles: ${s2?.goals?.total ?: 0}, Asistencias: ${s2?.goals?.assists ?: 0}, Rating: ${s2?.games?.rating ?: "N/D"}\n")

            promptBuilder.append("Realiza una comparación táctica profunda y avanzada entre los jugadores ${p1.player.name} y ${p2.player.name}. Evalúa sus roles en el campo, xG estimado (si aplica), influencia de juego y quién se adaptaría mejor a un esquema de posesión vs contraataque rápido.")
        } else if (t1 != null && t2 != null) {
            contextBuilder.append("COMPARACIÓN DE EQUIPOS / CLUBES:\n")
            contextBuilder.append("Equipo 1: ${t1.team.name}, País: ${t1.team.country ?: "N/D"}, Fundado: ${t1.team.founded ?: "N/D"}, Estadio: ${t1.venue?.name ?: "N/D"} (Ciudad: ${t1.venue?.city ?: "N/D"})\n")
            contextBuilder.append("Equipo 2: ${t2.team.name}, País: ${t2.team.country ?: "N/D"}, Fundado: ${t2.team.founded ?: "N/D"}, Estadio: ${t2.venue?.name ?: "N/D"} (Ciudad: ${t2.venue?.city ?: "N/D"})\n\n")

            if (_compareH2HResults.value.isNotEmpty()) {
                contextBuilder.append("Historial Head-to-Head reciente:\n")
                _compareH2HResults.value.take(5).forEach { match ->
                    val home = match.teams.home.name
                    val away = match.teams.away.name
                    val homeG = match.goals.home ?: 0
                    val awayG = match.goals.away ?: 0
                    contextBuilder.append("- $home $homeG - $awayG $away\n")
                }
            }

            promptBuilder.append("Realiza un análisis cognitivo táctico del enfrentamiento entre ${t1.team.name} y ${t2.team.name}. Analiza sus diferencias en estadio, tradición histórica, y si hay historial H2H, explica quién tiene el dominio psicológico y cómo se plantearía tácticamente el partido.")
        } else {
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _isComparisonAiLoading.value = true
            _comparisonAiResponse.value = null
            try {
                val response = repository.askJarvis(promptBuilder.toString(), contextBuilder.toString())
                _comparisonAiResponse.value = response
            } catch (e: Exception) {
                _comparisonAiResponse.value = "Error al conectar con JARVIS: ${e.localizedMessage}"
            } finally {
                _isComparisonAiLoading.value = false
            }
        }
    }

    private fun formatLocalDate(date: Date): String {
        val sdf = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es", "ES"))
        return sdf.format(date)
    }

    // --- Diagnostic Ping Test for API-Football ---
    private val _pingState = MutableStateFlow<NetworkState<com.example.data.model.DiagnosticResult>>(NetworkState.Idle)
    val pingState: StateFlow<NetworkState<com.example.data.model.DiagnosticResult>> = _pingState.asStateFlow()

    fun runPingTest(apiKey: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _pingState.value = NetworkState.Loading
            val result = NetworkErrorHandler.safeApiCall(
                retryAction = { runPingTest(apiKey) }
            ) {
                repository.checkApiStatus(apiKey)
            }
            _pingState.value = result
        }
    }

    fun clearPingState() {
        _pingState.value = NetworkState.Idle
    }
}
