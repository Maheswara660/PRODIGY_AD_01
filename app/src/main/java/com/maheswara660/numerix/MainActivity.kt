package com.maheswara660.numerix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.maheswara660.numerix.ui.CalculatorScreen
import com.maheswara660.numerix.ui.theme.NumerixTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NumerixTheme {
                CalculatorScreen(viewModel = viewModel)
            }
        }
    }
}