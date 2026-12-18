package com.sortinghat.app

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sortinghat.app.ui.SortingHatScreen
import com.sortinghat.app.ui.SortingHatViewModel
import com.sortinghat.app.ui.theme.SortingHatTheme

/**
 * Single activity entry point for the Sorting Hat application.
 * Manages screen keep-awake and hardware volume key secret pocket trigger.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: SortingHatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen awake for continuous live crowd events
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            SortingHatTheme {
                val state by viewModel.uiState.collectAsState()

                // Display toast notification if any fallback/error occurs
                LaunchedEffect(state.statusNotification) {
                    state.statusNotification?.let { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                        viewModel.dismissNotification()
                    }
                }

                SortingHatScreen(
                    state = state,
                    onTriggerSort = { viewModel.triggerSort() },
                    onStopAudio = { viewModel.stopAudio() }
                )
            }
        }
    }

    /**
     * Intercepts KEYCODE_VOLUME_DOWN for secret pocket triggering.
     * Consumes the event (returns true) so the system media volume is not altered.
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            // Secret mode: Trigger the sorting sequence without changing volume
            viewModel.triggerSort()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    /**
     * Consumes KEYCODE_VOLUME_DOWN key-up event as well to prevent any system volume popup.
     */
    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}
