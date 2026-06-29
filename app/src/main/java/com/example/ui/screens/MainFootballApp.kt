package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.text.selection.SelectionContainer
import coil.request.ImageRequest
import com.example.data.model.*
import com.example.data.repository.FootballNotificationManager
import com.example.data.api.EncryptedKeysManager
import com.example.data.api.NetworkState
import com.example.data.api.ApiAuditLogger
import com.example.BuildConfig
import android.content.Context
import android.util.Log
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.theme.*
import com.example.viewmodel.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainFootballApp(viewModel: FootballViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isMatchesLoading by viewModel.isMatchesLoading.collectAsState()
    val isCompetitionsLoading by viewModel.isCompetitionsLoading.collectAsState()
    val isSearchLoading by viewModel.isSearchLoading.collectAsState()
    val isDetailsLoading by viewModel.isDetailsLoading.collectAsState()

    val selectedMatchDetail by viewModel.selectedMatchDetail.collectAsState()
    val selectedTeamDetail by viewModel.selectedTeamDetail.collectAsState()
    val selectedTeamSquad by viewModel.selectedTeamSquad.collectAsState()
    val selectedPlayerDetail by viewModel.selectedPlayerDetail.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = JarvisDeepBlue,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("main_bottom_nav")
            ) {
                NavigationBarItem(
                    selected = selectedTab == AppTab.MATCHES,
                    onClick = { viewModel.selectTab(AppTab.MATCHES) },
                    icon = { Icon(Icons.Filled.SportsSoccer, contentDescription = "Partidos") },
                    label = { Text("Partidos", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JarvisCyan,
                        selectedTextColor = JarvisCyan,
                        indicatorColor = JarvisBorder,
                        unselectedIconColor = JarvisTextSecondary,
                        unselectedTextColor = JarvisTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_matches")
                )
                NavigationBarItem(
                    selected = selectedTab == AppTab.COMPETITIONS,
                    onClick = { viewModel.selectTab(AppTab.COMPETITIONS) },
                    icon = { Icon(Icons.Filled.EmojiEvents, contentDescription = "Ligas") },
                    label = { Text("Ligas", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JarvisCyan,
                        selectedTextColor = JarvisCyan,
                        indicatorColor = JarvisBorder,
                        unselectedIconColor = JarvisTextSecondary,
                        unselectedTextColor = JarvisTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_competitions")
                )
                NavigationBarItem(
                    selected = selectedTab == AppTab.AI_ANALYST,
                    onClick = { viewModel.selectTab(AppTab.AI_ANALYST) },
                    icon = { Icon(Icons.Filled.Psychology, contentDescription = "JARVIS AI") },
                    label = { Text("JARVIS AI", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JarvisCyan,
                        selectedTextColor = JarvisCyan,
                        indicatorColor = JarvisBorder,
                        unselectedIconColor = JarvisTextSecondary,
                        unselectedTextColor = JarvisTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_ai")
                )
                NavigationBarItem(
                    selected = selectedTab == AppTab.SEARCH,
                    onClick = { viewModel.selectTab(AppTab.SEARCH) },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Explorar") },
                    label = { Text("Explorar", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JarvisCyan,
                        selectedTextColor = JarvisCyan,
                        indicatorColor = JarvisBorder,
                        unselectedIconColor = JarvisTextSecondary,
                        unselectedTextColor = JarvisTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_search")
                )
                NavigationBarItem(
                    selected = selectedTab == AppTab.SETTINGS,
                    onClick = { viewModel.selectTab(AppTab.SETTINGS) },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Configurar") },
                    label = { Text("Config", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JarvisCyan,
                        selectedTextColor = JarvisCyan,
                        indicatorColor = JarvisBorder,
                        unselectedIconColor = JarvisTextSecondary,
                        unselectedTextColor = JarvisTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(JarvisDeepBlue)
                .padding(innerPadding)
        ) {
            // Main Content Router
            Crossfade(targetState = selectedTab, label = "TabTransition") { tab ->
                when (tab) {
                    AppTab.MATCHES -> MatchesScreen(viewModel)
                    AppTab.COMPETITIONS -> CompetitionsScreen(viewModel)
                    AppTab.AI_ANALYST -> JarvisChatScreen(viewModel)
                    AppTab.SEARCH -> SearchScreen(viewModel)
                    AppTab.SETTINGS -> SettingsScreen(viewModel)
                }
            }

            // Global Details Screens (as high-fidelity full-screen dialogs or overlays)
            val matchDetail = selectedMatchDetail
            if (matchDetail != null) {
                MatchDetailDialog(
                    match = matchDetail,
                    onDismiss = { viewModel.dismissMatchDetails() },
                    onTeamClick = { teamId -> viewModel.showTeamDetails(teamId) },
                    viewModel = viewModel
                )
            }

            val teamDetail = selectedTeamDetail
            if (teamDetail != null) {
                TeamDetailDialog(
                    teamContainer = teamDetail,
                    squad = selectedTeamSquad,
                    onDismiss = { viewModel.dismissTeamDetails() },
                    onPlayerClick = { player -> viewModel.showPlayerDetails(player) },
                    viewModel = viewModel
                )
            }

            val playerDetail = selectedPlayerDetail
            if (playerDetail != null) {
                PlayerDetailDialog(
                    playerContainer = playerDetail,
                    onDismiss = { viewModel.dismissPlayerDetails() }
                )
            }

            // Global Loading Overlay for Details
            if (isDetailsLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = JarvisCyan)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Cargando datos tácticos...", color = JarvisTextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
//          TAB 1: MATCHES SCREEN
// ==========================================
@Composable
fun MatchesScreen(viewModel: FootballViewModel) {
    val matches by viewModel.matches.collectAsState()
    val favMatches by viewModel.favoriteMatches.collectAsState()
    val isMatchesLoading by viewModel.isMatchesLoading.collectAsState()
    val matchesError by viewModel.matchesError.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val matchMode by viewModel.matchMode.collectAsState()

    val displayMatches = if (matchMode == MatchMode.FAVORITOS) favMatches else matches
    val displayLoading = if (matchMode == MatchMode.FAVORITOS) false else isMatchesLoading
    val displayError = if (matchMode == MatchMode.FAVORITOS) null else matchesError

    Column(modifier = Modifier.fillMaxSize()) {
        // Futuristic Top Header with glowing title
        HeaderBar(
            title = "JARVIS Football",
            subtitle = "Consulta del Fútbol Mundial en Tiempo Real",
            isLive = true,
            onRefreshClick = { viewModel.refreshAll() }
        )

        // Match Mode Sub-Tabs (Hoy, En Vivo, Calendario, Favoritos)
        TabRow(
            selectedTabIndex = when (matchMode) {
                MatchMode.HOY -> 0
                MatchMode.LIVE -> 1
                MatchMode.CALENDAR -> 2
                MatchMode.FAVORITOS -> 3
            },
            containerColor = JarvisDeepBlue,
            contentColor = JarvisCyan,
            indicator = { tabPositions ->
                val targetIndex = when (matchMode) {
                    MatchMode.HOY -> 0
                    MatchMode.LIVE -> 1
                    MatchMode.CALENDAR -> 2
                    MatchMode.FAVORITOS -> 3
                }
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[targetIndex]),
                    color = when (matchMode) {
                        MatchMode.LIVE -> JarvisRed
                        MatchMode.FAVORITOS -> JarvisYellow
                        else -> JarvisCyan
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = matchMode == MatchMode.HOY,
                onClick = { viewModel.changeMatchMode(MatchMode.HOY) },
                text = { Text("HOY", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                selectedContentColor = JarvisCyan,
                unselectedContentColor = JarvisTextSecondary
            )
            Tab(
                selected = matchMode == MatchMode.LIVE,
                onClick = { viewModel.changeMatchMode(MatchMode.LIVE) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(JarvisRed)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("EN VIVO", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                selectedContentColor = JarvisRed,
                unselectedContentColor = JarvisTextSecondary
            )
            Tab(
                selected = matchMode == MatchMode.CALENDAR,
                onClick = { viewModel.changeMatchMode(MatchMode.CALENDAR) },
                text = { Text("CALENDARIO", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                selectedContentColor = JarvisCyan,
                unselectedContentColor = JarvisTextSecondary
            )
            Tab(
                selected = matchMode == MatchMode.FAVORITOS,
                onClick = { viewModel.changeMatchMode(MatchMode.FAVORITOS) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (matchMode == MatchMode.FAVORITOS) JarvisYellow else JarvisTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("FAVORITOS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                selectedContentColor = JarvisYellow,
                unselectedContentColor = JarvisTextSecondary
            )
        }

        // Horizontal Date Calendar Strip (Only visible in CALENDAR mode)
        if (matchMode == MatchMode.CALENDAR) {
            CalendarStrip(
                selectedDate = selectedDate,
                onDateSelected = { date -> viewModel.selectDate(date) },
                onOffsetClick = { offset -> viewModel.changeDate(offset) }
            )
        }

        // API Connection status banner
        ConnectionStatusStrip(viewModel.isApiFootballConfigured)

        if (displayLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = JarvisCyan)
            }
        } else if (displayError != null) {
            // Include beautiful details from the ApiAuditLogger
            val latestFailure = ApiAuditLogger.getLatestFailure()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ErrorStateView(
                    title = "Error de Conexión de Datos",
                    errorMessage = displayError ?: "No se pudo recuperar la información de los encuentros deportivos en tiempo real.",
                    onRetryClick = { viewModel.loadMatchesForSelectedDate() }
                )
                if (latestFailure != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                        border = BorderStroke(1.dp, JarvisRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("DIAGNÓSTICO DEL ÚLTIMO ERROR:", color = JarvisRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("📡 Proveedor: ${latestFailure.provider}", color = JarvisTextPrimary, fontSize = 11.sp)
                            Text("🛣️ Endpoint: ${latestFailure.endpoint}", color = JarvisTextPrimary, fontSize = 11.sp)
                            Text("🛑 Código HTTP: ${latestFailure.statusCode}", color = JarvisTextPrimary, fontSize = 11.sp)
                            Text("⏱️ Tiempo de Respuesta: ${latestFailure.responseTimeMs} ms", color = JarvisTextPrimary, fontSize = 11.sp)
                            Text("📝 Mensaje: ${latestFailure.message}", color = JarvisTextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                GoogleNewsCarousel(viewModel = viewModel)

                if (displayMatches.isEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    EmptyStateView(
                        icon = if (matchMode == MatchMode.FAVORITOS) Icons.Default.StarBorder else Icons.Outlined.SportsSoccer,
                        title = if (matchMode == MatchMode.FAVORITOS) "Sin partidos favoritos" else "Sin partidos programados",
                        description = if (matchMode == MatchMode.FAVORITOS)
                            "Aún no has añadido ningún encuentro a tus favoritos.\nToca la estrella en los detalles de un partido para guardarlo."
                        else
                            "No se encontraron eventos o partidos oficiales para esta fecha específica."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
                    ) {
                        val groupedMatches = displayMatches.groupBy { it.league.name }
                        groupedMatches.forEach { (leagueName, leagueFixtures) ->
                            item {
                                Text(
                                    text = leagueName.uppercase(),
                                    color = JarvisCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }
                            items(leagueFixtures, key = { it.fixture.id }) { match ->
                                MatchCard(match = match, onClick = { viewModel.showMatchDetails(match.fixture.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleNewsCarousel(viewModel: FootballViewModel) {
    val newsList by viewModel.news.collectAsState()
    val isNewsLoading by viewModel.isNewsLoading.collectAsState()
    val context = LocalContext.current

    if (isNewsLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = JarvisCyan, modifier = Modifier.size(24.dp))
        }
    } else if (newsList.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TITULARES GOOGLE NEWS",
                    color = JarvisTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "FÚTBOL REAL",
                    color = JarvisCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(newsList) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                        border = BorderStroke(1.dp, JarvisBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .width(280.dp)
                            .height(110.dp)
                            .clickable {
                                try {
                                    val intent = android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(item.link)
                                    )
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Log.e("GoogleNewsCarousel", "Failed to open link: ${item.link}", e)
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.title,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 16.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.source,
                                    color = JarvisCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = item.pubDate.substringBefore(" +").substringBefore(" GMT").trim(),
                                    color = JarvisTextSecondary,
                                    fontSize = 9.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchCard(match: FixtureContainer, onClick: () -> Unit) {
    val isLive = match.fixture.status.short in listOf("1H", "2H", "HT", "ET", "P")
    val elapsed = match.fixture.status.elapsed

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isLive) JarvisCyan.copy(alpha = 0.5f) else JarvisBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_card_${match.fixture.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Card top info: round, status, referee
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Place,
                        contentDescription = "Estadio",
                        tint = JarvisTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = match.fixture.venue?.name ?: "Estadio Desconocido",
                        color = JarvisTextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 180.dp)
                    )
                }

                // Live status chip
                if (isLive) {
                    LiveMinuteBadge(elapsed = elapsed)
                } else {
                    Text(
                        text = when (match.fixture.status.short) {
                            "NS" -> formatTimeOnly(match.fixture.date)
                            "FT" -> "Finalizado"
                            "HT" -> "Entrecati"
                            else -> match.fixture.status.long
                        },
                        color = if (match.fixture.status.short == "FT") JarvisTextSecondary else JarvisCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Home vs Away score display
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = match.teams.home.logo,
                        contentDescription = "Escudo de ${match.teams.home.name}",
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape),
                        error = painterResource(android.R.drawable.ic_menu_gallery)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = match.teams.home.name,
                        color = JarvisTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Score or VS separator
                Box(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (match.fixture.status.short == "NS") {
                        Text(
                            text = "VS",
                            color = JarvisTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${match.goals.home ?: 0}",
                                color = if (match.teams.home.winner == true) JarvisCyan else JarvisTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = " - ",
                                color = JarvisTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${match.goals.away ?: 0}",
                                color = if (match.teams.away.winner == true) JarvisCyan else JarvisTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Away Team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = match.teams.away.name,
                        color = JarvisTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AsyncImage(
                        model = match.teams.away.logo,
                        contentDescription = "Escudo de ${match.teams.away.name}",
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape),
                        error = painterResource(android.R.drawable.ic_menu_gallery)
                    )
                }
            }
        }
    }
}

// ==========================================
//          TAB 2: COMPETITIONS SCREEN
// ==========================================
@Composable
fun CompetitionsScreen(viewModel: FootballViewModel) {
    val selectedLeagueId by viewModel.selectedLeagueId.collectAsState()
    val leagues by viewModel.leagues.collectAsState()
    val standings by viewModel.standings.collectAsState()
    val topScorers by viewModel.topScorers.collectAsState()
    val topAssists by viewModel.topAssists.collectAsState()
    val isCompetitionsLoading by viewModel.isCompetitionsLoading.collectAsState()
    val competitionsError by viewModel.competitionsError.collectAsState()

    var activeSubTab by remember { mutableStateOf(0) } // 0 = Clasificación, 1 = Goleadores, 2 = Asistentes

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(
            title = "Torneos y Ligas",
            subtitle = "Clasificaciones y Estadísticas Oficiales",
            isLive = false,
            onRefreshClick = { viewModel.refreshAll() }
        )

        // Selector of Competitions (Dynamic from API-Football)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leagues.isEmpty() && competitionsError == null) {
                item {
                    Text(
                        "Cargando competiciones de la temporada...",
                        color = JarvisTextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(leagues) { leagueItem ->
                    val id = leagueItem.league.id
                    val name = leagueItem.league.name
                    val logo = leagueItem.league.logo
                    val isSelected = selectedLeagueId == id
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.changeLeague(id) },
                        label = { Text(name, fontWeight = FontWeight.Bold) },
                        leadingIcon = {
                            AsyncImage(
                                model = logo,
                                contentDescription = name,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = JarvisCyan,
                            selectedLabelColor = OnPrimaryDark,
                            selectedLeadingIconColor = OnPrimaryDark,
                            containerColor = JarvisCardSlate,
                            labelColor = JarvisTextSecondary,
                            iconColor = JarvisTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected,
                            borderColor = JarvisBorder,
                            selectedBorderColor = JarvisCyan,
                            borderWidth = 1.dp,
                            selectedBorderWidth = 1.dp
                        )
                    )
                }
            }
        }

        // Sub-tabs: Tabla, Goleadores, Asistentes
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = JarvisDeepBlue,
            contentColor = JarvisCyan,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeSubTab]),
                    color = JarvisCyan
                )
            }
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Clasificación", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Goleadores", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text("Asistentes", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
        }

        ConnectionStatusStrip(viewModel.isApiFootballConfigured)

        if (isCompetitionsLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = JarvisCyan)
            }
        } else if (competitionsError != null) {
            ErrorStateView(
                title = "Error de Carga de Liga",
                errorMessage = competitionsError ?: "No se pudieron obtener las clasificaciones o estadísticas oficiales en este momento.",
                onRetryClick = { viewModel.loadLeagues() }
            )
        } else {
            when (activeSubTab) {
                0 -> StandingsView(standings, onTeamClick = { id -> viewModel.showTeamDetails(id) })
                1 -> LeadersView(topScorers, isGoals = true)
                2 -> LeadersView(topAssists, isGoals = false)
            }
        }
    }
}

@Composable
fun StandingsView(standings: List<StandingItem>, onTeamClick: (Int) -> Unit) {
    if (standings.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.FormatListNumbered,
            title = "Clasificación no disponible",
            description = "No se pudieron obtener las tablas de posiciones para este torneo."
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Table Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JarvisCardSlate, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", color = JarvisTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                Text("EQUIPO", color = JarvisTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("PJ", color = JarvisTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                Text("DG", color = JarvisTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                Text("PTS", color = JarvisCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(40.dp))
            }

            // Standings rows
            standings.forEach { standing ->
                val isQualified = standing.rank <= 2 // Simplified indicator for qualification
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTeamClick(standing.team.id) }
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.width(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Small colored dot for qualification zone
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isQualified) JarvisAccentGreen else Color.Transparent)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${standing.rank}",
                                color = JarvisTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Team logo & name
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = standing.team.logo,
                                contentDescription = "Escudo",
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape),
                                error = painterResource(android.R.drawable.ic_menu_gallery)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = standing.team.name,
                                color = JarvisTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = "${standing.all.played}",
                            color = JarvisTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(32.dp)
                        )

                        Text(
                            text = "${standing.goalsDiff}",
                            color = if (standing.goalsDiff > 0) JarvisAccentGreen else if (standing.goalsDiff < 0) JarvisRed else JarvisTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(32.dp),
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "${standing.points}",
                            color = JarvisCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(40.dp)
                        )
                    }
                    HorizontalDivider(color = JarvisBorder, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun LeadersView(leaders: List<TopScorerContainer>, isGoals: Boolean) {
    if (leaders.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.Group,
            title = "Estadísticas no disponibles",
            description = "No se pudieron obtener los líderes de estadísticas para esta competición."
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
        ) {
            items(leaders.take(15)) { container ->
                val player = container.player
                val stats = container.statistics.firstOrNull()
                val scoreVal = if (isGoals) stats?.goals?.total else stats?.goals?.assists

                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, JarvisBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Player photo
                        AsyncImage(
                            model = player.photo,
                            contentDescription = "Foto",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(JarvisDeepBlue),
                            error = painterResource(android.R.drawable.ic_menu_gallery)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        // Player details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = player.name,
                                color = JarvisTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = stats?.team?.logo,
                                    contentDescription = "Club",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stats?.team?.name ?: "Club Desconocido",
                                    color = JarvisTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Statistics count box
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${scoreVal ?: 0}",
                                color = JarvisCyan,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = if (isGoals) "Goles" else "Asistencias",
                                color = JarvisTextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
//          TAB 3: JARVIS AI ANALYST
// ==========================================
@Composable
fun JarvisChatScreen(viewModel: FootballViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isAiGenerating by viewModel.isAiGenerating.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    var messageInput by remember { mutableStateOf("") }
    val lazyListState = remember { androidx.compose.foundation.lazy.LazyListState() }

    // Scroll to the bottom whenever a new message arrives
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            lazyListState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // AI specific glowing header
        HeaderBar(
            title = "JARVIS AI Analyst",
            subtitle = "Cognición Deportiva en Tiempo Real",
            isLive = false,
            isAi = true
        )

        // API Connection status banner
        ConnectionStatusStrip(viewModel.isGeminiConfigured, "Gemini API")

        // Quick Suggestions Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val suggestions = listOf(
                "Comparar Messi vs Mbappé",
                "Predicción Argentina vs Francia",
                "Resumir estadísticas de hoy",
                "Explicar táctica 4-3-3"
            )
            items(suggestions) { text ->
                FilterChip(
                    selected = false,
                    onClick = { viewModel.sendChatMessage(text) },
                    label = { Text(text, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = JarvisCardSlate,
                        labelColor = JarvisCyan
                    ),
                    border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.3f))
                )
            }
        }

        // Messages list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn(
                state = lazyListState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(chatMessages) { message ->
                    ChatBubble(message = message)
                }

                if (isAiGenerating) {
                    item {
                        JarvisThinkingIndicator()
                    }
                }
            }

            // Clear chat icon floating
            IconButton(
                onClick = { viewModel.clearChat() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(JarvisDeepBlue.copy(alpha = 0.8f), CircleShape)
                    .border(1.dp, JarvisBorder, CircleShape)
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = "Limpiar chat", tint = JarvisRed)
            }
        }

        // Chat input container
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(JarvisCardSlate)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageInput,
                onValueChange = { messageInput = it },
                placeholder = { Text("Pregunta a JARVIS sobre tácticas, comparaciones...", color = JarvisTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary,
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisBorder,
                    focusedContainerColor = JarvisDeepBlue,
                    unfocusedContainerColor = JarvisDeepBlue
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                maxLines = 3,
                trailingIcon = {
                    if (messageInput.isNotBlank()) {
                        IconButton(
                            onClick = {
                                viewModel.sendChatMessage(messageInput)
                                messageInput = ""
                            }
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "Enviar", tint = JarvisCyan)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isJarvis = message.sender == ChatSender.JARVIS
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isJarvis) Arrangement.Start else Arrangement.End
    ) {
        if (isJarvis) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(JarvisCyan.copy(alpha = 0.15f))
                    .border(1.dp, JarvisCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Psychology, contentDescription = "JARVIS", tint = JarvisCyan, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isJarvis) JarvisCardSlate else JarvisCyan
            ),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isJarvis) 4.dp else 16.dp,
                bottomEnd = if (isJarvis) 16.dp else 4.dp
            ),
            border = if (isJarvis) BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.3f)) else null,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.text,
                    color = if (isJarvis) JarvisTextPrimary else OnPrimaryDark,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun JarvisThinkingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "thinking")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(JarvisCyan.copy(alpha = 0.15f))
                .border(1.dp, JarvisCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Psychology, contentDescription = "JARVIS", tint = JarvisCyan, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.alpha(alpha)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("JARVIS está analizando tácticas...", color = JarvisCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
//          TAB 4: EXPLORER / SEARCH SCREEN
// ==========================================
@Composable
fun SearchScreen(viewModel: FootballViewModel) {
    var activeSubTab by remember { mutableStateOf(0) } // 0 = Explorador, 1 = Selecciones, 2 = Comparador

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(JarvisDeepBlue)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeSubTab == 0) JarvisCyan.copy(alpha = 0.15f) else Color.Transparent)
                    .clickable { activeSubTab = 0 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CLUBES",
                    color = if (activeSubTab == 0) JarvisCyan else JarvisTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeSubTab == 1) JarvisCyan.copy(alpha = 0.15f) else Color.Transparent)
                    .clickable { activeSubTab = 1 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SELECCIONES",
                    color = if (activeSubTab == 1) JarvisCyan else JarvisTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeSubTab == 2) JarvisCyan.copy(alpha = 0.15f) else Color.Transparent)
                    .clickable { activeSubTab = 2 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "COMPARADOR",
                    color = if (activeSubTab == 2) JarvisCyan else JarvisTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
        }

        when (activeSubTab) {
            0 -> ClubExplorerContent(viewModel)
            1 -> NationalTeamsContent(viewModel)
            2 -> ComparisonScreen(viewModel)
        }
    }
}

@Composable
fun ClubExplorerContent(viewModel: FootballViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchTeamResults by viewModel.searchTeamResults.collectAsState()
    val isSearchLoading by viewModel.isSearchLoading.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(
            title = "Explorador de Clubes",
            subtitle = "Busca equipos, entrenadores y plantillas",
            isLive = false
        )

        ConnectionStatusStrip(viewModel.isApiFootballConfigured)

        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Escribe el nombre de un club (mín. 3 letras)...", color = JarvisTextSecondary) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = JarvisCyan) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary,
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisBorder,
                focusedContainerColor = JarvisCardSlate,
                unfocusedContainerColor = JarvisCardSlate
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("explorer_search_bar")
        )

        if (isSearchLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = JarvisCyan)
            }
        } else {
            if (searchTeamResults.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Shield,
                    title = "Búsqueda de Equipos",
                    description = "Escribe el nombre de un equipo de fútbol real (por ejemplo, 'Real Madrid' o 'Argentina') para consultar su plantilla oficial completa."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(searchTeamResults) { container ->
                        val team = container.team
                        Card(
                            onClick = { viewModel.showTeamDetails(team.id) },
                            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, JarvisBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = team.logo,
                                    contentDescription = "Club Escudo",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape),
                                    error = painterResource(android.R.drawable.ic_menu_gallery)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = team.name,
                                        color = JarvisTextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${team.country ?: "Mundo"} • Fundado en ${team.founded ?: "N/D"}",
                                        color = JarvisTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = "Detalles", tint = JarvisCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NationalTeamsContent(viewModel: FootballViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchTeamResults by viewModel.searchTeamResults.collectAsState()
    val isSearchLoading by viewModel.isSearchLoading.collectAsState()

    // Famous national teams with their TSDB search queries or static IDs
    val famousSelections = listOf(
        Pair("Argentina", "Argentina"),
        Pair("Brasil", "Brazil"),
        Pair("España", "Spain"),
        Pair("Francia", "France"),
        Pair("Alemania", "Germany"),
        Pair("Italia", "Italy"),
        Pair("Inglaterra", "England"),
        Pair("Portugal", "Portugal"),
        Pair("Países Bajos", "Netherlands"),
        Pair("Bélgica", "Belgium"),
        Pair("Uruguay", "Uruguay"),
        Pair("Colombia", "Colombia"),
        Pair("México", "Mexico")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(
            title = "Selecciones Nacionales",
            subtitle = "Busca selecciones nacionales del fútbol mundial",
            isLive = false
        )

        ConnectionStatusStrip(viewModel.isApiFootballConfigured)

        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Escribe el nombre de una selección (p.ej., 'Argentina')...", color = JarvisTextSecondary) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = JarvisCyan) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary,
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisBorder,
                focusedContainerColor = JarvisCardSlate,
                unfocusedContainerColor = JarvisCardSlate
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("national_search_bar")
        )

        if (isSearchLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = JarvisCyan)
            }
        } else {
            val filteredResults = searchTeamResults.filter { it.team.national }
            
            if (searchQuery.trim().length < 3 && filteredResults.isEmpty()) {
                // Show famous selections grid
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        "SELECCIONES POPULARES",
                        color = JarvisCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    famousSelections.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (label, queryValue) ->
                                Card(
                                    onClick = { viewModel.updateSearchQuery(queryValue) },
                                    colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, JarvisBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.Flag,
                                            contentDescription = "Bandera",
                                            tint = JarvisCyan,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = label,
                                            color = JarvisTextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else if (filteredResults.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Flag,
                    title = "Búsqueda de Selecciones",
                    description = "No se encontraron selecciones oficiales para '$searchQuery'. Intenta con el nombre en inglés o español."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredResults) { container ->
                        val team = container.team
                        Card(
                            onClick = { viewModel.showTeamDetails(team.id) },
                            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, JarvisBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = team.logo,
                                    contentDescription = "Selección Escudo",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape),
                                    error = painterResource(android.R.drawable.ic_menu_gallery)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = team.name,
                                        color = JarvisTextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${team.country ?: "Mundo"} • Selección Oficial",
                                        color = JarvisCyan,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = "Detalles", tint = JarvisCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
//          TAB 5: SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(viewModel: FootballViewModel) {
    var showDiagnosticScreen by remember { mutableStateOf(false) }

    if (showDiagnosticScreen) {
        DiagnosticScreen(
            viewModel = viewModel,
            onBack = { showDiagnosticScreen = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            HeaderBar(
                title = "Panel de Control",
                subtitle = "Diagnóstico técnico y credenciales",
                isLive = false
            )

            Spacer(modifier = Modifier.height(16.dp))

        // Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            border = BorderStroke(1.dp, JarvisBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "CONEXIÓN CON APIS DEPORTIVAS",
                    color = JarvisCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                CredentialStatusRow(
                    name = "API-Football Principal",
                    configured = viewModel.isApiFootballConfigured,
                    desc = "Para resultados, alineaciones, eventos y clasificaciones en vivo."
                )

                Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 12.dp))

                CredentialStatusRow(
                    name = "Gemini API (Cognitiva)",
                    configured = viewModel.isGeminiConfigured,
                    desc = "Para la analítica de inteligencia artificial y comparaciones tácticas."
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Secure Credentials Input Card
        val context = LocalContext.current
        val pingState by viewModel.pingState.collectAsState()
        var inputKey by remember {
            mutableStateOf(EncryptedKeysManager.getApiFootballKey(context) ?: "")
        }
        var isKeyVisible by remember { mutableStateOf(false) }
        var saveStatusMessage by remember { mutableStateOf<String?>(null) }

        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            border = BorderStroke(1.dp, JarvisBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "CONFIGURACIÓN DE CREDENCIAL LOCAL (SEGURA)",
                    color = JarvisCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ingresa tu clave de API-Football personalizada. Ésta se guardará localmente usando EncryptedSharedPreferences (cifrada a nivel de hardware con Android Keystore) y se inyectará automáticamente en cada solicitud.",
                    color = JarvisTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = inputKey,
                    onValueChange = { 
                        inputKey = it 
                        saveStatusMessage = null
                    },
                    label = { Text("Clave de API-Football", color = JarvisTextSecondary) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("api_key_input_field"),
                    visualTransformation = if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { isKeyVisible = !isKeyVisible }) {
                            Icon(
                                imageVector = if (isKeyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (isKeyVisible) "Ocultar clave" else "Mostrar clave",
                                tint = JarvisTextSecondary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = JarvisTextPrimary,
                        unfocusedTextColor = JarvisTextPrimary,
                        focusedBorderColor = JarvisCyan,
                        unfocusedBorderColor = JarvisBorder,
                        cursorColor = JarvisCyan
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (inputKey.isNotBlank()) {
                                EncryptedKeysManager.saveApiFootballKey(context, inputKey)
                                saveStatusMessage = "¡Clave guardada con éxito de forma segura!"
                                viewModel.refreshAll()
                            } else {
                                saveStatusMessage = "La clave no puede estar vacía"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JarvisCyan,
                            contentColor = OnPrimaryDark
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_api_key_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("GUARDAR CLAVE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (EncryptedKeysManager.getApiFootballKey(context) != null) {
                        OutlinedButton(
                            onClick = {
                                EncryptedKeysManager.clearApiFootballKey(context)
                                inputKey = ""
                                saveStatusMessage = "Clave eliminada con éxito."
                                viewModel.refreshAll()
                            },
                            border = BorderStroke(1.dp, JarvisRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = JarvisRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("clear_api_key_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ELIMINAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                saveStatusMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = msg,
                        color = if (msg.contains("éxito")) JarvisCyan else JarvisRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Connection Diagnostic Card (Toggles Dedicated DiagnosticScreen)
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            border = BorderStroke(1.dp, JarvisBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "CONEXIÓN Y DIAGNÓSTICO",
                    color = JarvisCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Pruebas de conectividad de red y diagnósticos del servidor en tiempo real. Obtén códigos HTTP detallados, estados de límite de llamadas de API y datos de carga de red.",
                    color = JarvisTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { showDiagnosticScreen = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JarvisCyan,
                        contentColor = OnPrimaryDark
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("open_diagnostics_screen_button")
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ABRIR PANTALLA DE DIAGNÓSTICO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Guide Card
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            border = BorderStroke(1.dp, JarvisBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "INSTRUCCIONES DE CONFIGURACIÓN",
                    color = JarvisCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Para activar la plataforma premium JARVIS Football en modo de producción real completa, ingresa tus claves de API personales:",
                    color = JarvisTextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                InstructionBullet(1, "Abre el panel de **Secrets** en Google AI Studio (barra superior derecha).")
                InstructionBullet(2, "Agrega una nueva clave llamada **API_FOOTBALL_KEY** con tu token de rapidapi o api-sports.")
                InstructionBullet(3, "Agrega otra clave llamada **GEMINI_API_KEY** para habilitar al analista cognitivo.")
                InstructionBullet(4, "Reinicia la ejecución de la aplicación para sincronizar los cambios de variables.")

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(JarvisCyan.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                        .border(1.dp, JarvisCyan.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "⚡ MODO INTELIGENTE ACTIVO: Mientras las claves no estén configuradas, el repositorio cargará un simulador de fútbol de alta fidelidad basado en el Mundial FIFA 2026, asegurando que puedas probar todas las funciones, eventos en vivo, alineaciones y chats tácticos sin problemas.",
                        color = JarvisCyan,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Notification Settings Card
        var goalsNotifEnabled by remember {
            mutableStateOf(FootballNotificationManager.isSettingEnabled(context, FootballNotificationManager.PREF_GOALS))
        }
        var redCardsNotifEnabled by remember {
            mutableStateOf(FootballNotificationManager.isSettingEnabled(context, FootballNotificationManager.PREF_RED_CARDS))
        }
        var substNotifEnabled by remember {
            mutableStateOf(FootballNotificationManager.isSettingEnabled(context, FootballNotificationManager.PREF_SUBSTITUTIONS))
        }
        var fullTimeNotifEnabled by remember {
            mutableStateOf(FootballNotificationManager.isSettingEnabled(context, FootballNotificationManager.PREF_FULLTIME))
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            border = BorderStroke(1.dp, JarvisBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "PREFERENCIAS DE NOTIFICACIÓN PUSH",
                    color = JarvisCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                NotificationToggleRow(
                    title = "Goles y Marcador en Vivo",
                    desc = "Notificar inmediatamente cuando se anote un gol en un partido seguido.",
                    checked = goalsNotifEnabled,
                    onCheckedChange = {
                        goalsNotifEnabled = it
                        FootballNotificationManager.setSettingEnabled(context, FootballNotificationManager.PREF_GOALS, it)
                    },
                    testTag = "toggle_goals_notif"
                )

                Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 12.dp))

                NotificationToggleRow(
                    title = "Tarjetas Rojas",
                    desc = "Notificar expulsiones directas o doble amonestaciones.",
                    checked = redCardsNotifEnabled,
                    onCheckedChange = {
                        redCardsNotifEnabled = it
                        FootballNotificationManager.setSettingEnabled(context, FootballNotificationManager.PREF_RED_CARDS, it)
                    },
                    testTag = "toggle_red_cards_notif"
                )

                Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 12.dp))

                NotificationToggleRow(
                    title = "Sustituciones de Jugadores",
                    desc = "Notificar los cambios de jugadores realizados en la cancha.",
                    checked = substNotifEnabled,
                    onCheckedChange = {
                        substNotifEnabled = it
                        FootballNotificationManager.setSettingEnabled(context, FootballNotificationManager.PREF_SUBSTITUTIONS, it)
                    },
                    testTag = "toggle_subst_notif"
                )

                Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 12.dp))

                NotificationToggleRow(
                    title = "Resultados Finales",
                    desc = "Notificar el marcador oficial cuando finalice el encuentro.",
                    checked = fullTimeNotifEnabled,
                    onCheckedChange = {
                        fullTimeNotifEnabled = it
                        FootballNotificationManager.setSettingEnabled(context, FootballNotificationManager.PREF_FULLTIME, it)
                    },
                    testTag = "toggle_fulltime_notif"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DiagnosticScreen(
    viewModel: FootballViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pingState by viewModel.pingState.collectAsState()
    
    // Check if custom key is used or fallback config key
    val customKey = EncryptedKeysManager.getApiFootballKey(context)
    val isCustomKeyUsed = !customKey.isNullOrBlank()
    val activeKey = customKey ?: BuildConfig.API_FOOTBALL_KEY
    val maskedKey = if (activeKey.length > 8) {
        "${activeKey.take(4)}...${activeKey.takeLast(4)}"
    } else {
        "********"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDeepBlue)
    ) {
        // Custom Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(JarvisCardSlate)
                    .border(1.dp, JarvisBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = JarvisCyan
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "DIAGNÓSTICO DE RED",
                    color = JarvisCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Consola de depuración de API-Football",
                    color = JarvisTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Divider(color = JarvisBorder, thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Key Info Card
            Card(
                colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, JarvisBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ESTADO DE LA CREDENCIAL ACTIVA",
                        color = JarvisCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isCustomKeyUsed) "Llave Personalizada (EncryptedSharedPreferences)" else "Llave Predeterminada (Encuéntrese en .env)",
                                color = JarvisTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Valor actual: $maskedKey",
                                color = JarvisTextSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isCustomKeyUsed) JarvisCyan.copy(alpha = 0.2f) else JarvisBorder)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isCustomKeyUsed) "SECURE" else "DEFAULT",
                                color = if (isCustomKeyUsed) JarvisCyan else JarvisTextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Card
            Card(
                colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, JarvisBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ACCIONES DE PRUEBA",
                        color = JarvisCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.runPingTest(activeKey) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = JarvisCyan,
                                contentColor = OnPrimaryDark
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ping_api_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PING API", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        if (pingState !is NetworkState.Idle) {
                            OutlinedButton(
                                onClick = { viewModel.clearPingState() },
                                border = BorderStroke(1.dp, JarvisBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = JarvisTextSecondary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reset_ping_button")
                            ) {
                                Text("LIMPIAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Results Section
            when (val state = pingState) {
                is NetworkState.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(JarvisCardSlate, RoundedCornerShape(12.dp))
                            .border(1.dp, JarvisBorder, RoundedCornerShape(12.dp))
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = JarvisTextSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Consola de Diagnóstico Lista.\nPresiona 'PING API' para enviar una solicitud HTTP.",
                                color = JarvisTextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
                is NetworkState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(JarvisCardSlate, RoundedCornerShape(12.dp))
                            .border(1.dp, JarvisBorder, RoundedCornerShape(12.dp))
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = JarvisCyan, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Enviando GET a https://v3.football.api-sports.io/status...",
                                color = JarvisTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                is NetworkState.Success -> {
                    val result = state.data
                    
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Summary Stats Row (HTTP Code & Success Status)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // HTTP Status Code Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (result.isSuccessful) JarvisCyan else JarvisRed),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("CÓDIGO HTTP", color = JarvisTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = result.statusCode.toString(),
                                        color = if (result.isSuccessful) JarvisCyan else JarvisRed,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (result.isSuccessful) "OK" else "ERROR",
                                        color = if (result.isSuccessful) JarvisCyan else JarvisRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Active Plan / Connection Status Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, JarvisBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("CONECTIVIDAD", color = JarvisTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Icon(
                                        imageVector = if (result.isSuccessful) Icons.Default.CheckCircle else Icons.Default.Error,
                                        contentDescription = null,
                                        tint = if (result.isSuccessful) JarvisCyan else JarvisRed,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (result.isSuccessful) "ACTIVA" else "DESCONECTADA",
                                        color = if (result.isSuccessful) JarvisCyan else JarvisRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Rate Limits Dashboard Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, JarvisBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "MONITOR DE LÍMITE DE CONSULTAS (RATE LIMITS)",
                                    color = JarvisCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                // Limit information from response JSON
                                val reqCurrent = result.requestsCurrent
                                val reqLimit = result.requestsLimit
                                
                                if (reqCurrent != null && reqLimit != null) {
                                    val remaining = (reqLimit - reqCurrent).coerceAtLeast(0)
                                    val percentUsed = (reqCurrent.toFloat() / reqLimit.toFloat()).coerceIn(0f, 1f)
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Uso Diario (Dato JSON):", color = JarvisTextPrimary, fontSize = 12.sp)
                                        Text("$reqCurrent / $reqLimit consultas", color = JarvisCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { percentUsed },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                        color = if (percentUsed > 0.85f) JarvisRed else JarvisCyan,
                                        trackColor = JarvisDeepBlue
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Quedan $remaining consultas para el día de hoy.",
                                        color = JarvisTextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 12.dp))
                                }

                                // Header limits from HTTP Response
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1.5f)) {
                                        Text("Header x-ratelimit-requests-limit:", color = JarvisTextSecondary, fontSize = 11.sp)
                                        Text(result.rateLimitLimitHeader ?: "No disponible", color = JarvisTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                                    }
                                    Column(modifier = Modifier.weight(1.5f)) {
                                        Text("Header x-ratelimit-requests-remaining:", color = JarvisTextSecondary, fontSize = 11.sp)
                                        Text(result.rateLimitRemainingHeader ?: "No disponible", color = JarvisTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }
                        }

                        // Raw JSON Card with scrollable monospace area
                        Card(
                            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, JarvisBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "RESPUESTA JSON COMPLETA (RAW STATUS JSON)",
                                        color = JarvisCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    IconButton(
                                        onClick = {
                                            try {
                                                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                val clipData = android.content.ClipData.newPlainText("API Status Response", result.rawJson)
                                                clipboardManager.setPrimaryClip(clipData)
                                            } catch (e: Exception) {
                                                Log.e("DiagnosticScreen", "Clipboard failed", e)
                                            }
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copiar JSON",
                                            tint = JarvisTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(260.dp)
                                        .background(JarvisDeepBlue, RoundedCornerShape(8.dp))
                                        .border(1.dp, JarvisBorder, RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    SelectionContainer {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                        ) {
                                            Text(
                                                text = result.rawJson,
                                                color = JarvisTextPrimary,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                is NetworkState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, JarvisRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Error, contentDescription = null, tint = JarvisRed, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("FALLO EN LA PRUEBA DE RED", color = JarvisRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = state.message,
                                    color = JarvisTextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Excepción: ${state.exception.javaClass.name}",
                                    color = JarvisTextSecondary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                state.exception.localizedMessage?.let { detail ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = detail,
                                        color = JarvisTextSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                
                                if (state.canRetry) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { state.retryAction?.invoke() },
                                        colors = ButtonDefaults.buttonColors(containerColor = JarvisRed, contentColor = Color.White),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("REINTENTAR PING", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationToggleRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = JarvisTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = JarvisTextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = JarvisDeepBlue,
                checkedTrackColor = JarvisCyan,
                uncheckedThumbColor = JarvisTextSecondary,
                uncheckedTrackColor = JarvisBorder
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun CredentialStatusRow(name: String, configured: Boolean, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = if (configured) Icons.Filled.CheckCircle else Icons.Filled.Error,
            contentDescription = if (configured) "Sincronizado" else "Falta clave",
            tint = if (configured) JarvisAccentGreen else JarvisYellow,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(name, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(desc, color = JarvisTextSecondary, fontSize = 11.sp, lineHeight = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (configured) "✓ Estado: PRODUCCIÓN DIRECTA" else "⚠ Fallback: SIMULADOR DE ALTA FIDELIDAD",
                color = if (configured) JarvisAccentGreen else JarvisYellow,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun InstructionBullet(num: Int, text: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(JarvisCyan),
            contentAlignment = Alignment.Center
        ) {
            Text("$num", color = OnPrimaryDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, color = JarvisTextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

// ==========================================
//          DETAIL MODAL: MATCH DIALOG
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailDialog(
    match: FixtureContainer,
    onDismiss: () -> Unit,
    onTeamClick: (Int) -> Unit,
    viewModel: FootballViewModel
) {
    var detailTab by remember { mutableStateOf(0) } // 0 = Resumen (Events), 1 = Alineaciones, 2 = Estadísticas
    val context = LocalContext.current
    val matchId = match.fixture?.id ?: 0
    var isFollowed by remember {
        mutableStateOf(FootballNotificationManager.isMatchFollowed(context, matchId))
    }
    val favoriteMatches by viewModel.favoriteMatches.collectAsState()
    val isFav = viewModel.isMatchFavorite(matchId)

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = JarvisDeepBlue
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top close action bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = JarvisTextPrimary)
                    }
                    Text(
                        "DATOS TÁCTICOS DEL PARTIDO",
                        color = JarvisTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    // Favorite Match Button
                    IconButton(
                        onClick = { viewModel.toggleFavoriteMatch(match) },
                        modifier = Modifier.testTag("favorite_match_button")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "Favorito",
                            tint = if (isFav) JarvisYellow else JarvisTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (isFollowed) {
                                FootballNotificationManager.unfollowMatch(context, matchId)
                                isFollowed = false
                            } else {
                                FootballNotificationManager.followMatch(context, matchId)
                                isFollowed = true
                            }
                        },
                        modifier = Modifier.testTag("follow_match_button")
                    ) {
                        Icon(
                            imageVector = if (isFollowed) Icons.Filled.NotificationsActive else Icons.Filled.Notifications,
                            contentDescription = "Seguir Partido",
                            tint = if (isFollowed) JarvisCyan else JarvisTextSecondary
                        )
                    }
                }

                // Header with Score, Stadium, Referee
                MatchDetailHeaderView(match, onTeamClick)

                // Navigation sub-tabs
                TabRow(
                    selectedTabIndex = detailTab,
                    containerColor = JarvisCardSlate,
                    contentColor = JarvisCyan,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[detailTab]),
                            color = JarvisCyan
                        )
                    }
                ) {
                    Tab(
                        selected = detailTab == 0,
                        onClick = { detailTab = 0 },
                        text = { Text("Eventos", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = detailTab == 1,
                        onClick = { detailTab = 1 },
                        text = { Text("Alineaciones", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = detailTab == 2,
                        onClick = { detailTab = 2 },
                        text = { Text("Estadísticas", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                }

                // Render detail tabs
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    when (detailTab) {
                        0 -> EventsTab(match.events ?: emptyList(), match.teams)
                        1 -> LineupsTab(match.lineups ?: emptyList())
                        2 -> StatsTab(match.statistics ?: emptyList())
                    }
                }
            }
        }
    }
}

@Composable
fun MatchDetailHeaderView(match: FixtureContainer, onTeamClick: (Int) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
        shape = RoundedCornerShape(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Teams and Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Home
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTeamClick(match.teams.home.id) }
                ) {
                    AsyncImage(
                        model = match.teams.home.logo,
                        contentDescription = "Escudo",
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        match.teams.home.name,
                        color = JarvisTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // Score / VS
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    if (match.fixture.status.short == "NS") {
                        Text("vs", color = JarvisCyan, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text(formatTimeOnly(match.fixture.date), color = JarvisTextSecondary, fontSize = 12.sp)
                    } else {
                        Text(
                            "${match.goals.home ?: 0} - ${match.goals.away ?: 0}",
                            color = JarvisCyan,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                        LiveMinuteBadge(elapsed = match.fixture.status.elapsed)
                    }
                }

                // Away
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTeamClick(match.teams.away.id) }
                ) {
                    AsyncImage(
                        model = match.teams.away.logo,
                        contentDescription = "Escudo",
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        match.teams.away.name,
                        color = JarvisTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Venue and Referee
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Árbitro", color = JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(match.fixture.referee ?: "No asignado", color = JarvisTextPrimary, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sede", color = JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(match.fixture.venue?.name ?: "Estadio Desconocido", color = JarvisTextPrimary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun EventsTab(events: List<EventInfo>, teams: TeamsInfo) {
    if (events.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.SportsSoccer,
            title = "Sin eventos registrados",
            description = "El partido no ha iniciado o aún no registra goles, tarjetas ni cambios."
        )
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(events) { event ->
                val isHome = event.team.id == teams.home.id
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isHome) Arrangement.Start else Arrangement.End
                ) {
                    if (isHome) {
                        EventBadge(event)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("${event.player.name}", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "${event.type}: ${event.detail ?: ""}${if (event.assist?.name != null) " (Asist: ${event.assist.name})" else ""}",
                                color = JarvisTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${event.player.name}", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "${event.type}: ${event.detail ?: ""}${if (event.assist?.name != null) " (Asist: ${event.assist.name})" else ""}",
                                color = JarvisTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.End
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        EventBadge(event)
                    }
                }
            }
        }
    }
}

@Composable
fun EventBadge(event: EventInfo) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(JarvisCardSlate)
            .border(1.dp, JarvisBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${event.time.elapsed}'",
            color = JarvisCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LineupsTab(lineups: List<LineupInfo>) {
    if (lineups.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.People,
            title = "Alineaciones no confirmadas",
            description = "Las alineaciones tácticas oficiales estarán disponibles una hora antes del partido."
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            lineups.forEach { lineup ->
                Text(
                    text = "${lineup.team.name.uppercase()} - Formación: ${lineup.formation ?: "N/D"}",
                    color = JarvisCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Text("ONCE INICIAL", color = JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))

                lineup.startXI?.forEach { startPlayer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(JarvisCyan),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${startPlayer.player.number}", color = OnPrimaryDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = startPlayer.player.name,
                            color = JarvisTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = when (startPlayer.player.pos) {
                                "G" -> "Portero"
                                "D" -> "Defensa"
                                "M" -> "Centrocampista"
                                "F" -> "Delantero"
                                else -> startPlayer.player.pos ?: ""
                            },
                            color = JarvisTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatsTab(statistics: List<TeamStatistics>) {
    if (statistics.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.BarChart,
            title = "Estadísticas no registradas",
            description = "Las estadísticas se generan en tiempo real durante el transcurso del encuentro."
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Pair home and away stats based on types
            val homeStats = statistics.firstOrNull()?.statistics ?: emptyList()
            val awayStats = statistics.getOrNull(1)?.statistics ?: emptyList()

            homeStats.forEachIndexed { index, homeItem ->
                val awayItem = awayStats.find { it.type == homeItem.type }
                if (awayItem != null) {
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${homeItem.value ?: 0}", color = JarvisCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(homeItem.type.uppercase(), color = JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${awayItem.value ?: 0}", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        // Custom comparison horizontal bar chart
                        val homeValStr = homeItem.value?.toString()?.replace("%", "") ?: "0"
                        val awayValStr = awayItem.value?.toString()?.replace("%", "") ?: "0"
                        val homeVal = homeValStr.toFloatOrNull() ?: 0f
                        val awayVal = awayValStr.toFloatOrNull() ?: 0f
                        val total = homeVal + awayVal
                        val progress = if (total > 0f) homeVal / total else 0.5f

                        LinearProgressIndicator(
                            progress = { progress },
                            color = JarvisCyan,
                            trackColor = JarvisBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
//          DETAIL MODAL: TEAM DIALOG
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailDialog(
    teamContainer: TeamContainer,
    squad: List<TopScorerContainer>,
    onDismiss: () -> Unit,
    onPlayerClick: (TopScorerContainer) -> Unit,
    viewModel: FootballViewModel
) {
    val team = teamContainer.team
    val venue = teamContainer.venue
    val favoriteTeams by viewModel.favoriteTeams.collectAsState()
    val isFav = viewModel.isTeamFavorite(team.id)

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = JarvisDeepBlue
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = JarvisTextPrimary)
                    }
                    Text(
                        "PERFIL OFICIAL DEL CLUB",
                        color = JarvisTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { viewModel.toggleFavoriteTeam(team) },
                        modifier = Modifier.testTag("favorite_team_button")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "Favorito",
                            tint = if (isFav) JarvisYellow else JarvisTextSecondary
                        )
                    }
                }

                // Team Header details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(JarvisCardSlate)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = team.logo,
                        contentDescription = "Logo",
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(team.name, color = JarvisTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("País: ${team.country ?: "Internacional"}", color = JarvisCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Estadio", color = JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(venue?.name ?: "No registrado", color = JarvisTextPrimary, fontSize = 13.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Ciudad", color = JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(venue?.city ?: "No registrado", color = JarvisTextPrimary, fontSize = 13.sp)
                        }
                    }
                }

                Text(
                    text = "PLANTILLA OFICIAL",
                    color = JarvisCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(top = 16.dp, start = 16.dp, bottom = 8.dp)
                )

                if (squad.isEmpty()) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("No hay datos de jugadores disponibles para esta temporada.", color = JarvisTextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(squad) { container ->
                            val player = container.player
                            val pStats = container.statistics.firstOrNull()?.games
                            Card(
                                onClick = { onPlayerClick(container) },
                                colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, JarvisBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = player.photo,
                                        contentDescription = "Foto",
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(JarvisDeepBlue),
                                        error = painterResource(android.R.drawable.ic_menu_gallery)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(player.name, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(pStats?.position ?: "Jugador", color = JarvisTextSecondary, fontSize = 11.sp)
                                    }
                                    Icon(Icons.Filled.ChevronRight, contentDescription = "Detalles", tint = JarvisCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
//          DETAIL MODAL: PLAYER DIALOG
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailDialog(
    playerContainer: TopScorerContainer,
    onDismiss: () -> Unit
) {
    val player = playerContainer.player
    val statistics = playerContainer.statistics.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = JarvisDeepBlue
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = JarvisTextPrimary)
                    }
                    Text(
                        "FICHA TÉCNICA DEL JUGADOR",
                        color = JarvisTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                // Player Banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(JarvisCardSlate)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = player.photo,
                        contentDescription = "Foto",
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(JarvisDeepBlue)
                            .border(2.dp, JarvisCyan, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(player.name, color = JarvisTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = statistics?.games?.position ?: "Futbolista",
                        color = JarvisCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bio Stats (Age, Nationality, Height, Weight)
                Text(
                    "BIOGRAFÍA Y DETALLES",
                    color = JarvisCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    border = BorderStroke(1.dp, JarvisBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BioRow("Nacionalidad", player.nationality ?: "Desconocida")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Edad", "${player.age ?: "Desconocida"} años")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Altura", player.height ?: "No registrada")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Peso", player.weight ?: "No registrado")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Fecha Nacimiento", player.birth?.date ?: "No registrada")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Seasonal Stats
                Text(
                    "RENDIMIENTO DE LA TEMPORADA",
                    color = JarvisCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    border = BorderStroke(1.dp, JarvisBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BioRow("Partidos Disputados", "${statistics?.games?.appearances ?: 0}")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Minutos Jugados", "${statistics?.games?.minutes ?: 0}'")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Calificación Media", statistics?.games?.rating ?: "N/D")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Goles", "${statistics?.goals?.total ?: 0}")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Asistencias", "${statistics?.goals?.assists ?: 0}")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Tarjetas Amarillas", "${statistics?.cards?.yellow ?: 0}")
                        Divider(color = JarvisBorder, modifier = Modifier.padding(vertical = 8.dp))
                        BioRow("Tarjetas Rojas", "${statistics?.cards?.red ?: 0}")
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun BioRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = JarvisTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text(value, color = JarvisTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

// ==========================================
//          SUPPORT VIEWS & UTILS
// ==========================================

@Composable
fun HeaderBar(
    title: String,
    subtitle: String,
    isLive: Boolean = false,
    isAi: Boolean = false,
    onRefreshClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(JarvisCyan.copy(alpha = 0.15f), Color.Transparent)
                )
            )
            .padding(vertical = 20.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = JarvisTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = JarvisTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onRefreshClick != null) {
                    IconButton(
                        onClick = onRefreshClick,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("header_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = JarvisCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (isLive) {
                    Box(
                        modifier = Modifier
                            .background(JarvisRed.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .border(1.dp, JarvisRed, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(JarvisRed)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("EN VIVO", color = JarvisRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (isAi) {
                    Box(
                        modifier = Modifier
                            .background(JarvisCyan.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .border(1.dp, JarvisCyan, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("COGNITIVO", color = JarvisCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarStrip(
    selectedDate: Date,
    onDateSelected: (Date) -> Unit,
    onOffsetClick: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = { onOffsetClick(-1) },
            modifier = Modifier
                .size(36.dp)
                .background(JarvisCardSlate, RoundedCornerShape(8.dp))
        ) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "Día anterior", tint = JarvisCyan)
        }

        // Selected Date Text Display
        val sdfText = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("es", "ES"))
        Text(
            text = sdfText.format(selectedDate).uppercase(),
            color = JarvisTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = { onOffsetClick(1) },
            modifier = Modifier
                .size(36.dp)
                .background(JarvisCardSlate, RoundedCornerShape(8.dp))
        ) {
            Icon(Icons.Filled.ChevronRight, contentDescription = "Día siguiente", tint = JarvisCyan)
        }
    }
}

@Composable
fun ConnectionStatusStrip(configured: Boolean, apiName: String = "API-Football") {
    val text = if (configured) {
        "📡 CONECTADO DIRECTAMENTE A $apiName (TIEMPO REAL)"
    } else {
        "⚙️ EJECUTANDO EN MODO SIMULADOR DE ALTA FIDELIDAD"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (configured) JarvisAccentGreen.copy(alpha = 0.12f) else JarvisYellow.copy(alpha = 0.12f))
            .border(1.dp, if (configured) JarvisAccentGreen.copy(alpha = 0.3f) else JarvisYellow.copy(alpha = 0.3f))
            .padding(vertical = 6.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (configured) JarvisAccentGreen else JarvisYellow,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun LiveMinuteBadge(elapsed: Int?) {
    Box(
        modifier = Modifier
            .background(JarvisRed.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
            .border(1.dp, JarvisRed.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(JarvisRed)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${elapsed ?: 0}'",
                color = JarvisRed,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EmptyStateView(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(JarvisCardSlate, CircleShape)
                .border(1.dp, JarvisBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = JarvisCyan, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(description, color = JarvisTextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 18.sp)
    }
}

@Composable
fun ErrorStateView(
    title: String,
    errorMessage: String,
    onRetryClick: () -> Unit
) {
    var countdown by remember { mutableStateOf(10) }
    var isAutoRetryActive by remember { mutableStateOf(true) }

    if (isAutoRetryActive && countdown > 0) {
        LaunchedEffect(countdown) {
            kotlinx.coroutines.delay(1000)
            countdown -= 1
            if (countdown == 0) {
                onRetryClick()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(JarvisCardSlate, CircleShape)
                .border(1.dp, JarvisRed.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.WifiOff,
                contentDescription = "Error de red",
                tint = JarvisRed,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = JarvisTextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = errorMessage,
            color = JarvisTextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Visual auto-retry indicator & option to toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisDeepBlue),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, JarvisBorder),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isAutoRetryActive) Icons.Default.Autorenew else Icons.Default.Pause,
                    contentDescription = null,
                    tint = if (isAutoRetryActive) JarvisCyan else JarvisTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAutoRetryActive && countdown > 0) {
                        "Reintentando automáticamente en $countdown s..."
                    } else if (isAutoRetryActive) {
                        "¡Iniciando reintento!"
                    } else {
                        "Reintento automático pausado"
                    },
                    color = JarvisTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (isAutoRetryActive) "PAUSAR" else "ACTIVAR",
                    color = JarvisCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            isAutoRetryActive = !isAutoRetryActive
                            if (isAutoRetryActive) {
                                countdown = 10
                            }
                        }
                        .padding(horizontal = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    countdown = 10 // Reset countdown on manual interaction
                    onRetryClick()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = JarvisCyan,
                    contentColor = OnPrimaryDark
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("error_retry_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reintentar",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("REINTENTAR AHORA", fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
            }
        }
    }
}

private fun formatTimeOnly(dateIso: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        // Add fallback for timezone offset format if needed
        val date = inputFormat.parse(dateIso.substring(0, 19)) ?: Date()
        val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        outputFormat.format(date)
    } catch (e: Exception) {
        dateIso.takeLast(14).take(5)
    }
}
