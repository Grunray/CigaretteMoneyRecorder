package com.cigarette.recorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.cigarette.recorder.data.AppDatabase
import com.cigarette.recorder.repository.RecordRepository
import com.cigarette.recorder.ui.screen.MainScreen
import com.cigarette.recorder.ui.theme.CigaretteRecorderTheme
import com.cigarette.recorder.ui.viewmodel.RecordViewModel
import com.cigarette.recorder.ui.viewmodel.RecordViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = RecordRepository(database)
        val viewModelFactory = RecordViewModelFactory(repository)
        val viewModel: RecordViewModel by viewModels { viewModelFactory }
        
        setContent {
            CigaretteRecorderTheme {
                val records by viewModel.records.collectAsState()
                val stats by viewModel.stats.collectAsState()
                val selectedYear by viewModel.selectedYear.collectAsState()
                val selectedMonth by viewModel.selectedMonth.collectAsState()
                val selectedDay by viewModel.selectedDay.collectAsState()
                
                MainScreen(
                    viewModel = viewModel,
                    records = records,
                    stats = stats,
                    selectedYear = selectedYear,
                    selectedMonth = selectedMonth,
                    selectedDay = selectedDay
                )
            }
        }
    }
}

