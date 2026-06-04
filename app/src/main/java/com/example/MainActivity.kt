package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.SalonDatabase
import com.example.data.SalonRepository
import com.example.ui.SalonApp
import com.example.ui.SalonViewModel
import com.example.ui.SalonViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-Edge is enabled automatically for consistent border/bar drawing
        enableEdgeToEdge()
        
        // Initialize local Room DB and repository under lifecycleScope
        val database = SalonDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = SalonRepository(database.salonDao)
        
        // Instantiate the master SalonViewModel using our robust ModelFactory
        val factory = SalonViewModelFactory(repository, applicationContext)
        val viewModel = ViewModelProvider(this, factory)[SalonViewModel::class.java]

        setContent {
            MyApplicationTheme {
                SalonApp(viewModel = viewModel)
            }
        }
    }
}
