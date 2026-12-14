package dev.purrsi.gram.push

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.purrsi.gram.R
import dev.purrsi.gram.core.notifications.PurrsiChannel
import javax.inject.Inject

/**
 * Tells the user that push stopped (`docs/adr/0043-unifiedpush-for-foss.md`, point 4): the distributor ended or
 * refused an account's registration, and the switch turned off. It suggests "Keep connected" and turning push on
 * again; a tap opens Purrsi.
 */
class UnifiedPushNotice
    @Inject
    internal constructor(
        @param:ApplicationContext private val context: Context,
    ) {
        // Checked right here: on Android 13+ posting needs the runtime permission, before it never does.
        @SuppressLint("MissingPermission")
        fun lost(slot: Int) {
            val allowed =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            if (!allowed) return
            val open = context.packageManager.getLaunchIntentForPackage(context.packageName)
            val notification =
                NotificationCompat
                    .Builder(context, PurrsiChannel.Other.idFor(slot))
                    .setSmallIcon(dev.purrsi.gram.core.notifications.R.drawable.ic_notification)
                    .setContentTitle(context.getString(R.string.unified_push_lost_title))
                    .setContentText(context.getString(R.string.unified_push_lost_text))
                    .setStyle(
                        NotificationCompat.BigTextStyle().bigText(context.getString(R.string.unified_push_lost_text)),
                    ).setAutoCancel(true)
                    .apply {
                        open?.let {
                            setContentIntent(
                                PendingIntent.getActivity(
                                    context,
                                    NOTICE_ID,
                                    it,
                                    PendingIntent.FLAG_IMMUTABLE,
                                ),
                            )
                        }
                    }.build()
            NotificationManagerCompat.from(context).notify(TAG, NOTICE_ID, notification)
        }

        private companion object {
            const val TAG = "unified_push"
            const val NOTICE_ID = 1
        }
    }
