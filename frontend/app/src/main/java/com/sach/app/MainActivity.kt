package com.sach.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sach.app.navigation.SachNavGraph
import com.sach.app.ui.i18n.SachLocalizationProvider
import com.sach.app.ui.theme.SachTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SachTheme {
                com.sach.app.core.permissions.RequestAppPermissionsEffect()
                SachLocalizationProvider {
                    SachNavGraph()
                }
            }
        }
    }
}
