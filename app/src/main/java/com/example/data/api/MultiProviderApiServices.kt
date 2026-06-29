package com.example.data.api

import com.squareup.moshi.JsonClass
import retrofit2.http.*

// --- Football-Data.org Models ---
@JsonClass(generateAdapter = true)
data class FDCompetitionsResponse(
    val count: Int? = null,
    val competitions: List<FDCompetition>? = null
)

@JsonClass(generateAdapter = true)
data class FDCompetition(
    val id: Int,
    val name: String,
    val code: String? = null,
    val emblem: String? = null,
    val type: String? = null
)

@JsonClass(generateAdapter = true)
data class FDMatchesResponse(
    val matches: List<FDMatch>? = null
)

@JsonClass(generateAdapter = true)
data class FDMatch(
    val id: Int,
    val utcDate: String,
    val status: String,
    val matchday: Int? = null,
    val stage: String? = null,
    val lastUpdated: String? = null,
    val homeTeam: FDTeamShort,
    val awayTeam: FDTeamShort,
    val score: FDScore? = null,
    val competition: FDCompetition? = null,
    val referees: List<FDReferee>? = null
)

@JsonClass(generateAdapter = true)
data class FDTeamShort(
    val id: Int,
    val name: String,
    val shortName: String? = null,
    val tla: String? = null,
    val crest: String? = null
)

@JsonClass(generateAdapter = true)
data class FDScore(
    val winner: String? = null,
    val duration: String? = null,
    val fullTime: FDTimeScore? = null,
    val halfTime: FDTimeScore? = null
)

@JsonClass(generateAdapter = true)
data class FDTimeScore(
    val home: Int? = null,
    val away: Int? = null
)

@JsonClass(generateAdapter = true)
data class FDReferee(
    val id: Int? = null,
    val name: String? = null,
    val type: String? = null,
    val nationality: String? = null
)

@JsonClass(generateAdapter = true)
data class FDStandingsResponse(
    val competition: FDCompetition? = null,
    val season: FDSeason? = null,
    val standings: List<FDStandingGroup>? = null
)

@JsonClass(generateAdapter = true)
data class FDSeason(
    val id: Int? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val currentMatchday: Int? = null,
    val winner: FDTeamShort? = null
)

@JsonClass(generateAdapter = true)
data class FDStandingGroup(
    val stage: String? = null,
    val type: String? = null,
    val group: String? = null,
    val table: List<FDStandingRow>? = null
)

@JsonClass(generateAdapter = true)
data class FDStandingRow(
    val position: Int,
    val team: FDTeamShort,
    val playedGames: Int,
    val form: String? = null,
    val won: Int,
    val draw: Int,
    val lost: Int,
    val points: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int
)

@JsonClass(generateAdapter = true)
data class FDScorersResponse(
    val competition: FDCompetition? = null,
    val scorers: List<FDScorer>? = null
)

@JsonClass(generateAdapter = true)
data class FDScorer(
    val player: FDPlayerShort,
    val team: FDTeamShort,
    val goals: Int,
    val assists: Int? = null,
    val playedMatches: Int? = null
)

@JsonClass(generateAdapter = true)
data class FDPlayerShort(
    val id: Int,
    val name: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val dateOfBirth: String? = null,
    val nationality: String? = null,
    val position: String? = null,
    val shirtNumber: Int? = null
)

// --- TheSportsDB Models ---
@JsonClass(generateAdapter = true)
data class TSDBTeamsResponse(
    val teams: List<TSDBTeam>? = null
)

@JsonClass(generateAdapter = true)
data class TSDBTeam(
    val idTeam: String,
    val strTeam: String,
    val strTeamShort: String? = null,
    val strAlternate: String? = null,
    val intFormedYear: String? = null,
    val strLeague: String? = null,
    val strStadium: String? = null,
    val strStadiumThumb: String? = null,
    val strStadiumDescription: String? = null,
    val strStadiumLocation: String? = null,
    val intStadiumCapacity: String? = null,
    val strWebsite: String? = null,
    val strTeamBadge: String? = null,
    val strTeamJersey: String? = null,
    val strTeamLogo: String? = null,
    val strDescriptionES: String? = null,
    val strDescriptionEN: String? = null,
    val strCountry: String? = null
)

@JsonClass(generateAdapter = true)
data class TSDBPlayersResponse(
    val player: List<TSDBPlayer>? = null
)

@JsonClass(generateAdapter = true)
data class TSDBPlayer(
    val idPlayer: String,
    val idTeam: String? = null,
    val strPlayer: String,
    val strTeam: String? = null,
    val strNationality: String? = null,
    val strPosition: String? = null,
    val dateBorn: String? = null,
    val strBirthLocation: String? = null,
    val strHeight: String? = null,
    val strWeight: String? = null,
    val strDescriptionES: String? = null,
    val strDescriptionEN: String? = null,
    val strThumb: String? = null,
    val strCutout: String? = null,
    val strBanner: String? = null,
    val strNumber: String? = null
)

interface FootballDataApiService {
    @GET("competitions")
    suspend fun getCompetitions(
        @Header("X-Auth-Token") token: String?
    ): FDCompetitionsResponse

    @GET("matches")
    suspend fun getMatchesByDate(
        @Header("X-Auth-Token") token: String?,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): FDMatchesResponse

    @GET("matches/{matchId}")
    suspend fun getMatchDetails(
        @Header("X-Auth-Token") token: String?,
        @Path("matchId") matchId: Int
    ): FDMatch

    @GET("competitions/{competitionId}/standings")
    suspend fun getStandings(
        @Header("X-Auth-Token") token: String?,
        @Path("competitionId") competitionId: String
    ): FDStandingsResponse

    @GET("competitions/{competitionId}/scorers")
    suspend fun getScorers(
        @Header("X-Auth-Token") token: String?,
        @Path("competitionId") competitionId: String
    ): FDScorersResponse

    @GET("teams/{teamId}")
    suspend fun getTeamDetails(
        @Header("X-Auth-Token") token: String?,
        @Path("teamId") teamId: Int
    ): FDTeamShort

    @GET("teams/{teamId}/matches")
    suspend fun getTeamMatches(
        @Header("X-Auth-Token") token: String?,
        @Path("teamId") teamId: Int,
        @Query("status") status: String? = null
    ): FDMatchesResponse
}

interface TheSportsDbApiService {
    @GET("searchteams.php")
    suspend fun searchTeams(
        @Query("t") teamName: String
    ): TSDBTeamsResponse

    @GET("lookupteam.php")
    suspend fun lookupTeam(
        @Query("id") teamId: String
    ): TSDBTeamsResponse

    @GET("lookup_all_players.php")
    suspend fun lookupTeamPlayers(
        @Query("id") teamId: String
    ): TSDBPlayersResponse

    @GET("lookupplayer.php")
    suspend fun lookupPlayer(
        @Query("id") playerId: String
    ): TSDBPlayersResponse
}
