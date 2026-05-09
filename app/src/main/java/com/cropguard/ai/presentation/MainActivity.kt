package com.cropguard.ai.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.activity.viewModels
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.cropguard.ai.R
import com.cropguard.ai.presentation.navigation.CropGuardNavGraph
import com.cropguard.ai.presentation.theme.CropGuardTheme
import com.cropguard.ai.util.InAppUpdateManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var inAppUpdateManager: InAppUpdateManager
    
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        inAppUpdateManager.checkForUpdates(this)
        enableEdgeToEdge()
        setContent {
            CropGuardTheme {
                val isRooted by viewModel.isRooted.collectAsState()
                var showRootWarning by remember { mutableStateOf(false) }
                
                // Show warning once if rooted
                remember(isRooted) {
                    if (isRooted) showRootWarning = true
                    Unit
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    CropGuardNavGraph()
                }

                if (showRootWarning) {
                    AlertDialog(
                        onDismissRequest = { showRootWarning = false },
                        title = { Text(stringResource(R.string.security_root_detected_title)) },
                        text = { Text(stringResource(R.string.security_root_detected_body)) },
                        confirmButton = {
                            TextButton(onClick = { showRootWarning = false }) {
                                Text(stringResource(R.string.common_ok))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        inAppUpdateManager.resumeUpdate(this)
        viewModel.onResume()
    }
}
