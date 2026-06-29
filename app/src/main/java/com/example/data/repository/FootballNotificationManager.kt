package com.example.data.repository

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.data.model.EventInfo
import com.example.data.model.FixtureContainer

object FootballNotificationManager {
    private const val TAG = "FootballNotification"
    private const val CHANNEL_ID = "jarvis_football_events"
    private const val PREFS_NAME = "football_notifs_prefs"
    
    // Preference Keys
    const val PREF_GOALS = "notify_goals"
    const val PREF_RED_CARDS = "notify_red_cards"
    const val PREF_SUBSTITUTIONS = "notify_substitutions"
    const val PREF_FULLTIME = "notify_fulltime"
    const val PREF_FOLLOWED_MATCHES = "followed_matches_ids"
    const val PREF_NOTIFIED_SIGNATURES = "notified_signatures"

    fun initNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Eventos de JARVIS Football"
            val descriptionText = "Notificaciones sobre goles, tarjetas, cambios y resultados finales en tiempo real"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableLights(true)
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Notification channel initialized successfully")
        }
    }

    fun getFollowedMatches(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(PREF_FOLLOWED_MATCHES, emptySet()) ?: emptySet()
    }

    fun followMatch(context: Context, fixtureId: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getFollowedMatches(context).toMutableSet()
        current.add(fixtureId.toString())
        prefs.edit().putStringSet(PREF_FOLLOWED_MATCHES, current).apply()
        Log.d(TAG, "Followed match: $fixtureId")
    }

    fun unfollowMatch(context: Context, fixtureId: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getFollowedMatches(context).toMutableSet()
        current.remove(fixtureId.toString())
        prefs.edit().putStringSet(PREF_FOLLOWED_MATCHES, current).apply()
        Log.d(TAG, "Unfollowed match: $fixtureId")
    }

    fun isMatchFollowed(context: Context, fixtureId: Int): Boolean {
        return getFollowedMatches(context).contains(fixtureId.toString())
    }

    // Setting getters / setters
    fun isSettingEnabled(context: Context, key: String, default: Boolean = true): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(key, default)
    }

    fun setSettingEnabled(context: Context, key: String, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(key, enabled).apply()
        Log.d(TAG, "Updated setting $key to $enabled")
    }

    fun checkAndNotifyEvents(context: Context, match: FixtureContainer) {
        val fixtureId = match.fixture.id
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val notifiedSigs = prefs.getStringSet(PREF_NOTIFIED_SIGNATURES, emptySet())?.toMutableSet() ?: mutableSetOf()

        // 1. Check Fulltime Result
        val isFullTime = match.fixture.status.short == "FT"
        if (isFullTime) {
            val ftSig = "${fixtureId}_FT"
            if (!notifiedSigs.contains(ftSig)) {
                if (isSettingEnabled(context, PREF_FULLTIME)) {
                    val homeTeam = match.teams.home.name
                    val awayTeam = match.teams.away.name
                    val homeGoals = match.goals.home ?: 0
                    val awayGoals = match.goals.away ?: 0
                    val title = "🏁 ¡Resultado Final: $homeTeam $homeGoals - $awayGoals $awayTeam!"
                    val message = "El encuentro ha finalizado. Estadio: ${match.fixture.venue?.name ?: "Desconocido"}"
                    
                    showNotification(context, fixtureId * 10, title, message)
                }
                notifiedSigs.add(ftSig)
                prefs.edit().putStringSet(PREF_NOTIFIED_SIGNATURES, notifiedSigs).apply()
            }
        }

        // 2. Check Match Events
        match.events?.forEach { event ->
            val elapsed = event.time.elapsed
            val extra = event.time.extra
            val elapsedStr = if (extra != null) "$elapsed+$extra" else "$elapsed"
            val eventType = event.type ?: ""
            val detail = event.detail ?: ""
            val playerName = event.player.name ?: "Jugador"
            val teamName = event.team.name
            
            val signature = "${fixtureId}_${eventType}_${elapsedStr}_${playerName.replace(" ", "_")}"
            
            if (!notifiedSigs.contains(signature)) {
                var notified = false
                
                when {
                    eventType.equals("Goal", ignoreCase = true) -> {
                        if (isSettingEnabled(context, PREF_GOALS)) {
                            val isPenalty = detail.equals("Penalty", ignoreCase = true)
                            val isOwnGoal = detail.equals("Own Goal", ignoreCase = true)
                            val goalTypeSuffix = when {
                                isPenalty -> " (Penalti)"
                                isOwnGoal -> " (Autogol)"
                                else -> ""
                            }
                            val title = "⚽ ¡GOOOOOL de $teamName! $elapsedStr'"
                            val message = "$playerName marca el gol$goalTypeSuffix. Marcador: ${match.teams.home.name} ${match.goals.home ?: 0} - ${match.goals.away ?: 0} ${match.teams.away.name}"
                            showNotification(context, event.hashCode(), title, message)
                            notified = true
                        }
                    }
                    eventType.equals("Card", ignoreCase = true) && (detail.contains("Red", ignoreCase = true) || detail.contains("YellowRed", ignoreCase = true)) -> {
                        if (isSettingEnabled(context, PREF_RED_CARDS)) {
                            val title = "🟥 ¡TARJETA ROJA en $teamName! $elapsedStr'"
                            val message = "$playerName es expulsado del terreno de juego."
                            showNotification(context, event.hashCode(), title, message)
                            notified = true
                        }
                    }
                    eventType.equals("subst", ignoreCase = true) -> {
                        if (isSettingEnabled(context, PREF_SUBSTITUTIONS)) {
                            val assistName = event.assist?.name ?: "Compañero"
                            val title = "🔄 Cambio en $teamName $elapsedStr'"
                            val message = "Sale: $playerName ➔ Entra: $assistName"
                            showNotification(context, event.hashCode(), title, message)
                            notified = true
                        }
                    }
                }
                
                // Even if the preference was off, we add the signature to avoid getting spammed if they toggle it on later
                notifiedSigs.add(signature)
                prefs.edit().putStringSet(PREF_NOTIFIED_SIGNATURES, notifiedSigs).apply()
            }
        }
    }

    private fun showNotification(context: Context, id: Int, title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_EVENT)

        try {
            with(NotificationManagerCompat.from(context)) {
                // Check permission for Android 13+
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        notify(id, builder.build())
                        Log.d(TAG, "Notification fired: $title")
                    } else {
                        Log.w(TAG, "POST_NOTIFICATIONS permission not granted, skipping notification")
                    }
                } else {
                    notify(id, builder.build())
                    Log.d(TAG, "Notification fired: $title")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error firing notification", e)
        }
    }
}
