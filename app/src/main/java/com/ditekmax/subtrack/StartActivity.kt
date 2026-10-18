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

class StartActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("SubTrackLifecycle", "StartActivity: onCreate")
        enableEdgeToEdge()
        setContent {
            SubTrackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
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

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SubTrackTheme {
        Greeting("Android")
    }
}