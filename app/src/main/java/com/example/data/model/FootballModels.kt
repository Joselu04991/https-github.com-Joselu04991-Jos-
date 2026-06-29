package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FootballResponse<T>(
    val response: List<T>?,
    val errors: Any? = null
)

@JsonClass(generateAdapter = true)
data class FixtureContainer(
    val fixture: FixtureInfo = FixtureInfo(),
    val league: LeagueInfo = LeagueInfo(),
    val teams: TeamsInfo = TeamsInfo(),
    val goals: GoalsInfo = GoalsInfo(),
    val score: ScoreInfo? = null,
    val events: List<EventInfo>? = null,
    val lineups: List<LineupInfo>? = null,
    val statistics: List<TeamStatistics>? = null
)

@JsonClass(generateAdapter = true)
data class FixtureInfo(
    val id: Int = 0,
    val referee: String? = null,
    val timezone: String? = null,
    val date: String = "",
    val timestamp: Long = 0L,
    val venue: VenueInfo? = null,
    val status: StatusInfo = StatusInfo()
)

@JsonClass(generateAdapter = true)
data class VenueInfo(
    val id: Int? = null,
    val name: String? = null,
    val city: String? = null
)

@JsonClass(generateAdapter = true)
data class StatusInfo(
    val long: String = "",
    val short: String = "",
    val elapsed: Int? = null
)

@JsonClass(generateAdapter = true)
data class LeagueInfo(
    val id: Int = 0,
    val name: String = "",
    val country: String = "",
    val logo: String = "",
    val flag: String? = null,
    val season: Int = 0,
    val round: String? = null
)

@JsonClass(generateAdapter = true)
data class TeamsInfo(
    val home: TeamInfo = TeamInfo(),
    val away: TeamInfo = TeamInfo()
)

@JsonClass(generateAdapter = true)
data class TeamInfo(
    val id: Int = 0,
    val name: String = "",
    val logo: String = "",
    val winner: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class GoalsInfo(
    val home: Int? = null,
    val away: Int? = null
)

@JsonClass(generateAdapter = true)
data class ScoreInfo(
    val halftime: GoalsInfo? = null,
    val fulltime: GoalsInfo? = null,
    val extratime: GoalsInfo? = null,
    val penalty: GoalsInfo? = null
)

@JsonClass(generateAdapter = true)
data class EventInfo(
    val time: EventTime = EventTime(),
    val team: TeamShort = TeamShort(),
    val player: PlayerShort = PlayerShort(),
    val assist: PlayerShort? = null,
    val type: String = "",
    val detail: String? = null,
    val comments: String? = null
)

@JsonClass(generateAdapter = true)
data class EventTime(
    val elapsed: Int = 0,
    val extra: Int? = null
)

@JsonClass(generateAdapter = true)
data class TeamShort(
    val id: Int = 0,
    val name: String = "",
    val logo: String? = null
)

@JsonClass(generateAdapter = true)
data class PlayerShort(
    val id: Int? = null,
    val name: String? = null
)

@JsonClass(generateAdapter = true)
data class LineupInfo(
    val team: TeamShort = TeamShort(),
    val coach: CoachInfo? = null,
    val formation: String? = null,
    val startXI: List<PlayerLineup>? = null,
    val substitutes: List<PlayerLineup>? = null
)

@JsonClass(generateAdapter = true)
data class CoachInfo(
    val id: Int? = null,
    val name: String? = null,
    val photo: String? = null
)

@JsonClass(generateAdapter = true)
data class PlayerLineup(
    val player: PlayerLineupDetail = PlayerLineupDetail()
)

@JsonClass(generateAdapter = true)
data class PlayerLineupDetail(
    val id: Int = 0,
    val name: String = "",
    val number: Int = 0,
    val pos: String? = null,
    val grid: String? = null
)

@JsonClass(generateAdapter = true)
data class TeamStatistics(
    val team: TeamShort = TeamShort(),
    val statistics: List<StatisticItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class StatisticItem(
    val type: String = "",
    val value: Any? = null
)

@JsonClass(generateAdapter = true)
data class StandingsContainer(
    val league: LeagueStandingsInfo = LeagueStandingsInfo()
)

@JsonClass(generateAdapter = true)
data class LeagueStandingsInfo(
    val id: Int = 0,
    val name: String = "",
    val country: String = "",
    val logo: String = "",
    val flag: String? = null,
    val season: Int = 0,
    val standings: List<List<StandingItem>>? = null
)

@JsonClass(generateAdapter = true)
data class StandingItem(
    val rank: Int = 0,
    val team: TeamShort = TeamShort(),
    val points: Int = 0,
    val goalsDiff: Int = 0,
    val group: String? = null,
    val form: String? = null,
    val status: String? = null,
    val all: StandingStats = StandingStats(),
    val update: String? = null
)

@JsonClass(generateAdapter = true)
data class StandingStats(
    val played: Int = 0,
    val win: Int = 0,
    val draw: Int = 0,
    val lose: Int = 0,
    val goals: GoalsStats = GoalsStats()
)

@JsonClass(generateAdapter = true)
data class GoalsStats(
    @Json(name = "for") val `for`: Int = 0,
    val against: Int = 0
)

@JsonClass(generateAdapter = true)
data class TopScorerContainer(
    val player: PlayerStatsInfo = PlayerStatsInfo(),
    val statistics: List<PlayerStatisticsItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class PlayerStatsInfo(
    val id: Int = 0,
    val name: String = "",
    val firstname: String? = null,
    val lastname: String? = null,
    val age: Int? = null,
    val birth: BirthInfo? = null,
    val nationality: String? = null,
    val height: String? = null,
    val weight: String? = null,
    val injured: Boolean? = null,
    val photo: String? = null
)

@JsonClass(generateAdapter = true)
data class BirthInfo(
    val date: String? = null,
    val place: String? = null,
    val country: String? = null
)

@JsonClass(generateAdapter = true)
data class PlayerStatisticsItem(
    val team: TeamShort = TeamShort(),
    val league: LeagueShort? = null,
    val games: PlayerGamesStats? = null,
    val goals: PlayerGoalsStats? = null,
    val cards: PlayerCardsStats? = null
)

@JsonClass(generateAdapter = true)
data class LeagueShort(
    val id: Int = 0,
    val name: String = "",
    val country: String? = null,
    val logo: String? = null,
    val season: Int? = null
)

@JsonClass(generateAdapter = true)
data class PlayerGamesStats(
    val appearances: Int? = null,
    val minutes: Int? = null,
    val position: String? = null,
    val rating: String? = null
)

@JsonClass(generateAdapter = true)
data class PlayerGoalsStats(
    val total: Int? = null,
    val assists: Int? = null
)

@JsonClass(generateAdapter = true)
data class PlayerCardsStats(
    val yellow: Int? = null,
    val yellowred: Int? = null,
    val red: Int? = null
)

@JsonClass(generateAdapter = true)
data class TeamContainer(
    val team: TeamDetailInfo = TeamDetailInfo(),
    val venue: VenueInfo? = null
)

@JsonClass(generateAdapter = true)
data class TeamDetailInfo(
    val id: Int = 0,
    val name: String = "",
    val code: String? = null,
    val country: String? = null,
    val founded: Int? = null,
    val national: Boolean = false,
    val logo: String = ""
)

@JsonClass(generateAdapter = true)
data class LeagueResponseItem(
    val league: LeagueDetail = LeagueDetail(),
    val country: CountryDetail = CountryDetail(),
    val seasons: List<SeasonDetail> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LeagueDetail(
    val id: Int = 0,
    val name: String = "",
    val type: String? = null,
    val logo: String = ""
)

@JsonClass(generateAdapter = true)
data class CountryDetail(
    val name: String = "",
    val code: String? = null,
    val flag: String? = null
)

@JsonClass(generateAdapter = true)
data class SeasonDetail(
    val year: Int = 0,
    val start: String = "",
    val end: String = "",
    val current: Boolean = false
)
