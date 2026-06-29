package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.*
import com.example.data.db.*
import com.example.data.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

object FootballRepository {
    private const val TAG = "FootballRepository"

    val apiFootballKey: String
        get() {
            val context = com.example.AppContextHolder.context
            val savedKey = context?.let { com.example.data.api.EncryptedKeysManager.getApiFootballKey(it) }
            return if (!savedKey.isNullOrBlank()) {
                savedKey.trim()
            } else {
                BuildConfig.API_FOOTBALL_KEY.trim()
            }
        }

    val geminiApiKey: String = BuildConfig.GEMINI_API_KEY

    // Football-Data.org key matches the token entered in the settings
    val isApiFootballConfigured: Boolean
        get() = apiFootballKey.isNotBlank() && 
                apiFootballKey != "YOUR_API_FOOTBALL_KEY" && 
                apiFootballKey != "MY_API_FOOTBALL_KEY"

    val isGeminiConfigured: Boolean
        get() = geminiApiKey.isNotBlank() && 
                geminiApiKey != "YOUR_GEMINI_API_KEY" && 
                geminiApiKey != "MY_GEMINI_API_KEY"

    // --- Retrieve DI singletons dynamically in Object context ---
    private val fdApi: FootballDataApiService
        get() = org.koin.core.context.GlobalContext.get().get()

    private val tsdbApi: TheSportsDbApiService
        get() = org.koin.core.context.GlobalContext.get().get()

    private val footballDao: FootballDao
        get() = org.koin.core.context.GlobalContext.get().get()

    private val moshi: Moshi
        get() = org.koin.core.context.GlobalContext.get().get()

    private val countriesApi: com.example.data.api.RestCountriesApiService
        get() = org.koin.core.context.GlobalContext.get().get()

    suspend fun getCountryFlag(countryName: String): String {
        if (countryName.isBlank()) return ""
        val cached = footballDao.getCountry(countryName)
        if (cached != null) return cached.flagUrl

        return try {
            val response = countriesApi.getCountryByName(countryName)
            val flagUrl = response.firstOrNull()?.flags?.png ?: ""
            val officialName = response.firstOrNull()?.name?.official ?: countryName
            val code = response.firstOrNull()?.cca2 ?: ""
            if (flagUrl.isNotBlank()) {
                footballDao.insertCountry(
                    com.example.data.db.CachedCountry(
                        countryName = countryName,
                        flagUrl = flagUrl,
                        officialName = officialName,
                        code = code
                    )
                )
            }
            flagUrl
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch flag for country: $countryName", e)
            ""
        }
    }

    // --- Helper function for automatic API Retries ---
    suspend fun <T> safeApiCallWithRetry(
        retries: Int = 3,
        delayMillis: Long = 1000,
        block: suspend () -> T
    ): T {
        var lastException: Exception? = null
        for (attempt in 1..retries) {
            try {
                return block()
            } catch (e: Exception) {
                Log.w(TAG, "API call attempt $attempt failed: ${e.localizedMessage}")
                lastException = e
                if (attempt < retries) {
                    delay(delayMillis * attempt)
                }
            }
        }
        throw lastException ?: Exception("La consulta a la API falló tras $retries intentos.")
    }

    // --- Helper to convert league IDs to FD codes ---
    fun mapLeagueIdToCode(leagueId: Int): String {
        return when (leagueId) {
            39 -> "PL"      // Premier League
            140 -> "PD"     // La Liga
            135 -> "SA"     // Serie A
            78 -> "BL1"    // Bundesliga
            61 -> "FL1"    // Ligue 1
            2 -> "CL"      // Champions League
            94 -> "DED"    // Eredivisie
            98 -> "PPL"    // Primeira Liga
            71 -> "BSA"    // Campeonato Brasileiro Série A
            else -> "PL"   // Default
        }
    }

    private fun parseUtcToEpoch(utcDate: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(utcDate)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    // --- Mapping Match to FixtureContainer ---
    private fun FDMatch.toFixtureContainer(): FixtureContainer {
        val statusShort = when (status) {
            "FINISHED" -> "FT"
            "LIVE", "IN_PLAY" -> "1H"
            "PAUSED" -> "HT"
            "POSTPONED" -> "PST"
            "CANCELLED" -> "CAN"
            else -> "NS"
        }
        
        val statusLong = when (status) {
            "FINISHED" -> "Partido Terminado"
            "LIVE", "IN_PLAY" -> "En Juego"
            "PAUSED" -> "Medio Tiempo"
            "POSTPONED" -> "Postpuesto"
            "CANCELLED" -> "Cancelado"
            else -> "No Iniciado"
        }

        val mappedFixture = FixtureInfo(
            id = id,
            referee = referees?.firstOrNull()?.name,
            timezone = "UTC",
            date = utcDate,
            timestamp = parseUtcToEpoch(utcDate),
            venue = null,
            status = StatusInfo(
                long = statusLong,
                short = statusShort,
                elapsed = if (statusShort == "FT") 90 else null
            )
        )

        val mappedLeague = LeagueInfo(
            id = competition?.id ?: 0,
            name = competition?.name ?: "",
            logo = competition?.emblem ?: "",
            season = 2026
        )

        val mappedTeams = TeamsInfo(
            home = TeamInfo(
                id = homeTeam.id,
                name = homeTeam.shortName ?: homeTeam.name,
                logo = homeTeam.crest ?: "",
                winner = when (score?.winner) {
                    "HOME_TEAM" -> true
                    "AWAY_TEAM" -> false
                    else -> null
                }
            ),
            away = TeamInfo(
                id = awayTeam.id,
                name = awayTeam.shortName ?: awayTeam.name,
                logo = awayTeam.crest ?: "",
                winner = when (score?.winner) {
                    "AWAY_TEAM" -> true
                    "HOME_TEAM" -> false
                    else -> null
                }
            )
        )

        val mappedGoals = GoalsInfo(
            home = score?.fullTime?.home,
            away = score?.fullTime?.away
        )

        val mappedScore = ScoreInfo(
            halftime = GoalsInfo(
                home = score?.halfTime?.home,
                away = score?.halfTime?.away
            ),
            fulltime = GoalsInfo(
                home = score?.fullTime?.home,
                away = score?.fullTime?.away
            )
        )

        return FixtureContainer(
            fixture = mappedFixture,
            league = mappedLeague,
            teams = mappedTeams,
            goals = mappedGoals,
            score = mappedScore
        )
    }

    // --- Matches / Fixtures with Caching ---
    suspend fun getLiveMatches(): List<FixtureContainer> {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val matches = getMatchesByDate(todayStr)
        return matches.filter {
            it.fixture.status.short in listOf("1H", "2H", "HT", "LIVE", "IN_PLAY")
        }
    }

    suspend fun getMatchesByDate(dateStr: String): List<FixtureContainer> {
        Log.d(TAG, "Fetching matches for date $dateStr")
        val tokenToUse = if (apiFootballKey.isNotBlank() && apiFootballKey.length > 5) apiFootballKey else null
        return try {
            val response = safeApiCallWithRetry {
                fdApi.getMatchesByDate(tokenToUse, dateStr, dateStr)
            }
            val results = response.matches?.map { it.toFixtureContainer() } ?: emptyList()
            
            // Cache to Database
            if (results.isNotEmpty()) {
                val adapter = moshi.adapter(FixtureContainer::class.java)
                val cached = results.map { container ->
                    CachedFixture(
                        id = container.fixture.id,
                        dateStr = dateStr,
                        rawJson = adapter.toJson(container)
                    )
                }
                footballDao.insertFixtures(cached)
            }
            results
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch matches for $dateStr from internet, using local cache", e)
            val cachedList = footballDao.getFixturesByDate(dateStr)
            if (cachedList.isNotEmpty()) {
                val adapter = moshi.adapter(FixtureContainer::class.java)
                cachedList.mapNotNull {
                    try {
                        adapter.fromJson(it.rawJson)
                    } catch (ex: Exception) {
                        null
                    }
                }
            } else {
                emptyList()
            }
        }
    }

    suspend fun getFixtureDetails(id: Int): FixtureContainer? {
        Log.d(TAG, "Fetching fixture details for id $id")
        val tokenToUse = if (apiFootballKey.isNotBlank() && apiFootballKey.length > 5) apiFootballKey else null
        return try {
            val response = safeApiCallWithRetry {
                fdApi.getMatchDetails(tokenToUse, id)
            }
            val mapped = response.toFixtureContainer()
            
            // Query TheSportsDB to complement venue & team information
            val tsdbResult = getTeamDetails(mapped.teams.home.id)
            val enriched = if (tsdbResult != null) {
                mapped.copy(
                    fixture = mapped.fixture.copy(venue = tsdbResult.venue)
                )
            } else mapped

            footballDao.insertFixture(CachedFixture(id, "", moshi.adapter(FixtureContainer::class.java).toJson(enriched)))
            enriched
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get fixture details from internet, checking cache", e)
            val cached = footballDao.getFixtureById(id)
            if (cached != null) {
                moshi.adapter(FixtureContainer::class.java).fromJson(cached.rawJson)
            } else {
                null
            }
        }
    }

    // --- Standings with Caching ---
    suspend fun getStandings(leagueId: Int, season: Int): List<StandingItem> {
        val code = mapLeagueIdToCode(leagueId)
        val cacheKey = "${leagueId}_${season}"
        Log.d(TAG, "Fetching standings for league $code, season $season")
        val tokenToUse = if (apiFootballKey.isNotBlank() && apiFootballKey.length > 5) apiFootballKey else null
        return try {
            val response = safeApiCallWithRetry {
                fdApi.getStandings(tokenToUse, code)
            }
            val tableRows = response.standings?.firstOrNull { it.type == "TOTAL" }?.table ?: emptyList()
            val mappedList = tableRows.map { row ->
                StandingItem(
                    rank = row.position,
                    team = TeamShort(id = row.team.id, name = row.team.shortName ?: row.team.name, logo = row.team.crest),
                    points = row.points,
                    goalsDiff = row.goalDifference,
                    form = row.form,
                    all = StandingStats(
                        played = row.playedGames,
                        win = row.won,
                        draw = row.draw,
                        lose = row.lost,
                        goals = GoalsStats(row.goalsFor, row.goalsAgainst)
                    )
                )
            }
            
            val rawJson = moshi.adapter<List<StandingItem>>(
                Types.newParameterizedType(List::class.java, StandingItem::class.java)
            ).toJson(mappedList)
            footballDao.insertStandings(CachedStandings(cacheKey, rawJson))
            mappedList
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get standings, returning cached", e)
            val cached = footballDao.getStandings(cacheKey)
            if (cached != null) {
                moshi.adapter<List<StandingItem>>(
                    Types.newParameterizedType(List::class.java, StandingItem::class.java)
                ).fromJson(cached.rawJson) ?: emptyList()
            } else {
                emptyList()
            }
        }
    }

    // --- Top Scorers & Assists with Caching ---
    suspend fun getTopScorers(leagueId: Int, season: Int): List<TopScorerContainer> {
        val code = mapLeagueIdToCode(leagueId)
        val cacheKey = "${leagueId}_${season}_scorers"
        Log.d(TAG, "Fetching top scorers for league $code, season $season")
        val tokenToUse = if (apiFootballKey.isNotBlank() && apiFootballKey.length > 5) apiFootballKey else null
        return try {
            val response = safeApiCallWithRetry {
                fdApi.getScorers(tokenToUse, code)
            }
            val mappedList = response.scorers?.map { scorer ->
                TopScorerContainer(
                    player = PlayerStatsInfo(
                        id = scorer.player.id,
                        name = scorer.player.name,
                        nationality = scorer.player.nationality,
                        photo = "https://www.thesportsdb.com/images/media/player/thumb/placeholder.jpg"
                    ),
                    statistics = listOf(
                        PlayerStatisticsItem(
                          team = TeamShort(id = scorer.team.id, name = scorer.team.shortName ?: scorer.team.name, logo = scorer.team.crest),
                          goals = PlayerGoalsStats(total = scorer.goals, assists = scorer.assists ?: 0)
                        )
                    )
                )
            } ?: emptyList()
            
            val rawJson = moshi.adapter<List<TopScorerContainer>>(
                Types.newParameterizedType(List::class.java, TopScorerContainer::class.java)
            ).toJson(mappedList)
            footballDao.insertTopScorers(CachedTopScorers(cacheKey, rawJson))
            mappedList
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get top scorers, returning cached", e)
            val cached = footballDao.getTopScorers(cacheKey)
            if (cached != null) {
                moshi.adapter<List<TopScorerContainer>>(
                    Types.newParameterizedType(List::class.java, TopScorerContainer::class.java)
                ).fromJson(cached.rawJson) ?: emptyList()
            } else {
                emptyList()
            }
        }
    }

    suspend fun getTopAssists(leagueId: Int, season: Int): List<TopScorerContainer> {
        val scorers = getTopScorers(leagueId, season)
        return scorers.filter { (it.statistics.firstOrNull()?.goals?.assists ?: 0) > 0 }
            .sortedByDescending { it.statistics.firstOrNull()?.goals?.assists ?: 0 }
    }

    // --- Team & Player details via TheSportsDB ---
    fun isTeamNational(teamName: String, country: String?, league: String?): Boolean {
        if (country == null) return false
        val cleanTeam = teamName.lowercase().trim()
        val cleanCountry = country.lowercase().trim()
        return cleanTeam == cleanCountry ||
                cleanTeam == "$cleanCountry national team" ||
                cleanTeam == "selección de $cleanCountry" ||
                cleanTeam == "selección de fútbol de $cleanCountry" ||
                cleanTeam.contains("national team") ||
                cleanTeam.contains("selección de") ||
                league?.lowercase()?.contains("cup") == true ||
                league?.lowercase()?.contains("nations") == true ||
                league?.lowercase()?.contains("copa américa") == true ||
                league?.lowercase()?.contains("euro") == true ||
                league?.lowercase()?.contains("world cup") == true
    }

    suspend fun searchTeams(query: String): List<TeamContainer> {
        Log.d(TAG, "Searching teams with query: $query")
        return try {
            val response = tsdbApi.searchTeams(query)
            response.teams?.map { team ->
                TeamContainer(
                    team = TeamDetailInfo(
                        id = team.idTeam.toIntOrNull() ?: 0,
                        name = team.strTeam,
                        code = team.strTeamShort,
                        country = team.strCountry,
                        founded = team.intFormedYear?.toIntOrNull(),
                        national = isTeamNational(team.strTeam, team.strCountry, team.strLeague),
                        logo = team.strTeamBadge ?: team.strTeamLogo ?: ""
                    ),
                    venue = VenueInfo(
                        name = team.strStadium,
                        city = team.strStadiumLocation
                    )
                )
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to search teams in TheSportsDB", e)
            emptyList()
        }
    }

    suspend fun getTeamDetails(teamId: Int): TeamContainer? {
        Log.d(TAG, "Getting team details for id: $teamId")
        return try {
            val response = tsdbApi.lookupTeam(teamId.toString())
            response.teams?.firstOrNull()?.let { team ->
                TeamContainer(
                    team = TeamDetailInfo(
                        id = team.idTeam.toIntOrNull() ?: teamId,
                        name = team.strTeam,
                        code = team.strTeamShort,
                        country = team.strCountry,
                        founded = team.intFormedYear?.toIntOrNull(),
                        national = isTeamNational(team.strTeam, team.strCountry, team.strLeague),
                        logo = team.strTeamBadge ?: team.strTeamLogo ?: ""
                    ),
                    venue = VenueInfo(
                        name = team.strStadium,
                        city = team.strStadiumLocation
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get team details from TheSportsDB", e)
            null
        }
    }

    suspend fun getTeamPlayers(teamId: Int, season: Int = 2025): List<TopScorerContainer> {
        Log.d(TAG, "Getting team players for team: $teamId")
        return try {
            val response = tsdbApi.lookupTeamPlayers(teamId.toString())
            response.player?.map { p ->
                TopScorerContainer(
                    player = PlayerStatsInfo(
                        id = p.idPlayer.toIntOrNull() ?: 0,
                        name = p.strPlayer,
                        nationality = p.strNationality,
                        photo = p.strCutout ?: p.strThumb,
                        age = p.dateBorn?.let { calculateAge(it) }
                    ),
                    statistics = listOf(
                        PlayerStatisticsItem(
                            games = PlayerGamesStats(position = p.strPosition),
                            cards = PlayerCardsStats(yellow = 0, red = 0)
                        )
                    )
                )
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get team players from TheSportsDB", e)
            emptyList()
        }
    }

    private fun calculateAge(dateBornStr: String): Int? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val born = sdf.parse(dateBornStr) ?: return null
            val today = Calendar.getInstance()
            val birth = Calendar.getInstance().apply { time = born }
            var age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
            if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
                age--
            }
            age
        } catch (e: Exception) {
            null
        }
    }

    // --- Leagues/Competitions ---
    suspend fun getLeagues(): List<LeagueResponseItem> {
        val cacheKey = "all_leagues"
        Log.d(TAG, "Fetching leagues from Football-Data.org")
        val tokenToUse = if (apiFootballKey.isNotBlank() && apiFootballKey.length > 5) apiFootballKey else null
        return try {
            val response = safeApiCallWithRetry {
                fdApi.getCompetitions(tokenToUse)
            }
            val mappedList = response.competitions?.map { comp ->
                val ourId = when (comp.code) {
                    "PL" -> 39
                    "PD" -> 140
                    "SA" -> 135
                    "BL1" -> 78
                    "FL1" -> 61
                    "CL" -> 2
                    "DED" -> 94
                    "PPL" -> 98
                    "BSA" -> 71
                    else -> comp.id
                }
                LeagueResponseItem(
                    league = LeagueDetail(
                        id = ourId,
                        name = comp.name,
                        logo = comp.emblem ?: ""
                    ),
                    seasons = listOf(
                        SeasonDetail(year = 2026, current = true)
                    )
                )
            } ?: emptyList()
            
            val filtered = mappedList.filter { 
                it.league.id in listOf(39, 140, 135, 78, 61, 2, 94, 98, 71)
            }
            
            val rawJson = moshi.adapter<List<LeagueResponseItem>>(
                Types.newParameterizedType(List::class.java, LeagueResponseItem::class.java)
            ).toJson(filtered)
            footballDao.insertLeagues(CachedLeagues(cacheKey, rawJson))
            filtered
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get leagues, returning cached", e)
            val cached = footballDao.getLeagues()
            if (cached != null) {
                moshi.adapter<List<LeagueResponseItem>>(
                    Types.newParameterizedType(List::class.java, LeagueResponseItem::class.java)
                ).fromJson(cached.rawJson) ?: emptyList()
            } else {
                listOf(
                    LeagueResponseItem(LeagueDetail(39, "Premier League", logo = "https://crests.thesportsdb.com/images/media/league/badge/all_leagues.png"), seasons = listOf(SeasonDetail(2026, current = true))),
                    LeagueResponseItem(LeagueDetail(140, "La Liga", logo = "https://crests.thesportsdb.com/images/media/league/badge/all_leagues.png"), seasons = listOf(SeasonDetail(2026, current = true))),
                    LeagueResponseItem(LeagueDetail(135, "Serie A", logo = "https://crests.thesportsdb.com/images/media/league/badge/all_leagues.png"), seasons = listOf(SeasonDetail(2026, current = true))),
                    LeagueResponseItem(LeagueDetail(78, "Bundesliga", logo = "https://crests.thesportsdb.com/images/media/league/badge/all_leagues.png"), seasons = listOf(SeasonDetail(2026, current = true)))
                )
            }
        }
    }

    // --- Head-to-Head fallback from Internet ---
    suspend fun getHeadToHead(teamId1: Int, teamId2: Int): List<FixtureContainer> {
        Log.d(TAG, "Getting Head to Head for $teamId1 and $teamId2")
        val tokenToUse = if (apiFootballKey.isNotBlank() && apiFootballKey.length > 5) apiFootballKey else null
        return try {
            val response = fdApi.getTeamMatches(tokenToUse, teamId1)
            val filtered = response.matches?.filter { match ->
                (match.homeTeam.id == teamId1 && match.awayTeam.id == teamId2) ||
                (match.homeTeam.id == teamId2 && match.awayTeam.id == teamId1)
            } ?: emptyList()
            filtered.map { it.toFixtureContainer() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get head-to-head matches", e)
            emptyList()
        }
    }

    // --- Gemini AI Assistant Integration ---
    suspend fun askJarvis(prompt: String, contextData: String): String {
        val apiKeyToUse = geminiApiKey
        val finalPrompt = """
            Eres JARVIS, el analista de fútbol con Inteligencia Artificial más avanzado del mundo.
            Tu misión es analizar, resumir, explicar estadísticas, comparar jugadores/equipos o dar predicciones basadas ÚNICAMENTE en datos futbolísticos reales proporcionados en este contexto.
            NUNCA inventes resultados, estadísticas, jugadores, partidos ni fechas. Si no conoces un dato, admítelo y ofrece explicar el contexto disponible de manera premium y profesional.

            Contexto del partido o torneos actuales:
            $contextData

            Pregunta del usuario:
            $prompt

            Responde en español de forma sumamente premium, elegante, técnica, futbolística, utilizando terminología avanzada (por ejemplo: bloques bajos, transiciones rápidas, xG, etc.), con un diseño conversacional futurista y limpio.
        """.trimIndent()

        try {
            val request = GeminiRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = finalPrompt)))
                )
            )
            val geminiApi: GeminiApiService = org.koin.core.context.GlobalContext.get().get()
            val response = geminiApi.generateContent(apiKeyToUse, request)
            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                return reply
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API call failed", e)
            return "Lo siento, ha ocurrido un error al procesar la consulta cognitiva de JARVIS: ${e.localizedMessage}"
        }
        return "Lo siento, no he podido obtener una respuesta válida de JARVIS en este momento."
    }

    // --- Diagnostics of Token ---
    suspend fun checkApiStatus(customApiKey: String): DiagnosticResult {
        return try {
            val response = fdApi.getCompetitions(customApiKey)
            DiagnosticResult(
                statusCode = 200,
                rawJson = "Conexión Exitosa. Se obtuvieron ${response.competitions?.size ?: 0} competiciones activas.",
                requestsCurrent = 0,
                requestsLimit = 100,
                rateLimitLimitHeader = "100",
                rateLimitRemainingHeader = "99",
                isSuccessful = true,
                errorMessage = null
            )
        } catch (e: Exception) {
            DiagnosticResult(
                statusCode = 0,
                rawJson = "",
                requestsCurrent = null,
                requestsLimit = null,
                rateLimitLimitHeader = null,
                rateLimitRemainingHeader = null,
                isSuccessful = false,
                errorMessage = e.localizedMessage ?: "Error de Conexión"
            )
        }
    }

    // --- Favorites Logic with Room ---
    suspend fun getFavoriteMatches(): List<FixtureContainer> {
        return try {
            val dbList = footballDao.getAllFavoriteMatches()
            val adapter = moshi.adapter(FixtureContainer::class.java)
            dbList.mapNotNull {
                try {
                    adapter.fromJson(it.rawJson)
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting favorite matches from DB", e)
            emptyList()
        }
    }

    suspend fun addFavoriteMatch(container: FixtureContainer) {
        try {
            val adapter = moshi.adapter(FixtureContainer::class.java)
            val json = adapter.toJson(container)
            val fav = FavoriteMatch(
                id = container.fixture.id,
                homeTeamName = container.teams.home.name,
                awayTeamName = container.teams.away.name,
                rawJson = json
            )
            footballDao.insertFavoriteMatch(fav)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding favorite match to DB", e)
        }
    }

    suspend fun removeFavoriteMatch(id: Int) {
        try {
            footballDao.deleteFavoriteMatch(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error removing favorite match from DB", e)
        }
    }

    suspend fun isFavoriteMatch(id: Int): Boolean {
        return try {
            footballDao.isFavoriteMatch(id)
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getFavoriteTeams(): List<TeamDetailInfo> {
        return try {
            val dbList = footballDao.getAllFavoriteTeams()
            dbList.map {
                TeamDetailInfo(
                    id = it.id,
                    name = it.name,
                    logo = it.logo,
                    country = it.country
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting favorite teams from DB", e)
            emptyList()
        }
    }

    suspend fun addFavoriteTeam(team: TeamDetailInfo) {
        try {
            val fav = FavoriteTeam(
                id = team.id,
                name = team.name,
                logo = team.logo,
                country = team.country
            )
            footballDao.insertFavoriteTeam(fav)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding favorite team to DB", e)
        }
    }

    suspend fun removeFavoriteTeam(id: Int) {
        try {
            footballDao.deleteFavoriteTeam(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error removing favorite team from DB", e)
        }
    }

    suspend fun isFavoriteTeam(id: Int): Boolean {
        return try {
            footballDao.isFavoriteTeam(id)
        } catch (e: Exception) {
            false
        }
    }
}
