package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.viewmodel.FootballViewModel

@Composable
fun ComparisonScreen(viewModel: FootballViewModel) {
    var comparisonMode by remember { mutableStateOf(0) } // 0 = Equipos, 1 = Jugadores

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(
            title = "Comparador Táctico",
            subtitle = "Contrasta estadísticas oficiales y análisis con IA",
            isLive = false
        )

        ConnectionStatusStrip(viewModel.isApiFootballConfigured)

        // Sub-tabs selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .background(JarvisDeepBlue, RoundedCornerShape(8.dp))
                .border(1.dp, JarvisBorder, RoundedCornerShape(8.dp))
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (comparisonMode == 0) JarvisCyan.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { comparisonMode = 0 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Equipos",
                        tint = if (comparisonMode == 0) JarvisCyan else JarvisTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "EQUIPOS",
                        color = if (comparisonMode == 0) JarvisCyan else JarvisTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (comparisonMode == 1) JarvisCyan.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { comparisonMode = 1 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Jugadores",
                        tint = if (comparisonMode == 1) JarvisCyan else JarvisTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "JUGADORES",
                        color = if (comparisonMode == 1) JarvisCyan else JarvisTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        if (comparisonMode == 0) {
            TeamComparisonView(viewModel)
        } else {
            PlayerComparisonView(viewModel)
        }
    }
}

@Composable
fun TeamComparisonView(viewModel: FootballViewModel) {
    val team1 by viewModel.compareTeam1.collectAsState()
    val team2 by viewModel.compareTeam2.collectAsState()
    val t1 = team1
    val t2 = team2

    val query1 by viewModel.compareTeam1Query.collectAsState()
    val query2 by viewModel.compareTeam2Query.collectAsState()

    val results1 by viewModel.compareTeam1Results.collectAsState()
    val results2 by viewModel.compareTeam2Results.collectAsState()

    val h2hResults by viewModel.compareH2HResults.collectAsState()
    val isTeamsLoading by viewModel.isCompareTeamsLoading.collectAsState()
    val teamsError by viewModel.compareTeamsError.collectAsState()

    val aiResponse by viewModel.comparisonAiResponse.collectAsState()
    val isAiLoading by viewModel.isComparisonAiLoading.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Selection cards section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Team A Selection Block
                Box(modifier = Modifier.weight(1f)) {
                    if (t1 == null) {
                        TeamSearchSelector(
                            label = "Equipo A",
                            query = query1,
                            onQueryChange = { viewModel.updateCompareTeam1Query(it) },
                            results = results1,
                            onSelect = { viewModel.selectCompareTeam1(it) }
                        )
                    } else {
                        SelectedTeamHeader(
                            teamContainer = t1,
                            label = "EQUIPO A",
                            onClear = { viewModel.clearCompareTeam1() }
                        )
                    }
                }

                // Team B Selection Block
                Box(modifier = Modifier.weight(1f)) {
                    if (t2 == null) {
                        TeamSearchSelector(
                            label = "Equipo B",
                            query = query2,
                            onQueryChange = { viewModel.updateCompareTeam2Query(it) },
                            results = results2,
                            onSelect = { viewModel.selectCompareTeam2(it) }
                        )
                    } else {
                        SelectedTeamHeader(
                            teamContainer = t2,
                            label = "EQUIPO B",
                            onClear = { viewModel.clearCompareTeam2() }
                        )
                    }
                }
            }
        }

        // Side-by-Side detail statistics comparison
        if (t1 != null && t2 != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, JarvisBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Equalizer, contentDescription = "Estadísticas", tint = JarvisCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "MÉTRICAS DEL CLUB",
                                color = JarvisTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        ComparisonRow(label = "Fundado", val1 = "${t1.team.founded ?: "N/D"}", val2 = "${t2.team.founded ?: "N/D"}")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)
                        ComparisonRow(label = "País", val1 = t1.team.country ?: "N/D", val2 = t2.team.country ?: "N/D")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)
                        ComparisonRow(label = "Estadio", val1 = t1.venue?.name ?: "N/D", val2 = t2.venue?.name ?: "N/D")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)
                        ComparisonRow(label = "Ciudad", val1 = t1.venue?.city ?: "N/D", val2 = t2.venue?.city ?: "N/D")
                    }
                }
            }

            // Head-to-Head History
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, JarvisBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.History, contentDescription = "Historial", tint = JarvisCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "HISTORIAL DE ENFRENTAMIENTOS (H2H)",
                                color = JarvisTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        if (isTeamsLoading) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = JarvisCyan, modifier = Modifier.size(24.dp))
                            }
                        } else if (teamsError != null) {
                            Text("No se pudo cargar el historial H2H de la API: $teamsError", color = JarvisRed, fontSize = 12.sp)
                        } else if (h2hResults.isEmpty()) {
                            Text(
                                "No se han encontrado enfrentamientos directos registrados oficialmente en el sistema para esta temporada.",
                                color = JarvisTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                            )
                        } else {
                            h2hResults.take(6).forEach { match ->
                                H2HMatchRow(match)
                                Divider(color = JarvisBorder.copy(alpha = 0.3f), thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            // JARVIS AI Tactical Analyzer Block
            item {
                AiComparisonBox(
                    aiResponse = aiResponse,
                    isLoading = isAiLoading,
                    onAnalyze = { viewModel.runCognitiveComparison() }
                )
            }
        } else {
            // Placeholder when selections are not complete
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.Compare,
                            contentDescription = "Comparación",
                            tint = JarvisBorder,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Completa la selección",
                            color = JarvisTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Busca y selecciona dos clubes de fútbol para ver un análisis táctico en profundidad e historial oficial.",
                            color = JarvisTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerComparisonView(viewModel: FootballViewModel) {
    val player1 by viewModel.comparePlayer1.collectAsState()
    val player2 by viewModel.comparePlayer2.collectAsState()
    val p1 = player1
    val p2 = player2

    val p1TeamQuery by viewModel.comparePlayer1TeamQuery.collectAsState()
    val p2TeamQuery by viewModel.comparePlayer2TeamQuery.collectAsState()

    val p1TeamResults by viewModel.comparePlayer1TeamResults.collectAsState()
    val p2TeamResults by viewModel.comparePlayer2TeamResults.collectAsState()

    val p1Squad by viewModel.comparePlayer1Squad.collectAsState()
    val p2Squad by viewModel.comparePlayer2Squad.collectAsState()

    val isPlayersLoading by viewModel.isComparePlayersLoading.collectAsState()
    val playersError by viewModel.comparePlayersError.collectAsState()

    val aiResponse by viewModel.comparisonAiResponse.collectAsState()
    val isAiLoading by viewModel.isComparisonAiLoading.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Selector block
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Player 1 block
                Box(modifier = Modifier.weight(1f)) {
                    if (p1 == null) {
                        PlayerWorkflowSelector(
                            label = "Jugador A",
                            teamQuery = p1TeamQuery,
                            onTeamQueryChange = { viewModel.updateComparePlayer1TeamQuery(it) },
                            teamResults = p1TeamResults,
                            onTeamSelect = { viewModel.selectComparePlayer1Team(it) },
                            squad = p1Squad,
                            onPlayerSelect = { viewModel.selectComparePlayer1(it) },
                            isLoading = isPlayersLoading
                        )
                    } else {
                        SelectedPlayerHeader(
                            container = p1,
                            label = "JUGADOR A",
                            onClear = { viewModel.clearComparePlayer1() }
                        )
                    }
                }

                // Player 2 block
                Box(modifier = Modifier.weight(1f)) {
                    if (p2 == null) {
                        PlayerWorkflowSelector(
                            label = "Jugador B",
                            teamQuery = p2TeamQuery,
                            onTeamQueryChange = { viewModel.updateComparePlayer2TeamQuery(it) },
                            teamResults = p2TeamResults,
                            onTeamSelect = { viewModel.selectComparePlayer2Team(it) },
                            squad = p2Squad,
                            onPlayerSelect = { viewModel.selectComparePlayer2(it) },
                            isLoading = isPlayersLoading
                        )
                    } else {
                        SelectedPlayerHeader(
                            container = p2,
                            label = "JUGADOR B",
                            onClear = { viewModel.clearComparePlayer2() }
                        )
                    }
                }
            }
        }

        // Stats comparison block
        if (p1 != null && p2 != null) {
            item {
                val stats1 = p1.statistics.firstOrNull()
                val stats2 = p2.statistics.firstOrNull()

                Card(
                    colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, JarvisBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Equalizer, contentDescription = "Métricas", tint = JarvisCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "ESTADÍSTICAS INDIVIDUALES (TEMPORADA)",
                                color = JarvisTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        ComparisonRow(label = "Equipo", val1 = stats1?.team?.name ?: "N/D", val2 = stats2?.team?.name ?: "N/D")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Demarcación", val1 = stats1?.games?.position ?: "N/D", val2 = stats2?.games?.position ?: "N/D")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Calificación", val1 = stats1?.games?.rating?.take(4) ?: "N/D", val2 = stats2?.games?.rating?.take(4) ?: "N/D")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Partidos", val1 = "${stats1?.games?.appearances ?: 0}", val2 = "${stats2?.games?.appearances ?: 0}")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Minutos", val1 = "${stats1?.games?.minutes ?: 0}'", val2 = "${stats2?.games?.minutes ?: 0}'")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Goles", val1 = "${stats1?.goals?.total ?: 0}", val2 = "${stats2?.goals?.total ?: 0}")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Asistencias", val1 = "${stats1?.goals?.assists ?: 0}", val2 = "${stats2?.goals?.assists ?: 0}")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Tarjetas Amarillas", val1 = "${stats1?.cards?.yellow ?: 0}", val2 = "${stats2?.cards?.yellow ?: 0}")
                        Divider(color = JarvisBorder.copy(alpha = 0.5f), thickness = 1.dp)

                        ComparisonRow(label = "Tarjetas Rojas", val1 = "${stats1?.cards?.red ?: 0}", val2 = "${stats2?.cards?.red ?: 0}")
                    }
                }
            }

            // JARVIS AI Tactical Analyzer Block
            item {
                AiComparisonBox(
                    aiResponse = aiResponse,
                    isLoading = isAiLoading,
                    onAnalyze = { viewModel.runCognitiveComparison() }
                )
            }
        } else {
            // Placeholder when selections are not complete
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = "Comparación Jugadores",
                            tint = JarvisBorder,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Completa la selección",
                            color = JarvisTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Selecciona dos equipos de fútbol para cargar sus plantillas oficiales y contrasta las estadísticas de sus jugadores.",
                            color = JarvisTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeamSearchSelector(
    label: String,
    query: String,
    onQueryChange: (String) -> Unit,
    results: List<TeamContainer>,
    onSelect: (TeamContainer) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(JarvisCardSlate, RoundedCornerShape(12.dp))
            .border(1.dp, JarvisBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = "BUSCAR $label",
            color = JarvisCyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Escribe...", color = JarvisTextSecondary, fontSize = 12.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary,
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisBorder,
                focusedContainerColor = JarvisDeepBlue,
                unfocusedContainerColor = JarvisDeepBlue
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (results.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JarvisDeepBlue, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                results.take(4).forEach { res ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(res) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = res.team.logo,
                            contentDescription = "Logo",
                            modifier = Modifier.size(24.dp).clip(CircleShape),
                            error = painterResource(android.R.drawable.ic_menu_gallery)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = res.team.name,
                            color = JarvisTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerWorkflowSelector(
    label: String,
    teamQuery: String,
    onTeamQueryChange: (String) -> Unit,
    teamResults: List<TeamContainer>,
    onTeamSelect: (TeamContainer) -> Unit,
    squad: List<TopScorerContainer>,
    onPlayerSelect: (TopScorerContainer) -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(JarvisCardSlate, RoundedCornerShape(12.dp))
            .border(1.dp, JarvisBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = JarvisCyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (squad.isEmpty()) {
            Text("Primero busca su club:", color = JarvisTextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = teamQuery,
                onValueChange = onTeamQueryChange,
                placeholder = { Text("Escribe...", color = JarvisTextSecondary, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary,
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisBorder,
                    focusedContainerColor = JarvisDeepBlue,
                    unfocusedContainerColor = JarvisDeepBlue
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = JarvisCyan, modifier = Modifier.size(16.dp))
                }
            }

            if (teamResults.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(JarvisDeepBlue, RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    teamResults.take(4).forEach { res ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTeamSelect(res) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = res.team.logo,
                                contentDescription = "Logo",
                                modifier = Modifier.size(20.dp).clip(CircleShape),
                                error = painterResource(android.R.drawable.ic_menu_gallery)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = res.team.name,
                                color = JarvisTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            Text("Selecciona jugador:", color = JarvisTextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(JarvisDeepBlue, RoundedCornerShape(8.dp))
                    .padding(4.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                squad.forEach { member ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayerSelect(member) }
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = member.player.photo,
                            contentDescription = "Foto",
                            modifier = Modifier.size(24.dp).clip(CircleShape),
                            error = painterResource(android.R.drawable.ic_menu_gallery)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = member.player.name,
                                color = JarvisTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = member.statistics.firstOrNull()?.games?.position ?: "N/D",
                                color = JarvisTextSecondary,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SelectedTeamHeader(
    teamContainer: TeamContainer,
    label: String,
    onClear: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = JarvisCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Quitar",
                    tint = JarvisTextSecondary,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onClear() }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            AsyncImage(
                model = teamContainer.team.logo,
                contentDescription = teamContainer.team.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                error = painterResource(android.R.drawable.ic_menu_gallery)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = teamContainer.team.name,
                color = JarvisTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = teamContainer.team.country ?: "Mundo",
                color = JarvisTextSecondary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SelectedPlayerHeader(
    container: TopScorerContainer,
    label: String,
    onClear: () -> Unit
) {
    val stats = container.statistics.firstOrNull()

    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = JarvisCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Quitar",
                    tint = JarvisTextSecondary,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onClear() }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            AsyncImage(
                model = container.player.photo,
                contentDescription = container.player.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(2.dp, JarvisCyan, CircleShape),
                error = painterResource(android.R.drawable.ic_menu_gallery)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = container.player.name,
                color = JarvisTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stats?.team?.name ?: "N/D",
                color = JarvisCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${container.player.nationality ?: "Mundo"} • ${container.player.age ?: "N/D"} años",
                color = JarvisTextSecondary,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ComparisonRow(label: String, val1: String, val2: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = JarvisTextSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = val1,
                color = JarvisTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "vs",
                color = JarvisCyan.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Text(
                text = val2,
                color = JarvisTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun H2HMatchRow(match: FixtureContainer) {
    val homeName = match.teams.home.name
    val awayName = match.teams.away.name
    val homeLogo = match.teams.home.logo
    val awayLogo = match.teams.away.logo
    val homeGoals = match.goals.home
    val awayGoals = match.goals.away

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Home Logo & Name
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = homeLogo,
                contentDescription = "Escudo",
                modifier = Modifier.size(24.dp).clip(CircleShape),
                error = painterResource(android.R.drawable.ic_menu_gallery)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = homeName,
                color = JarvisTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Scores Box
        Row(
            modifier = Modifier
                .width(64.dp)
                .background(JarvisDeepBlue, RoundedCornerShape(6.dp))
                .border(1.dp, JarvisBorder, RoundedCornerShape(6.dp))
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${homeGoals ?: 0}",
                color = if (homeGoals != null && awayGoals != null && homeGoals > awayGoals) JarvisCyan else JarvisTextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
            Text(
                text = " - ",
                color = JarvisTextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "${awayGoals ?: 0}",
                color = if (homeGoals != null && awayGoals != null && awayGoals > homeGoals) JarvisCyan else JarvisTextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
        }

        // Away Name & Logo
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = awayName,
                color = JarvisTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.width(6.dp))
            AsyncImage(
                model = awayLogo,
                contentDescription = "Escudo",
                modifier = Modifier.size(24.dp).clip(CircleShape),
                error = painterResource(android.R.drawable.ic_menu_gallery)
            )
        }
    }
}

@Composable
fun AiComparisonBox(
    aiResponse: String?,
    isLoading: Boolean,
    onAnalyze: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardSlate),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Psychology,
                    contentDescription = "Análisis IA",
                    tint = JarvisCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "ANÁLISIS COGNITIVO JARVIS",
                        color = JarvisCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Genera un reporte táctico con Inteligencia Artificial",
                        color = JarvisTextSecondary,
                        fontSize = 10.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = JarvisCyan, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "JARVIS está calculando variables y formulando informe táctico...",
                        color = JarvisCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (aiResponse != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(JarvisDeepBlue, RoundedCornerShape(8.dp))
                        .border(1.dp, JarvisBorder, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = aiResponse,
                        color = JarvisTextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAnalyze,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JarvisCyan.copy(alpha = 0.12f),
                        contentColor = JarvisCyan
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, JarvisCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Regenerar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REGENERAR REPORTE COGNITIVO", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else {
                Button(
                    onClick = onAnalyze,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JarvisCyan,
                        contentColor = OnPrimaryDark
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_compare_button")
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = "Generar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("GENERAR COMPARACIÓN CON IA", fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 0.5.sp)
                }
            }
        }
    }
}
