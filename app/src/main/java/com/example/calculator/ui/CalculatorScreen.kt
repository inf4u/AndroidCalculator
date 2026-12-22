package com.example.calculator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.CalculatorUiState
import com.example.calculator.CalculatorViewModel
import com.example.calculator.ErrorType
import com.example.calculator.HistoryItem
import com.example.calculator.R
import com.example.calculator.ui.theme.LocalCalculatorColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel,
    isDarkTheme: Boolean
) {
    val colors = LocalCalculatorColors.current
    var showHistory by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        TopActionBar(
            isScientific = state.isScientific,
            isDarkTheme = isDarkTheme,
            historyCount = state.history.size,
            onToggleScientific = viewModel::onToggleScientific,
            onOpenHistory = { showHistory = true },
            onToggleTheme = { viewModel.onToggleTheme(isDarkTheme) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        DisplayCard(
            expression = state.expression,
            previewResult = state.previewResult,
            errorType = state.errorType,
            useDegrees = state.useDegrees,
            isScientific = state.isScientific,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedVisibility(
            visible = state.isScientific,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            ScientificPad(
                useDegrees = state.useDegrees,
                onToggleAngle = viewModel::onToggleAngleUnit,
                onFunction = viewModel::onFunction,
                onConstant = viewModel::onConstant,
                onOperator = viewModel::onOperator,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        StandardKeypad(
            onDigit = viewModel::onDigit,
            onDecimal = viewModel::onDecimal,
            onOperator = viewModel::onOperator,
            onPercent = viewModel::onPercent,
            onParenthesis = viewModel::onParenthesis,
            onClear = viewModel::onClear,
            onBackspace = viewModel::onBackspace,
            onEquals = viewModel::onEquals,
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (state.isScientific) 1.55f else 1.85f)
        )
    }

    if (showHistory) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistory = false },
            sheetState = sheetState,
            containerColor = colors.sheetBackground
        ) {
            HistorySheetContent(
                history = state.history,
                onSelect = { itemValue ->
                    viewModel.onSelectHistoryItem(itemValue)
                    showHistory = false
                },
                onClearAll = viewModel::onClearHistory
            )
        }
    }
}

@Composable
private fun TopActionBar(
    isScientific: Boolean,
    isDarkTheme: Boolean,
    historyCount: Int,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val colors = LocalCalculatorColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.app_name),
            color = colors.displayText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = if (isScientific) colors.operatorKey else colors.utilityKey,
                shape = CircleShape,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onToggleScientific)
            ) {
                Text(
                    text = stringResource(
                        if (isScientific) R.string.basic_mode else R.string.scientific_mode
                    ),
                    color = if (isScientific) colors.operatorKeyText else colors.utilityKeyText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }

            IconButton(onClick = onOpenHistory) {
                Box {
                    Icon(
                        painter = painterResource(R.drawable.ic_history),
                        contentDescription = stringResource(R.string.history_title),
                        tint = colors.displayText
                    )
                    if (historyCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(colors.equalsKey)
                        )
                    }
                }
            }

            IconButton(onClick = onToggleTheme) {
                Icon(
                    painter = painterResource(
                        if (isDarkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
                    ),
                    contentDescription = stringResource(R.string.toggle_theme),
                    tint = colors.displayText
                )
            }
        }
    }
}

@Composable
private fun DisplayCard(
    expression: String,
    previewResult: String,
    errorType: ErrorType?,
    useDegrees: Boolean,
    isScientific: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scrollState = rememberScrollState()

    LaunchedEffect(expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val errorMessage = when (errorType) {
        ErrorType.DIVISION_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
        ErrorType.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
        ErrorType.MATH_ERROR -> stringResource(R.string.error_math)
        null -> null
    }

    val expressionFontSize = when {
        expression.length > 18 -> 30.sp
        expression.length > 12 -> 38.sp
        else -> 48.sp
    }

    Surface(
        modifier = modifier,
        color = colors.displaySurface,
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isScientific) {
                    Surface(
                        color = colors.utilityKey,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (useDegrees) "DEG" else "RAD",
                            color = colors.utilityKeyText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(1.dp))
                }
            }

            // Force LTR for mathematical expressions and digits even when app UI is RTL
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = expression.ifEmpty { "0" },
                            color = if (expression.isEmpty()) colors.previewText else colors.displayText,
                            fontSize = expressionFontSize,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.End
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        when {
                            errorMessage != null -> {
                                Text(
                                    text = errorMessage,
                                    color = colors.errorText,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            previewResult.isNotEmpty() -> {
                                Text(
                                    text = "= $previewResult",
                                    color = colors.previewText,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScientificPad(
    useDegrees: Boolean,
    onToggleAngle: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onOperator: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcButton(
                    label = if (useDegrees) "DEG" else "RAD",
                    containerColor = colors.utilityKey,
                    contentColor = colors.utilityKeyText,
                    fontSize = 14.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleAngle
                )
                CalcButton(
                    label = "sin",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 16.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onFunction("sin(") }
                )
                CalcButton(
                    label = "cos",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 16.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onFunction("cos(") }
                )
                CalcButton(
                    label = "tan",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 16.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onFunction("tan(") }
                )
                CalcButton(
                    label = "√",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 19.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onFunction("√(") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcButton(
                    label = "xʸ",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 17.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onOperator("^") }
                )
                CalcButton(
                    label = "log",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 16.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onFunction("log(") }
                )
                CalcButton(
                    label = "ln",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 16.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onFunction("ln(") }
                )
                CalcButton(
                    label = "π",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 19.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onConstant("π") }
                )
                CalcButton(
                    label = "e",
                    containerColor = colors.scientificKey,
                    contentColor = colors.scientificKeyText,
                    fontSize = 18.sp,
                    height = 46.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.weight(1f),
                    onClick = { onConstant("e") }
                )
            }
        }
    }
}

@Composable
private fun StandardKeypad(
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onParenthesis: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val spacing = 10.dp

    // Keep calculator keypad layout strictly LTR (7-8-9 on left to right, operators on right)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcButton(
                    label = "C",
                    containerColor = colors.clearKey,
                    contentColor = colors.clearKeyText,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onClear
                )
                CalcButton(
                    label = "( )",
                    containerColor = colors.utilityKey,
                    contentColor = colors.utilityKeyText,
                    fontSize = 23.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onParenthesis
                )
                CalcButton(
                    label = "%",
                    containerColor = colors.utilityKey,
                    contentColor = colors.utilityKeyText,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onPercent
                )
                CalcButton(
                    label = "÷",
                    containerColor = colors.operatorKey,
                    contentColor = colors.operatorKeyText,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onOperator("÷") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                listOf("7", "8", "9").forEach { d ->
                    CalcButton(
                        label = d,
                        containerColor = colors.digitKey,
                        contentColor = colors.digitKeyText,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { onDigit(d) }
                    )
                }
                CalcButton(
                    label = "×",
                    containerColor = colors.operatorKey,
                    contentColor = colors.operatorKeyText,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onOperator("×") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                listOf("4", "5", "6").forEach { d ->
                    CalcButton(
                        label = d,
                        containerColor = colors.digitKey,
                        contentColor = colors.digitKeyText,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { onDigit(d) }
                    )
                }
                CalcButton(
                    label = "−",
                    containerColor = colors.operatorKey,
                    contentColor = colors.operatorKeyText,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onOperator("−") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                listOf("1", "2", "3").forEach { d ->
                    CalcButton(
                        label = d,
                        containerColor = colors.digitKey,
                        contentColor = colors.digitKeyText,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { onDigit(d) }
                    )
                }
                CalcButton(
                    label = "+",
                    containerColor = colors.operatorKey,
                    contentColor = colors.operatorKeyText,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onOperator("+") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcButton(
                    label = "0",
                    containerColor = colors.digitKey,
                    contentColor = colors.digitKeyText,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onDigit("0") }
                )
                CalcButton(
                    label = ".",
                    containerColor = colors.digitKey,
                    contentColor = colors.digitKeyText,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onDecimal
                )
                CalcButton(
                    label = "⌫",
                    containerColor = colors.utilityKey,
                    contentColor = colors.utilityKeyText,
                    fontSize = 23.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onBackspace
                )
                CalcButton(
                    label = "=",
                    containerColor = colors.equalsKey,
                    contentColor = colors.equalsKeyText,
                    fontSize = 32.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onEquals
                )
            }
        }
    }
}

@Composable
private fun CalcButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 26.sp,
    cornerRadius: Dp = 24.dp,
    height: Dp? = null,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        label = "calc_button_scale"
    )

    val sizeModifier = if (height != null) modifier.height(height) else modifier

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(cornerRadius),
        modifier = sizeModifier
            .scale(scale)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = contentColor,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HistorySheetContent(
    history: List<HistoryItem>,
    onSelect: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val colors = LocalCalculatorColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.history_title),
                color = colors.displayText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            if (history.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = null,
                        tint = colors.errorText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = stringResource(R.string.clear_history),
                        color = colors.errorText
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 8.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.history_empty),
                    color = colors.previewText,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Surface(
                        color = colors.displaySurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelect(item.result) }
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = item.expression,
                                    color = colors.previewText,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "= ${item.result}",
                                    color = colors.displayText,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
