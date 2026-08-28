package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(
          containerColor = Color(0xFFF7F2FA),
          modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold")
        ) { innerPadding ->
          CalculatorScreen(
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
  var equation by remember { mutableStateOf("") }
  var result by remember { mutableStateOf("0") }
  var isCalculated by remember { mutableStateOf(false) }
  var isScientific by remember { mutableStateOf(false) }

  // Helper to dynamically calculate preview results
  val dynamicPreview = remember(equation) {
    if (equation.isEmpty()) {
      "0"
    } else {
      evaluateSafe(equation)
    }
  }

  // Handle button clicks
  fun onButtonClick(label: String) {
    when (label) {
      "AC" -> {
        equation = ""
        result = "0"
        isCalculated = false
      }
      "⌫" -> {
        if (isCalculated) {
          equation = ""
          result = "0"
          isCalculated = false
        } else if (equation.isNotEmpty()) {
          // If equation ends with an operator padded with space, remove the whole operator block
          equation = if (equation.endsWith(" ")) {
            equation.dropLast(3)
          } else if (equation.endsWith("sin(") || equation.endsWith("cos(") || equation.endsWith("tan(")) {
            equation.dropLast(4)
          } else {
            equation.dropLast(1)
          }
        }
      }
      "%" -> {
        if (equation.isNotEmpty() && !equation.endsWith(" ")) {
          equation += " ÷ 100"
          isCalculated = false
        }
      }
      "±" -> {
        equation = handleSignToggle(equation)
        isCalculated = false
      }
      "÷", "×", "-", "+" -> {
        if (isCalculated) {
          equation = result
          isCalculated = false
        }
        
        if (equation.isEmpty()) {
          if (label == "-") {
            equation = "-"
          }
        } else {
          if (equation.endsWith(" + ") || equation.endsWith(" - ") || equation.endsWith(" × ") || equation.endsWith(" ÷ ")) {
            equation = equation.substring(0, equation.length - 3) + " $label "
          } else if (equation.endsWith("-")) {
            equation = if (label == "-") equation else ""
          } else {
            equation += " $label "
          }
        }
      }
      "sin", "cos", "tan", "√" -> {
        val mapped = if (label == "√") "√(" else "$label("
        if (isCalculated) {
          equation = mapped
          isCalculated = false
        } else {
          equation += mapped
        }
      }
      "π", "(" -> {
        if (isCalculated) {
          equation = label
          isCalculated = false
        } else {
          equation += label
        }
      }
      "^" -> {
        if (isCalculated) {
          equation = result + " ^ "
          isCalculated = false
        } else {
          equation += " ^ "
        }
      }
      ")" -> {
        if (isCalculated) {
          equation = label
          isCalculated = false
        } else {
          equation += label
        }
      }
      "." -> {
        if (isCalculated) {
          equation = "0."
          isCalculated = false
        } else {
          val parts = equation.trim().split(" ")
          val lastPart = parts.lastOrNull() ?: ""
          if (lastPart.isEmpty() || lastPart.endsWith("+") || lastPart.endsWith("-") || lastPart.endsWith("×") || lastPart.endsWith("÷")) {
            equation += "0."
          } else if (!lastPart.contains(".")) {
            equation += "."
          }
        }
      }
      "=" -> {
        if (equation.isNotEmpty()) {
          val finalResult = evaluateSafe(equation, strict = true)
          if (finalResult.isNotEmpty() && finalResult != "خطأ") {
            result = finalResult
            isCalculated = true
          } else {
            result = "خطأ"
            isCalculated = true
          }
        }
      }
      else -> { // Numbers 0-9
        if (isCalculated) {
          equation = label
          isCalculated = false
        } else {
          equation += label
        }
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFFF7F2FA))
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
    ) {
      // Screen & Display Section
      Column(
        modifier = Modifier
          .weight(1f)
          .statusBarsPadding()
          .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        // App Header Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "حاسبة",
            color = Color(0xFF49454F),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
          )
          // Aesthetic geometric badge / menu indicator
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(Color(0xFFEADDFF).copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF21005D))
            )
          }
        }

        // Active displays
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(bottom = 8.dp),
          verticalArrangement = Arrangement.Bottom,
          horizontalAlignment = Alignment.End
        ) {
          val scrollState = rememberScrollState()
          
          // Formula Expression Row (e.g. 1,540 + 460)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.End
          ) {
            Text(
              text = if (equation.isEmpty()) "0" else equation,
              color = Color(0xFF49454F).copy(alpha = 0.7f),
              fontSize = 26.sp,
              fontWeight = FontWeight.Normal,
              textAlign = TextAlign.Right,
              maxLines = 1,
              modifier = Modifier.testTag("display_equation")
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Big Result Row (e.g. 2,000)
          val displayPreview = if (isCalculated) "" else if (dynamicPreview == "0" && equation.isEmpty()) "" else "= $dynamicPreview"
          AnimatedVisibility(
            visible = displayPreview.isNotEmpty() || isCalculated,
            enter = fadeIn(),
            exit = fadeOut()
          ) {
            Text(
              text = if (isCalculated) result else displayPreview,
              color = if (isCalculated) Color(0xFF1C1B1F) else Color(0xFF49454F).copy(alpha = 0.5f),
              fontSize = if (isCalculated) 64.sp else 32.sp,
              fontWeight = if (isCalculated) FontWeight.Light else FontWeight.Normal,
              textAlign = TextAlign.Right,
              maxLines = 1,
              modifier = Modifier.testTag("display_result")
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Material divider line separating screen from keyboard
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(Color(0xFFCAC4D0).copy(alpha = 0.3f))
          )
        }
      }

      // Elegant Scientific Function Toggle Bar (Geometric Balanced Switch)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "الوظائف العلمية",
          color = Color(0xFF49454F),
          fontSize = 15.sp,
          fontWeight = FontWeight.Medium
        )
        
        Box(
          modifier = Modifier
            .width(56.dp)
            .height(32.dp)
            .clip(CircleShape)
            .background(if (isScientific) Color(0xFF6750A4) else Color(0xFFEADDFF))
            .clickable { isScientific = !isScientific }
            .padding(4.dp),
          contentAlignment = if (isScientific) Alignment.CenterEnd else Alignment.CenterStart
        ) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape)
              .background(if (isScientific) Color.White else Color(0xFF21005D))
          )
        }
      }

      // Bottom Keypad Container (Material Design 3 Surface in Geometric Balance)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
          .background(Color(0xFFF3EDF7))
          .padding(horizontal = 24.dp)
          .padding(top = 24.dp, bottom = 20.dp)
          .navigationBarsPadding()
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          // Scientific Buttons Row revealed dynamically
          AnimatedVisibility(
            visible = isScientific,
            enter = fadeIn(),
            exit = fadeOut()
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              val sciRow1 = listOf("sin", "cos", "tan", "^")
              val sciRow2 = listOf("√", "π", "(", ")")
              
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(58.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                sciRow1.forEach { label ->
                  CalculatorButton(
                    label = label,
                    modifier = Modifier.weight(1f),
                    onClick = { onButtonClick(label) }
                  )
                }
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(58.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                sciRow2.forEach { label ->
                  CalculatorButton(
                    label = label,
                    modifier = Modifier.weight(1f),
                    onClick = { onButtonClick(label) }
                  )
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
            }
          }

          val buttons = listOf(
            listOf("AC", "⌫", "±", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("%", "0", ".", "=")
          )

          buttons.forEach { row ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              row.forEach { label ->
                CalculatorButton(
                  label = label,
                  modifier = Modifier.weight(1f),
                  onClick = { onButtonClick(label) }
                )
              }
            }
          }

          // Bottom Home Indicator simulation representation
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier = Modifier
              .size(width = 120.dp, height = 4.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(Color(0xFF1C1B1F).copy(alpha = 0.15f))
              .align(Alignment.CenterHorizontally)
          )
        }
      }
    }
  }
}

@Composable
fun CalculatorButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  // Determine Button Styling based on Geometric Balance specs
  val isOperator = label in listOf("÷", "×", "-", "+")
  val isEqual = label == "="
  val isAC = label == "AC"
  val isControl = label in listOf("⌫", "±", "%")
  val isScientificKey = label in listOf("sin", "cos", "tan", "√", "^", "π", "(", ")")

  val backgroundColor = when {
    isAC -> Color(0xFFF9DEDC) // Soft Red / Coral Accent
    isEqual -> Color(0xFF6750A4) // Rich Deep Purple
    isOperator || isControl -> Color(0xFFEADDFF) // Beautiful soft lilac
    isScientificKey -> Color(0xFFE8DEF8) // Distinct Light Lilac
    else -> Color(0xFFFFFBFF) // Clean pure white keys
  }

  val contentColor = when {
    isAC -> Color(0xFF410002) // Dark blood red
    isEqual -> Color.White
    isOperator || isControl -> Color(0xFF21005D) // Intense dark violet
    isScientificKey -> Color(0xFF1D1B20) // Very dark neutral for science
    else -> Color(0xFF1C1B1F) // Material dark neutral
  }

  val testTagStr = when (label) {
    "AC" -> "btn_ac"
    "⌫" -> "btn_backspace"
    "±" -> "btn_sign"
    "%" -> "btn_percent"
    "÷" -> "btn_op_divide"
    "×" -> "btn_op_multiply"
    "-" -> "btn_op_subtract"
    "+" -> "btn_op_add"
    "=" -> "btn_op_equals"
    "." -> "btn_decimal"
    else -> "btn_num_$label"
  }

  Box(
    modifier = modifier
      .fillMaxHeight()
      .clip(CircleShape)
      .background(backgroundColor)
      .clickable(onClick = onClick)
      .testTag(testTagStr)
      .padding(4.dp),
    contentAlignment = Alignment.Center
  ) {
    if (label == "⌫") {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.Backspace,
        contentDescription = "Backspace",
        tint = contentColor,
        modifier = Modifier.size(24.dp)
      )
    } else {
      Text(
        text = label,
        color = contentColor,
        fontSize = if (label.length > 2) 18.sp else 23.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center
      )
    }
  }
}

// --- Arithmetic & String Parsing Logic ---

private fun autoCloseParentheses(expr: String): String {
  var cleanExpr = expr.trim()
  
  // If ends with an operator or space, clean it
  while (cleanExpr.endsWith("+") || cleanExpr.endsWith("-") || cleanExpr.endsWith("×") || cleanExpr.endsWith("÷") || cleanExpr.endsWith("^") || cleanExpr.endsWith(" ")) {
    if (cleanExpr.endsWith(" ")) {
      cleanExpr = cleanExpr.dropLast(1)
    } else {
      cleanExpr = cleanExpr.substring(0, cleanExpr.length - 1).trim()
    }
  }
  
  // If ends with a function opening, e.g., "sin(" or "cos(" or "tan(" or "sqrt(" or "("
  val endings = listOf("sin(", "cos(", "tan(", "√(", "(")
  for (ending in endings) {
    if (cleanExpr.endsWith(ending)) {
      cleanExpr += "0"
      break
    }
  }

  var openCount = 0
  var closeCount = 0
  for (ch in cleanExpr) {
    if (ch == '(') openCount++
    else if (ch == ')') closeCount++
  }
  
  if (openCount > closeCount) {
    cleanExpr += ")".repeat(openCount - closeCount)
  }
  return cleanExpr
}

private fun getCleanEquationForEvaluation(eq: String): String {
  return autoCloseParentheses(eq)
}

private fun handleSignToggle(eq: String): String {
  if (eq.isEmpty()) return "-"
  if (eq == "-") return ""

  val parts = eq.trim().split(" ")
  if (parts.isEmpty()) return eq

  val lastPart = parts.last()
  val isNumber = lastPart.toDoubleOrNull() != null || lastPart.replace("-", "").toDoubleOrNull() != null
  if (isNumber) {
    val toggled = if (lastPart.startsWith("-")) {
      lastPart.substring(1)
    } else {
      "-$lastPart"
    }
    val prefix = eq.substring(0, eq.length - lastPart.length)
    return prefix + toggled
  }
  return eq
}

private fun evaluateSafe(expression: String, strict: Boolean = false): String {
  try {
    val clean = getCleanEquationForEvaluation(expression)
    if (clean.isEmpty()) return ""
    val resultValue = evaluateExpression(clean)
    return formatResult(resultValue)
  } catch (e: Exception) {
    return if (strict) "خطأ" else ""
  }
}

private fun formatResult(value: Double): String {
  if (value.isInfinite() || value.isNaN()) return "خطأ"
  val formatted = if (value % 1 == 0.0) {
    if (value >= Long.MAX_VALUE.toDouble() || value <= Long.MIN_VALUE.toDouble()) {
      value.toString()
    } else {
      value.toLong().toString()
    }
  } else {
    String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
  }
  
  if (formatted.length > 15) {
    return String.format(Locale.US, "%.6e", value)
  }
  return formatted
}

private class ExpressionEvaluator(val expr: String) {
  var pos = -1
  var ch = 0

  fun nextChar() {
    ch = if (++pos < expr.length) expr[pos].code else -1
  }

  fun eat(charToEat: Int): Boolean {
    while (ch == ' '.code) nextChar()
    if (ch == charToEat) {
      nextChar()
      return true
    }
    return false
  }

  fun parseFactor(): Double {
    if (eat('+'.code)) return parseFactor()
    if (eat('-'.code)) return -parseFactor()

    var x: Double
    val startPos = pos
    if (eat('('.code)) {
      x = parseExpression()
      eat(')'.code)
    } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
      while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
      val sub = expr.substring(startPos, pos)
      x = sub.toDouble()
    } else if (ch >= 'a'.code && ch <= 'z'.code) {
      while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
      val func = expr.substring(startPos, pos)
      x = parseFactor()
      x = when (func) {
        "sin" -> Math.sin(Math.toRadians(x))
        "cos" -> Math.cos(Math.toRadians(x))
        "tan" -> Math.tan(Math.toRadians(x))
        "sqrt" -> {
          if (x < 0.0) throw ArithmeticException("Negative square root")
          Math.sqrt(x)
        }
        else -> throw RuntimeException("Unknown function: $func")
      }
    } else {
      throw RuntimeException("Unexpected: " + ch.toChar())
    }

    return x
  }

  fun parsePower(): Double {
    var x = parseFactor()
    while (true) {
      if (eat('^'.code)) {
        x = Math.pow(x, parseFactor())
      } else return x
    }
  }

  fun parseTerm(): Double {
    var x = parsePower()
    while (true) {
      if (eat('*'.code)) x *= parsePower()
      else if (eat('/'.code)) {
        val next = parsePower()
        if (next == 0.0) throw ArithmeticException("Division by zero")
        x /= next
      } else return x
    }
  }

  fun parseExpression(): Double {
    var x = parseTerm()
    while (true) {
      if (eat('+'.code)) x += parseTerm()
      else if (eat('-'.code)) x -= parseTerm()
      else return x
    }
  }

  fun evaluate(): Double {
    if (expr.trim().isEmpty()) return 0.0
    nextChar()
    val result = parseExpression()
    if (pos < expr.length) throw RuntimeException("Unexpected: " + ch.toChar())
    return result
  }
}

private fun evaluateExpression(expression: String): Double {
  val expr = expression
    .replace("×", "*")
    .replace("÷", "/")
    .replace("π", "3.141592653589793")
    .replace("√", "sqrt")
  return ExpressionEvaluator(expr).evaluate()
}
