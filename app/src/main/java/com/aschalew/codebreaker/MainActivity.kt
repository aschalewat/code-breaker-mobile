package com.aschalew.codebreaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.aschalew.codebreaker.ui.GameScreen
import com.aschalew.codebreaker.ui.GameViewModel
import com.aschalew.codebreaker.ui.theme.CodeBreakerTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeBreakerTheme { GameScreen(viewModel) }
        }
    }
}
