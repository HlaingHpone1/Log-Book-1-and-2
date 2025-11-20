package com.example.mylog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylog.ui.theme.MyLogTheme

class CalculatorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyLogTheme {
                CalculatorApp()
            }
        }
    }
}

@Composable
fun CalculatorApp() {
    var displayText by remember { mutableStateOf("0") }
    var expressionText by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Display
            CalculatorDisplay(
                expression = expressionText,
                result = displayText,
                isError = isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            
            // Button Grid
            CalculatorButtons(
                onButtonClick = { button ->
                    when (button) {
                        CalculatorButton.Clear -> {
                            displayText = "0"
                            expressionText = ""
                            isError = false
                        }
                        CalculatorButton.Backspace -> {
                            if (!isError) {
                                displayText = handleBackspace(displayText)
                            }
                        }
                        CalculatorButton.Percentage -> {
                            if (!isError) {
                                try {
                                    val (exprForDisplay, value) = computePercentContext(displayText)
                                    expressionText = exprForDisplay
                                    displayText = formatResult(value)
                                    isError = false
                                } catch (e: ArithmeticException) {
                                    expressionText = displayText
                                    displayText = "Error: Division by zero"
                                    isError = true
                                } catch (e: Exception) {
                                    expressionText = displayText
                                    displayText = "Error: Invalid percentage"
                                    isError = true
                                }
                            }
                        }
                        CalculatorButton.SignToggle -> {
                            if (!isError) {
                                displayText = toggleSign(displayText)
                            }
                        }
                        CalculatorButton.Decimal -> {
                            if (!isError) {
                                displayText = handleDecimalInput(displayText)
                            }
                        }
                        CalculatorButton.Equals -> {
                            try {
                                val result = calculateExpression(displayText)
                                expressionText = displayText
                                displayText = formatResult(result)
                                isError = false
                            } catch (e: Exception) {
                                expressionText = displayText
                                displayText = when (e.message) {
                                    "Division by zero" -> "Error: Division by zero"
                                    else -> "Error: Invalid expression"
                                }
                                isError = true
                            }
                        }
                        else -> {
                            if (isError) {
                                displayText = button.symbol
                                expressionText = ""
                                isError = false
                            } else {
                                if (expressionText.isNotEmpty()) {
                                    expressionText = ""
                                }
                                
                                if (displayText == "0" && button.type == ButtonType.Number) {
                                    displayText = button.symbol
                                } else {
                                    if (button.type == ButtonType.Operator) {
                                        displayText = handleOperatorInput(displayText, button.symbol)
                                    } else {
                                        displayText += button.symbol
                                    }
                                }
                                displayText = formatDisplayText(displayText)
                            }
                        }
                    }
                },
                modifier = Modifier.weight(3f)
            )
        }
    }
}

@Composable
fun CalculatorDisplay(
    expression: String,
    result: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF000000),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Center
    ) {
        if (expression.isNotEmpty()) {
            Text(
                text = expression,
                fontSize = 20.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFF8E8E93),
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        Text(
            text = result,
            fontSize = if (result.length > 12) 32.sp else 48.sp,
            fontWeight = FontWeight.Light,
            color = if (isError) Color(0xFFFF3B30) else Color.White,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun CalculatorButtons(
    onButtonClick: (CalculatorButton) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CalculatorButtonRow(
            buttons = listOf(
                CalculatorButton.Clear,
                CalculatorButton.Backspace,
                CalculatorButton.Percentage,
                CalculatorButton.Divide
            ),
            onButtonClick = onButtonClick
        )
        
        CalculatorButtonRow(
            buttons = listOf(
                CalculatorButton.Number(7),
                CalculatorButton.Number(8),
                CalculatorButton.Number(9),
                CalculatorButton.Multiply
            ),
            onButtonClick = onButtonClick
        )
        
        CalculatorButtonRow(
            buttons = listOf(
                CalculatorButton.Number(4),
                CalculatorButton.Number(5),
                CalculatorButton.Number(6),
                CalculatorButton.Subtract
            ),
            onButtonClick = onButtonClick
        )
        
        CalculatorButtonRow(
            buttons = listOf(
                CalculatorButton.Number(1),
                CalculatorButton.Number(2),
                CalculatorButton.Number(3),
                CalculatorButton.Add
            ),
            onButtonClick = onButtonClick
        )
        
        CalculatorButtonRow(
            buttons = listOf(
                CalculatorButton.Number(0),
                CalculatorButton.Decimal,
                CalculatorButton.SignToggle,
                CalculatorButton.Equals
            ),
            onButtonClick = onButtonClick
        )
    }
}

@Composable
fun CalculatorButtonRow(
    buttons: List<CalculatorButton>,
    onButtonClick: (CalculatorButton) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        buttons.forEach { button ->
            CalculatorButton(
                button = button,
                onClick = { onButtonClick(button) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CalculatorButton(
    button: CalculatorButton,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (button.type) {
        ButtonType.Number -> Color(0xFF333333)
        ButtonType.Operator -> Color(0xFFFF9500)
        ButtonType.Function -> Color(0xFFA6A6A6)
    }
    
    val textColor = when (button.type) {
        ButtonType.Number -> Color.White
        ButtonType.Operator -> Color.White
        ButtonType.Function -> Color.Black
    }
    
    Button(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = textColor
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp
        )
    ) {
        Text(
            text = button.symbol,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

sealed class CalculatorButton {
    abstract val symbol: String
    abstract val type: ButtonType
    
    data class Number(val value: Int) : CalculatorButton() {
        override val symbol = value.toString()
        override val type = ButtonType.Number
    }
    
    object Add : CalculatorButton() {
        override val symbol = "+"
        override val type = ButtonType.Operator
    }
    
    object Subtract : CalculatorButton() {
        override val symbol = "−"
        override val type = ButtonType.Operator
    }
    
    object Multiply : CalculatorButton() {
        override val symbol = "×"
        override val type = ButtonType.Operator
    }
    
    object Divide : CalculatorButton() {
        override val symbol = "÷"
        override val type = ButtonType.Operator
    }
    
    object Equals : CalculatorButton() {
        override val symbol = "="
        override val type = ButtonType.Operator
    }
    
    object Clear : CalculatorButton() {
        override val symbol = "C"
        override val type = ButtonType.Function
    }
    
    object Backspace : CalculatorButton() {
        override val symbol = "⌫"
        override val type = ButtonType.Function
    }
    
    object Decimal : CalculatorButton() {
        override val symbol = "."
        override val type = ButtonType.Number
    }
    
    object Percentage : CalculatorButton() {
        override val symbol = "%"
        override val type = ButtonType.Function
    }
    
    object SignToggle : CalculatorButton() {
        override val symbol = "+/-"
        override val type = ButtonType.Function
    }
}

enum class ButtonType {
    Number, Operator, Function
}

// Calculator Logic Functions
fun handleOperatorInput(currentExpression: String, newOperator: String): String {
    val cleanExpression = currentExpression.replace(",", "")
    val operators = listOf("+", "−", "×", "÷")
    val lastChar = cleanExpression.lastOrNull()
    
    val result = if (lastChar != null && operators.contains(lastChar.toString())) {
        cleanExpression.dropLast(1) + newOperator
    } else {
        cleanExpression + newOperator
    }
    
    return formatDisplayText(result)
}

fun calculateExpression(expression: String): Double {
    val processedExpression = handleTrailingOperators(expression)
    
    val cleanExpression = processedExpression
        .replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace(",", "")
    
    if (cleanExpression.contains("//") || cleanExpression.contains("**") || 
        cleanExpression.contains("++") || cleanExpression.contains("--")) {
        throw IllegalArgumentException("Invalid expression")
    }
    
    if (cleanExpression.contains("/0") && !cleanExpression.contains("/0.")) {
        throw ArithmeticException("Division by zero")
    }
    
    return try {
        evaluateSimpleExpression(cleanExpression)
    } catch (e: Exception) {
        throw IllegalArgumentException("Invalid expression")
    }
}

fun handleTrailingOperators(expression: String): String {
    val cleanExpression = expression.replace(",", "")
    val operators = listOf("+", "−", "×", "÷")
    val lastChar = cleanExpression.lastOrNull()?.toString()
    
    return if (lastChar != null && operators.contains(lastChar)) {
        val numberPart = cleanExpression.dropLast(1)
        val lastNumber = extractLastNumber(numberPart)
        lastNumber
    } else {
        cleanExpression
    }
}

fun extractLastNumber(expression: String): String {
    val operators = listOf("+", "−", "×", "÷")
    var lastNumberStart = 0
    
    for (i in expression.length - 1 downTo 0) {
        if (operators.contains(expression[i].toString())) {
            lastNumberStart = i + 1
            break
        }
    }
    
    return expression.substring(lastNumberStart).takeIf { it.isNotEmpty() } ?: "0"
}

fun evaluateSimpleExpression(expression: String): Double {
    val expr = expression.replace(" ", "").replace(",", "")
    
    val processedExpr = if (expr.startsWith("-")) {
        "0$expr"
    } else {
        expr
    }
    
    return when {
        processedExpr.contains("*") -> {
            val parts = processedExpr.split("*")
            if (parts.size == 2) {
                val left = parts[0].toDoubleOrNull() ?: throw IllegalArgumentException()
                val right = parts[1].toDoubleOrNull() ?: throw IllegalArgumentException()
                left * right
            } else {
                throw IllegalArgumentException()
            }
        }
        processedExpr.contains("/") -> {
            val parts = processedExpr.split("/")
            if (parts.size == 2) {
                val left = parts[0].toDoubleOrNull() ?: throw IllegalArgumentException()
                val right = parts[1].toDoubleOrNull() ?: throw IllegalArgumentException()
                if (right == 0.0) throw ArithmeticException("Division by zero")
                left / right
            } else {
                throw IllegalArgumentException()
            }
        }
        processedExpr.contains("+") -> {
            val parts = processedExpr.split("+")
            if (parts.size == 2) {
                val left = parts[0].toDoubleOrNull() ?: throw IllegalArgumentException()
                val right = parts[1].toDoubleOrNull() ?: throw IllegalArgumentException()
                left + right
            } else {
                throw IllegalArgumentException()
            }
        }
        processedExpr.contains("-") -> {
            val parts = processedExpr.split("-")
            if (parts.size == 2) {
                val left = parts[0].toDoubleOrNull() ?: throw IllegalArgumentException()
                val right = parts[1].toDoubleOrNull() ?: throw IllegalArgumentException()
                left - right
            } else {
                throw IllegalArgumentException()
            }
        }
        else -> {
            processedExpr.toDoubleOrNull() ?: throw IllegalArgumentException()
        }
    }
}

fun formatResult(result: Double): String {
    return if (result == result.toLong().toDouble()) {
        formatNumberWithSeparators(result.toLong().toString())
    } else {
        val decimalResult = String.format("%.8f", result).trimEnd('0').trimEnd('.')
        formatNumberWithSeparators(decimalResult)
    }
}

fun formatNumberWithSeparators(numberString: String): String {
    if (numberString.isEmpty()) {
        return "0"
    }
    
    val cleanNumber = numberString.replace(",", "")
    
    val isNegative = cleanNumber.startsWith("-")
    val absoluteNumber = if (isNegative) cleanNumber.substring(1) else cleanNumber
    
    if (absoluteNumber.isEmpty()) {
        return "0"
    }
    
    val dotIndex = absoluteNumber.indexOf('.')
    val hasDecimalPoint = dotIndex >= 0
    val hasTrailingDot = hasDecimalPoint && dotIndex == absoluteNumber.length - 1
    
    val integerPart = if (hasDecimalPoint) absoluteNumber.substring(0, dotIndex) else absoluteNumber
    val decimalPart = if (hasDecimalPoint && !hasTrailingDot) absoluteNumber.substring(dotIndex + 1) else ""
    
    val formattedInteger = addThousandSeparators(integerPart)
    
    val result = when {
        hasTrailingDot -> "$formattedInteger."
        hasDecimalPoint && decimalPart.isNotEmpty() -> "$formattedInteger.$decimalPart"
        else -> formattedInteger
    }
    
    return if (isNegative) "-$result" else result
}

fun addThousandSeparators(number: String): String {
    val cleanNumber = number.replace(",", "")
    
    if (cleanNumber.length <= 3) return cleanNumber
    
    val reversed = cleanNumber.reversed()
    val chunks = reversed.chunked(3)
    val withCommas = chunks.joinToString(",")
    
    return withCommas.reversed()
}

fun formatDisplayText(text: String): String {
    if (text.contains("Error")) {
        return text
    }
    
    if (text.contains("+") || text.contains("−") || text.contains("×") || 
        text.contains("÷") || text.contains("%")) {
        return formatExpressionWithSeparators(text)
    }
    
    return try {
        formatNumberWithSeparators(text)
    } catch (e: Exception) {
        text
    }
}

fun formatExpressionWithSeparators(expression: String): String {
    if (expression.isEmpty() || expression == "0") {
        return expression
    }
    
    val cleanExpression = expression.replace(",", "")
    
    val operators = listOf("+", "−", "×", "÷", "%")
    
    val parts = mutableListOf<String>()
    var currentPart = ""
    
    for (char in cleanExpression) {
        if (char.toString() in operators) {
            if (currentPart.isNotEmpty()) {
                parts.add(currentPart.trim())
                currentPart = ""
            }
            parts.add(char.toString())
        } else {
            currentPart += char
        }
    }
    
    if (currentPart.isNotEmpty()) {
        parts.add(currentPart.trim())
    }
    
    val formattedParts = parts.map { part ->
        if (part in operators) {
            part
        } else {
            try {
                if (part.isNotEmpty() && isValidNumberForFormatting(part)) {
                    formatNumberWithSeparators(part)
                } else if (part.isNotEmpty()) {
                    formatNumberWithSeparators(part)
                } else {
                    part
                }
            } catch (e: Exception) {
                part
            }
        }
    }
    
    return formattedParts.joinToString("")
}

fun isValidNumberForFormatting(text: String): Boolean {
    if (text.isEmpty()) return false
    
    val cleanText = text.replace("-", "").replace(".", "")
    return cleanText.isNotEmpty() && cleanText.all { it.isDigit() }
}

fun handleBackspace(text: String): String {
    if (text.length <= 1) {
        return "0"
    }
    
    if (!text.contains("+") && !text.contains("−") && !text.contains("×") && 
        !text.contains("÷") && !text.contains("%")) {
        return handleBackspaceOnNumber(text)
    }
    
    val newText = text.dropLast(1)
    return formatDisplayText(newText)
}

fun handleBackspaceOnNumber(text: String): String {
    val cleanText = text.replace(",", "")
    
    if (cleanText.length <= 1) {
        return "0"
    }
    
    val newText = cleanText.dropLast(1)
    
    return formatNumberWithSeparators(newText)
}

fun handleDecimalInput(text: String): String {
    if (!text.contains("+") && !text.contains("−") && !text.contains("×") && 
        !text.contains("÷") && !text.contains("%")) {
        return handleDecimalOnNumber(text)
    }
    
    return handleDecimalInExpression(text)
}

fun handleDecimalOnNumber(text: String): String {
    val cleanText = text.replace(",", "")
    
    if (cleanText.contains(".")) {
        return text
    }
    
    val newText = cleanText + "."
    
    return formatNumberWithSeparators(newText)
}

fun handleDecimalInExpression(text: String): String {
    val cleanText = text.replace(",", "")
    
    val operators = listOf("+", "−", "×", "÷", "%")
    
    val lastOperatorIndex = operators.map { cleanText.lastIndexOf(it) }.maxOrNull() ?: -1
    
    if (lastOperatorIndex == -1) {
        return handleDecimalOnNumber(text)
    }
    
    val lastChar = cleanText.last()
    if (operators.contains(lastChar.toString())) {
        val newText = cleanText + "0."
        return formatDisplayText(newText)
    }
    
    val lastPart = cleanText.substring(lastOperatorIndex + 1)
    
    if (lastPart.contains(".")) {
        return text
    }
    
    val newText = cleanText + "."
    
    return formatDisplayText(newText)
}

fun toggleSign(expression: String): String {
    val cleanExpression = expression.replace(",", "")
    val operators = listOf("+", "−", "×", "÷")
    val lastOperatorIndex = operators.map { cleanExpression.lastIndexOf(it) }.maxOrNull() ?: -1
    
    return if (lastOperatorIndex == -1) {
        val toggled = toggleNumberSign(cleanExpression)
        formatNumberWithSeparators(toggled)
    } else {
        val lastOperator = operators.find { cleanExpression.lastIndexOf(it) == lastOperatorIndex }
        val parts = cleanExpression.split(lastOperator!!)
        if (parts.size >= 2) {
            val leftPart = parts[0]
            val rightPart = parts[1]
            val toggledRightPart = toggleNumberSign(rightPart)
            val result = leftPart + lastOperator + toggledRightPart
            formatDisplayText(result)
        } else {
            val toggled = toggleNumberSign(cleanExpression)
            formatNumberWithSeparators(toggled)
        }
    }
}

fun toggleNumberSign(numberString: String): String {
    val trimmed = numberString.trim()
    
    return when {
        trimmed.isEmpty() || trimmed == "0" -> "0"
        trimmed.startsWith("-") -> trimmed.substring(1)
        trimmed.startsWith("+") -> "-" + trimmed.substring(1)
        else -> "-$trimmed"
    }
}

fun computePercentContext(expression: String): Pair<String, Double> {
    val clean = expression.replace(",", "").trim()
    if (clean.isEmpty()) throw IllegalArgumentException("Empty expression")

    val ops = listOf('+', '−', '×', '÷')

    if (clean.endsWith('%')) throw IllegalArgumentException("Percent already applied")

    var lastOpIndex = -1
    var lastOpChar: Char? = null
    for (i in clean.indices.reversed()) {
        val c = clean[i]
        if (ops.contains(c)) {
            lastOpIndex = i
            lastOpChar = c
            break
        }
    }

    if (lastOpIndex == -1) {
        val n = clean.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number")
        val value = n / 100.0
        val exprForDisplay = formatExpressionWithSeparators("${formatNumberWithSeparators(clean)}%")
        return exprForDisplay to value
    }

    val leftStr = clean.substring(0, lastOpIndex).trim()
    val op = lastOpChar!!
    val rightStr = clean.substring(lastOpIndex + 1).trim()

    if (rightStr.isEmpty()) {
        val exprForDisplay = formatExpressionWithSeparators("${formatNumberWithSeparators(leftStr)}$op 0%")
        return exprForDisplay to (leftStr.toDoubleOrNull() ?: 0.0)
    }

    val left = leftStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid left")
    val right = rightStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid right")

    val percentValue = when (op) {
        '+', '−' -> left * right / 100.0
        '×' -> right / 100.0
        '÷' -> right / 100.0
        else -> throw IllegalArgumentException("Unsupported op")
    }

    val result = when (op) {
        '+' -> left + percentValue
        '−' -> left - percentValue
        '×' -> left * percentValue
        '÷' -> {
            if (percentValue == 0.0) throw ArithmeticException("Division by zero")
            left / percentValue
        }
        else -> throw IllegalArgumentException("Unsupported op")
    }

    val leftDisp = formatNumberWithSeparators(leftStr)
    val rightDisp = formatNumberWithSeparators(rightStr)
    val opStr = op.toString()
    val exprWithPercent = "$leftDisp$opStr$rightDisp%"
    val exprForDisplay = formatExpressionWithSeparators(exprWithPercent)
    return exprForDisplay to result
}

@Preview(showBackground = true)
@Composable
fun CalculatorAppPreview() {
    MyLogTheme {
        CalculatorApp()
    }
}
