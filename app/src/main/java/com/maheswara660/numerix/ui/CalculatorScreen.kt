package com.maheswara660.numerix.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maheswara660.numerix.CalculatorUiState
import com.maheswara660.numerix.CalculatorViewModel
import com.maheswara660.numerix.HistoryItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showHistorySheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Numerix",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Display Section
            DisplaySection(
                uiState = uiState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Keypad Grid
            KeypadGrid(
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            HistorySheetContent(
                history = uiState.history,
                onSelectItem = { item ->
                    viewModel.onSelectHistoryItem(item)
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        showHistorySheet = false
                    }
                },
                onClearHistory = { viewModel.onClearHistoryClick() }
            )
        }
    }
}

@Composable
fun DisplaySection(
    uiState: CalculatorUiState,
    modifier: Modifier = Modifier
) {
    val exprScrollState = rememberScrollState()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false
            )
            .clip(RoundedCornerShape(28.dp)),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            // Error Toast Banner
            AnimatedVisibility(
                visible = uiState.errorMessage != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.errorMessage ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Live Expression Text
            Text(
                text = if (uiState.expression.isEmpty()) " " else uiState.expression,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScrollState, reverseScrolling = true)
                    .padding(bottom = 8.dp)
            )

            // Main Output Result Text
            Text(
                text = uiState.displayResult,
                fontSize = when {
                    uiState.displayResult.length > 12 -> 32.sp
                    uiState.displayResult.length > 8 -> 42.sp
                    else -> 52.sp
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            )
        }
    }
}

@Composable
fun KeypadGrid(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val actionBg = MaterialTheme.colorScheme.surfaceVariant
    val actionText = MaterialTheme.colorScheme.onSurfaceVariant

    val operatorBg = MaterialTheme.colorScheme.secondaryContainer
    val operatorText = MaterialTheme.colorScheme.onSecondaryContainer

    val numberBg = MaterialTheme.colorScheme.surface
    val numberText = MaterialTheme.colorScheme.onSurface

    val equalsBg = MaterialTheme.colorScheme.primary
    val equalsText = MaterialTheme.colorScheme.onPrimary

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row 1: AC, ⌫, %, ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NumerixButton(
                text = "AC",
                backgroundColor = actionBg,
                textColor = actionText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onClearClick() }
            )
            NumerixButton(
                text = "⌫",
                backgroundColor = actionBg,
                textColor = actionText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onBackspaceClick() }
            )
            NumerixButton(
                text = "%",
                backgroundColor = actionBg,
                textColor = actionText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onPercentageClick() }
            )
            NumerixButton(
                text = "÷",
                backgroundColor = operatorBg,
                textColor = operatorText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onOperatorClick("÷") }
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NumerixButton(
                text = "7",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("7") }
            )
            NumerixButton(
                text = "8",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("8") }
            )
            NumerixButton(
                text = "9",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("9") }
            )
            NumerixButton(
                text = "×",
                backgroundColor = operatorBg,
                textColor = operatorText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onOperatorClick("×") }
            )
        }

        // Row 3: 4, 5, 6, -
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NumerixButton(
                text = "4",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("4") }
            )
            NumerixButton(
                text = "5",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("5") }
            )
            NumerixButton(
                text = "6",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("6") }
            )
            NumerixButton(
                text = "-",
                backgroundColor = operatorBg,
                textColor = operatorText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onOperatorClick("-") }
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NumerixButton(
                text = "1",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("1") }
            )
            NumerixButton(
                text = "2",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("2") }
            )
            NumerixButton(
                text = "3",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("3") }
            )
            NumerixButton(
                text = "+",
                backgroundColor = operatorBg,
                textColor = operatorText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onOperatorClick("+") }
            )
        }

        // Row 5: ±, 0, ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NumerixButton(
                text = "±",
                backgroundColor = actionBg,
                textColor = actionText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onToggleSignClick() }
            )
            NumerixButton(
                text = "0",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onNumberClick("0") }
            )
            NumerixButton(
                text = ".",
                backgroundColor = numberBg,
                textColor = numberText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onDecimalClick() }
            )
            NumerixButton(
                text = "=",
                backgroundColor = equalsBg,
                textColor = equalsText,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onCalculateClick() }
            )
        }
    }
}

@Composable
fun NumerixButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "buttonScale"
    )

    Surface(
        modifier = modifier
            .scale(buttonScale)
            .aspectRatio(1.15f)
            .shadow(
                elevation = if (isPressed) 1.dp else 3.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        color = backgroundColor,
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

@Composable
fun HistorySheetContent(
    history: List<HistoryItem>,
    onSelectItem: (HistoryItem) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "History",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (history.isNotEmpty()) {
                TextButton(onClick = onClearHistory) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Clear History",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Clear", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No past calculations",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(280.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectItem(item) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = item.expression,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "= ${item.result}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
