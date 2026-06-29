package com.example.data.db

import android.content.Context
import androidx.room.*

@Entity(tableName = "cached_fixtures")
data class CachedFixture(
    @PrimaryKey val id: Int,
    val dateStr: String, // YYYY-MM-DD
    val rawJson: String
)

@Entity(tableName = "cached_standings")
data class CachedStandings(
    @PrimaryKey val leagueSeasonKey: String, // e.g. "leagueId_season"
    val rawJson: String
)

@Entity(tableName = "cached_top_scorers")
data class CachedTopScorers(
    @PrimaryKey val leagueSeasonKey: String, // e.g. "leagueId_season"
    val rawJson: String
)

@Entity(tableName = "cached_top_assists")
data class CachedTopAssists(
    @PrimaryKey val leagueSeasonKey: String, // e.g. "leagueId_season"
    val rawJson: String
)

@Entity(tableName = "cached_leagues")
data class CachedLeagues(
    @PrimaryKey val cacheKey: String = "all_leagues",
    val rawJson: String
)

@Entity(tableName = "cached_news")
data class CachedNews(
    @PrimaryKey val cacheKey: String = "soccer_news",
    val rawJson: String
)

@Entity(tableName = "cached_countries")
data class CachedCountry(
    @PrimaryKey val countryName: String,
    val flagUrl: String,
    val officialName: String,
    val code: String
)

@Entity(tableName = "favorite_matches")
data class FavoriteMatch(
    @PrimaryKey val id: Int,
    val homeTeamName: String,
    val awayTeamName: String,
    val rawJson: String
)

@Entity(tableName = "favorite_teams")
data class FavoriteTeam(
    @PrimaryKey val id: Int,
    val name: String,
    val logo: String,
    val country: String? = null
)

@Dao
interface FootballDao {
    // Favorite Matches
    @Query("SELECT * FROM favorite_matches")
    suspend fun getAllFavoriteMatches(): List<FavoriteMatch>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteMatch(match: FavoriteMatch)

    @Query("DELETE FROM favorite_matches WHERE id = :id")
    suspend fun deleteFavoriteMatch(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_matches WHERE id = :id)")
    suspend fun isFavoriteMatch(id: Int): Boolean

    // Favorite Teams
    @Query("SELECT * FROM favorite_teams")
    suspend fun getAllFavoriteTeams(): List<FavoriteTeam>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteTeam(team: FavoriteTeam)

    @Query("DELETE FROM favorite_teams WHERE id = :id")
    suspend fun deleteFavoriteTeam(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_teams WHERE id = :id)")
    suspend fun isFavoriteTeam(id: Int): Boolean

    // Countries
    @Query("SELECT * FROM cached_countries WHERE countryName = :name")
    suspend fun getCountry(name: String): CachedCountry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountry(country: CachedCountry)

    // Fixtures
    @Query("SELECT * FROM cached_fixtures WHERE dateStr = :dateStr")
    suspend fun getFixturesByDate(dateStr: String): List<CachedFixture>

    @Query("SELECT * FROM cached_fixtures WHERE id = :id")
    suspend fun getFixtureById(id: Int): CachedFixture?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFixtures(fixtures: List<CachedFixture>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFixture(fixture: CachedFixture)

    // Standings
    @Query("SELECT * FROM cached_standings WHERE leagueSeasonKey = :key")
    suspend fun getStandings(key: String): CachedStandings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStandings(standings: CachedStandings)

    // Top Scorers
    @Query("SELECT * FROM cached_top_scorers WHERE leagueSeasonKey = :key")
    suspend fun getTopScorers(key: String): CachedTopScorers?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopScorers(topScorers: CachedTopScorers)

    // Top Assists
    @Query("SELECT * FROM cached_top_assists WHERE leagueSeasonKey = :key")
    suspend fun getTopAssists(key: String): CachedTopAssists?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopAssists(topAssists: CachedTopAssists)

    // Leagues
    @Query("SELECT * FROM cached_leagues WHERE cacheKey = :key")
    suspend fun getLeagues(key: String = "all_leagues"): CachedLeagues?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeagues(leagues: CachedLeagues)

    // News
    @Query("SELECT * FROM cached_news WHERE cacheKey = :key")
    suspend fun getNews(key: String = "soccer_news"): CachedNews?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: CachedNews)
}

@Database(
    entities = [
        CachedFixture::class,
        CachedStandings::class,
        CachedTopScorers::class,
        CachedTopAssists::class,
        CachedLeagues::class,
        CachedNews::class,
        CachedCountry::class,
        FavoriteMatch::class,
        FavoriteTeam::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun footballDao(): FootballDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "football_cache_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
