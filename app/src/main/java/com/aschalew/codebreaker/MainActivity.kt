package com.aschalew.codebreaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aschalew.codebreaker.audio.PrefsSettingsStore
import com.aschalew.codebreaker.audio.SynthSoundPlayer
import com.aschalew.codebreaker.ui.GameScreen
import com.aschalew.codebreaker.ui.GameViewModel
import com.aschalew.codebreaker.ui.theme.CodeBreakerTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GameViewModel(settings = PrefsSettingsStore(applicationContext)) as T
        }
    }
    private val soundPlayer = SynthSoundPlayer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeBreakerTheme { GameScreen(viewModel, soundPlayer) }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) soundPlayer.release()
    }
}
