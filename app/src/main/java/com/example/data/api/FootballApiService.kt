package com.example.data.api

import com.example.data.model.*
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface FootballApiService {

    @GET("fixtures")
    suspend fun getLiveFixtures(
        @Header("x-apisports-key") apiKey: String,
        @Query("live") live: String = "all"
    ): FootballResponse<FixtureContainer>

    @GET("fixtures")
    suspend fun getFixturesByDate(
        @Header("x-apisports-key") apiKey: String,
        @Query("date") date: String,
        @Query("timezone") timezone: String? = null
    ): FootballResponse<FixtureContainer>

    @GET("fixtures")
    suspend fun getFixtureDetails(
        @Header("x-apisports-key") apiKey: String,
        @Query("id") fixtureId: Int
    ): FootballResponse<FixtureContainer>

    @GET("standings")
    suspend fun getStandings(
        @Header("x-apisports-key") apiKey: String,
        @Query("league") leagueId: Int,
        @Query("season") season: Int
    ): FootballResponse<StandingsContainer>

    @GET("players/topscorers")
    suspend fun getTopScorers(
        @Header("x-apisports-key") apiKey: String,
        @Query("league") leagueId: Int,
        @Query("season") season: Int
    ): FootballResponse<TopScorerContainer>

    @GET("players/topassists")
    suspend fun getTopAssists(
        @Header("x-apisports-key") apiKey: String,
        @Query("league") leagueId: Int,
        @Query("season") season: Int
    ): FootballResponse<TopScorerContainer>

    @GET("teams")
    suspend fun searchTeams(
        @Header("x-apisports-key") apiKey: String,
        @Query("search") query: String
    ): FootballResponse<TeamContainer>

    @GET("teams")
    suspend fun getTeamDetails(
        @Header("x-apisports-key") apiKey: String,
        @Query("id") teamId: Int
    ): FootballResponse<TeamContainer>

    @GET("players")
    suspend fun getTeamPlayers(
        @Header("x-apisports-key") apiKey: String,
        @Query("team") teamId: Int,
        @Query("season") season: Int
    ): FootballResponse<TopScorerContainer>

    @GET("leagues")
    suspend fun getLeagues(
        @Header("x-apisports-key") apiKey: String,
        @Query("current") current: String = "true"
    ): FootballResponse<LeagueResponseItem>

    @GET("fixtures/headtohead")
    suspend fun getHeadToHead(
        @Header("x-apisports-key") apiKey: String,
        @Query("h2h") h2h: String
    ): FootballResponse<FixtureContainer>

    @GET("status")
    suspend fun checkApiStatus(
        @Header("x-apisports-key") apiKey: String
    ): retrofit2.Response<okhttp3.ResponseBody>
}
