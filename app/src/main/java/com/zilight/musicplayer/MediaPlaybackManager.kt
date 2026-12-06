
package com.zilight.musicplayer

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

class MediaPlaybackManager(
    private val context: Context
) {

    private var controllerFuture:
        ListenableFuture<MediaController>? = null

    fun connect(
        onConnected: (MediaController) -> Unit
    ) {
        val sessionToken = SessionToken(
            context,
            ComponentName(
                context,
                PlaybackService::class.java
            )
        )

        controllerFuture =
            MediaController.Builder(
                context,
                sessionToken
            ).buildAsync()

        controllerFuture?.addListener(
            {
                val controller =
                    controllerFuture?.get()

                if (controller != null) {
                    onConnected(controller)
                }
            },
            context.mainExecutor
        )
    }

    fun play(uri: String) {
        val controller =
            controllerFuture?.takeIf {
                it.isDone && !it.isCancelled
            }?.get() ?: return

        controller.setMediaItem(
            MediaItem.fromUri(uri)
        )

        controller.prepare()
        controller.play()
    }

    fun pause() {
        controllerFuture?.takeIf {
            it.isDone && !it.isCancelled
        }?.get()?.pause()
    }

    fun release() {
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }

        controllerFuture = null
    }
}
