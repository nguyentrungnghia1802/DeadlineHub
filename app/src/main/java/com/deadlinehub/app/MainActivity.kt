package com.deadlinehub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.deadlinehub.app.ui.DeadlineHubApp
import com.deadlinehub.app.worker.CleanupScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DeadlineHubApp()
        }
    }

    override fun onResume() {
        super.onResume()
        CleanupScheduler.enqueueOpportunistic(this)
    }
}
