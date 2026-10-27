package com.ditekmax.subtrack

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun ScreenLifecycleLogger(
    screenName: String,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, screenName) {
        Log.d(
            "SubTrackLifecycle",
            "$screenName: COMPOSITION_ENTER",
        )

        val observer = LifecycleEventObserver { _, event ->
            Log.d(
                "SubTrackLifecycle",
                "$screenName: ${event.name}",
            )
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            Log.d(
                "SubTrackLifecycle",
                "$screenName: COMPOSITION_EXIT",
            )
        }
    }
}