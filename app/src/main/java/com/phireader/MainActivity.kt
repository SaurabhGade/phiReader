package com.phireader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.phireader.data.local.AppDatabase
import com.phireader.data.remote.AppwriteConfig
import com.phireader.data.remote.AppwriteRemoteDataSource
import com.phireader.data.repository.ReadingRepositoryImpl
import com.phireader.ui.navigation.AppNavHost
import com.phireader.ui.theme.PhiReaderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getInstance(applicationContext)
        val remoteDataSource = AppwriteRemoteDataSource(AppwriteConfig.createClient(applicationContext))
        val repository = ReadingRepositoryImpl(db, remoteDataSource)

        setContent {
            PhiReaderTheme {
                AppNavHost(repository)
            }
        }
    }
}
