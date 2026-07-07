package com.gogopro.player.goplayerpro.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.gogopro.player.goplayerpro.ui.navigation.GoPlayerNav
import com.gogopro.player.goplayerpro.ui.theme.GoPlayerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val permission = if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_VIDEO else Manifest.permission.READ_EXTERNAL_STORAGE

        val launcher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* recompose handles it */ }

        setContent { GoPlayerTheme { GoPlayerNav() } }

        if (checkSelfPermission(permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            launcher.launch(permission)
        }
    }
}