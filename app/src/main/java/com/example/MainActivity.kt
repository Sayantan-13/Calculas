package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.data.VaultDatabase
import com.example.data.VaultRepository
import com.example.ui.VaultApp
import com.example.ui.VaultViewModel
import com.example.ui.VaultViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  // Initialize Room Database, DAO and Repository
  private val database by lazy {
    Room.databaseBuilder(
      applicationContext,
      VaultDatabase::class.java,
      "vault_secure_database.db"
    ).build()
  }

  private val repository by lazy {
    VaultRepository(applicationContext, database.dao)
  }

  // Inject Factory structured ViewModel
  private val viewModel: VaultViewModel by viewModels {
    VaultViewModelFactory(repository)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme(darkTheme = false, dynamicColor = false) { // Enforce elegant Light M3 Professional Polish theme
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          VaultApp(viewModel = viewModel)
        }
      }
    }
  }
}

