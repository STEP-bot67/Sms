package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DashboardScreen
import com.example.ui.SectionDetailScreen
import com.example.ui.SmsViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: SmsViewModel = viewModel()
        val selectedSectionId by viewModel.selectedSectionId.collectAsState()

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          if (selectedSectionId == null) {
            DashboardScreen(
              viewModel = viewModel,
              modifier = Modifier.padding(innerPadding)
            )
          } else {
            SectionDetailScreen(
              viewModel = viewModel,
              sectionId = selectedSectionId!!,
              modifier = Modifier.padding(innerPadding)
            )
          }
        }
      }
    }
  }
}
