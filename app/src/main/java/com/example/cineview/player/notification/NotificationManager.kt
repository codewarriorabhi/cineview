package com.example.cineview.player.notification

import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerNotificationManager
import com.example.cineview.R

@UnstableApi
class CineviewNotificationManager(
    private val context: Context,
    private val player: ExoPlayer
) {
    private var notificationManager: PlayerNotificationManager? = null

    init {
        val adapter = object : PlayerNotificationManager.MediaDescriptionAdapter {
            override fun getCurrentContentTitle(player: Player): CharSequence {
                return player.currentMediaItem?.mediaMetadata?.title ?: "CineView"
            }

            override fun createCurrentContentIntent(player: Player): PendingIntent? {
                return null
            }

            override fun getCurrentContentText(player: Player): CharSequence? {
                return player.currentMediaItem?.mediaMetadata?.artist
            }

            override fun getCurrentLargeIcon(
                player: Player,
                callback: PlayerNotificationManager.BitmapCallback
            ): Bitmap? {
                return null
            }
        }

        notificationManager = PlayerNotificationManager.Builder(
            context,
            NOTIFICATION_ID,
            CHANNEL_ID
        ).setChannelNameResourceId(R.string.channel_name)
            .setChannelDescriptionResourceId(R.string.channel_desc)
            .setSmallIconResourceId(R.drawable.ic_launcher_foreground)
            .setMediaDescriptionAdapter(adapter)
            .build().apply {
                setPlayer(player)
            }
    }

    fun release() {
        notificationManager?.setPlayer(null)
        notificationManager = null
    }

    companion object {
        const val NOTIFICATION_ID = 101
        const val CHANNEL_ID = "cineview_playback_channel"
    }
}
