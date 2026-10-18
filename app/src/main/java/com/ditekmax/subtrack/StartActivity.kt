package com.ditekmax.subtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ditekmax.subtrack.ui.theme.SubTrackTheme
import android.util.Log
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import com.ditekmax.subtrack.ui.theme.SubTrackBackground

class StartActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("SubTrackLifecycle", "StartActivity: onCreate")
        enableEdgeToEdge()
        setContent {
            SubTrackTheme {
                SubTrackBackground {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent
                    ) { innerPadding ->
                        Greeting(
                            name = "Android",
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("SubTrackLifecycle", "StartActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("SubTrackLifecycle", "StartActivity: onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("SubTrackLifecycle", "StartActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("SubTrackLifecycle", "StartActivity: onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d("SubTrackLifecycle", "StartActivity: onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("SubTrackLifecycle", "StartActivity: onDestroy")
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(
    name = "Светлая тема",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    widthDp = 360,
    heightDp = 800
)
@Preview(
    name = "Тёмная тема",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 360,
    heightDp = 800
)
@Composable
fun GreetingPreview() {
    SubTrackTheme {
        SubTrackBackground {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent
            ) { innerPadding ->
                Greeting(
                    name = "Android",
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}