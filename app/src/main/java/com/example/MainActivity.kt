package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CareGuidelinesScreen
import com.example.ui.screens.EducationHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecoveryTrackerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: MainViewModel = viewModel()
        MainAppContent(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
  val currentScreen by viewModel.currentScreen.collectAsState()

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      NavigationBar(modifier = Modifier.testTag("app_bottom_bar")) {
        // Tab 1: Education
        NavigationBarItem(
          selected = currentScreen == AppScreen.EDUCATION,
          onClick = { viewModel.navigateTo(AppScreen.EDUCATION) },
          label = { Text("คลังความรู้", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
          icon = { Icon(Icons.Default.Home, contentDescription = "คลังความรู้", modifier = Modifier.size(22.dp)) },
          modifier = Modifier.testTag("nav_tab_education")
        )
        // Tab 2: Tracker
        NavigationBarItem(
          selected = currentScreen == AppScreen.TRACKER,
          onClick = { viewModel.navigateTo(AppScreen.TRACKER) },
          label = { Text("ติดตามฟื้นตัว", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
          icon = { Icon(Icons.Default.Favorite, contentDescription = "ติดตามฟื้นตัว", modifier = Modifier.size(22.dp)) },
          modifier = Modifier.testTag("nav_tab_tracker")
        )
        // Tab 3: Care Guidelines
        NavigationBarItem(
          selected = currentScreen == AppScreen.GUIDELINES,
          onClick = { viewModel.navigateTo(AppScreen.GUIDELINES) },
          label = { Text("คำแนะนำอาการ", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
          icon = { Icon(Icons.Default.Info, contentDescription = "คำแนะนำอาการ", modifier = Modifier.size(22.dp)) },
          modifier = Modifier.testTag("nav_tab_guidelines")
        )
        // Tab 4: Profile
        NavigationBarItem(
          selected = currentScreen == AppScreen.PROFILE,
          onClick = { viewModel.navigateTo(AppScreen.PROFILE) },
          label = { Text("ข้อมูลคุณแม่", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
          icon = { Icon(Icons.Default.Person, contentDescription = "ข้อมูลคุณแม่", modifier = Modifier.size(22.dp)) },
          modifier = Modifier.testTag("nav_tab_profile")
        )
      }
    }
  ) { innerPadding ->
    // Display screen matched content
    when (currentScreen) {
      AppScreen.EDUCATION -> {
        EducationHubScreen(
          viewModel = viewModel,
          modifier = Modifier.padding(innerPadding)
        )
      }
      AppScreen.TRACKER -> {
        RecoveryTrackerScreen(
          viewModel = viewModel,
          modifier = Modifier.padding(innerPadding)
        )
      }
      AppScreen.GUIDELINES -> {
        CareGuidelinesScreen(
          modifier = Modifier.padding(innerPadding)
        )
      }
      AppScreen.PROFILE -> {
        ProfileScreen(
          viewModel = viewModel,
          modifier = Modifier.padding(innerPadding)
        )
      }
    }
  }
}

