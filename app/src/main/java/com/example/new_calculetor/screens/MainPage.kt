package com.example.new_calculetor.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.new_calculetor.calculator.CalculatorViewModel
import com.example.new_calculetor.ui.theme.NewCalculetorTheme

@Composable
fun Buttons(
    text: String,
    onClick: () -> Unit,
    widthFactor: Float = 1f,
    borderColor: Color,
    subBorderColor: Color
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    var buttonWidth = ((screenWidth / 4) - ( 2.dp * 5)) * widthFactor
    val buttonHeight = ((screenHeight / 2)/5) - ( 2.dp * 4)

    if ( widthFactor != 1f ){
        buttonWidth += (2.dp * 4)
    }

    OutlinedButton(
        onClick = { onClick() },
        border = BorderStroke(
            width = 4.dp,
            color = borderColor
        ),
        shape = RoundedCornerShape(30),
        modifier = Modifier
            .height(buttonHeight)
            .width(buttonWidth)
            .drawBehind {
                drawLine(
                    color = subBorderColor,
                    start = Offset(20f, size.height - 20),
                    end = Offset(size.width - 20, size.height - 20),
                    strokeWidth = 10f
                )
            }

    ) {
        Text(
            text = text,
            fontSize = MaterialTheme.typography.titleLarge.fontSize
        )
    }
}

@Composable
fun Keyboard(viewModel: CalculatorViewModel) {
    val buttonMatrix = listOf(
        listOf("√", "^", "sin", "cos", "tan", "π", "e"),
        listOf("AC", "ans", "C", "÷"),
        listOf("1", "2", "3", "×"),
        listOf("4", "5", "6", "-"),
        listOf("7", "8", "9", "+"),
        listOf(".", "0", "( )", "=")
    )

    Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Bottom
    ) {
        buttonMatrix.forEach { row ->
            LazyRow(
                Modifier.fillMaxWidth()
            ) {
                items(row.size) { index ->
                    val item = row[index]
                    Spacer(Modifier.width(8.dp))

                    Buttons(
                        text = item,
                        onClick = {
                            when (item) {
                                "AC" -> viewModel.deleteAll()
                                "C" -> viewModel.deleteLast()
                                "( )" -> {
                                    val openCount = viewModel.expressionForUI.count { it == '(' }
                                    val closeCount = viewModel.expressionForUI.count { it == ')' }
                                    if (openCount > closeCount) {
                                        viewModel.appendToExpression(")")
                                        viewModel.appendToExpressionCalculate(")")
                                    } else {
                                        viewModel.appendToExpression("(")
                                        viewModel.appendToExpressionCalculate("(")
                                    }
                                }
                                "=" -> viewModel.calculate()
                                else -> {
                                    viewModel.appendToExpression(item)
                                    viewModel.appendToExpressionCalculate(item)
                                }
                            }
                        },
                        borderColor = (
                            if (buttonMatrix[0].contains(item)) {
                                Color.Transparent
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        ),
                        subBorderColor = (
                             if (!buttonMatrix[0].contains(item)) {
                                Color.Transparent
                             } else {
                                 MaterialTheme.colorScheme.tertiary
                             }
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun Screen(viewModel: CalculatorViewModel) {
    val isInt = viewModel.result % 1 == 0.0f && viewModel.result < Int.MAX_VALUE
    val isMayorOfIntMax = viewModel.result.toString().contains('E')

    val result = when {
        isInt -> viewModel.result.toInt()
        isMayorOfIntMax -> viewModel.result.toString().replace("E", "x10^")
        else -> viewModel.result
    }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(
                vertical = 30.dp,
                horizontal = 10.dp
            ),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = viewModel.expressionForUI,
            fontSize = 35.sp,
            color = (
                if (viewModel.expressionForUI.contains("Error")) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ),
            style = TextStyle(lineHeight = 45.sp),
            overflow = TextOverflow.Clip
        )

        Text(
            text = "= $result",
            color = (
                if (viewModel.expressionForUI.contains("Error")) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ),
            fontSize = 35.sp
        )
    }
}

@Composable
fun MainPage() {
    val viewModel = remember { CalculatorViewModel() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        content = {
            Column(
                Modifier.padding(it)
            ) {
                Screen(viewModel)
                Keyboard(viewModel)
            }
        }
    )
}

@Preview(name = "a")
@Composable
private fun A() {
    NewCalculetorTheme {
        MainPage()
    }
}

@Preview(name = "b")
@Composable
private fun B() {
    NewCalculetorTheme (darkTheme = true) {
        MainPage()
    }
}