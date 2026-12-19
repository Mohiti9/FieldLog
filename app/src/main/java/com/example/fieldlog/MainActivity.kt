package com.example.fieldlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fieldlog.ui.screen.VisitSyncApp
import com.example.fieldlog.ui.theme.FieldLogTheme
import com.example.fieldlog.ui.viewmodel.VisitsViewModel
import com.example.fieldlog.ui.viewmodel.VisitsViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VisitSyncApplication
        val factory = VisitsViewModelFactory(app.container)
        setContent {
            FieldLogTheme {
                val viewModel: VisitsViewModel = viewModel(factory = factory)
                VisitSyncApp(viewModel)
            }
        }
    }
}
