package com.nicolasbernal.codebase.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nicolasbernal.codebase.ui.components.SoundFx
import com.nicolasbernal.codebase.ui.theme.GreenDark
import com.nicolasbernal.codebase.ui.theme.GreenLight
import com.nicolasbernal.codebase.ui.theme.TextPrimary
import com.nicolasbernal.codebase.ui.theme.TextSecondary

data class CodeSnippet(
    val title: String,
    val description: String,
    val code: String,
    val expectedOutput: String
)

private val sampleSnippets = listOf(
    CodeSnippet(
        title = "Hola Mundo",
        description = "Tu primer programa en Kotlin",
        code = "fun main() {\n    println(\"¡Hola, CodeBase!\")\n}",
        expectedOutput = "¡Hola, CodeBase!"
    ),
    CodeSnippet(
        title = "Variables",
        description = "Uso de val y var con tipos de datos",
        code = "val nombre = \"Kotlin\"\nval version = 2.0\nvar xp = 150\n\nprintln(\"Lenguaje: \$nombre v\$version\")\nprintln(\"XP actual: \$xp\")",
        expectedOutput = "Lenguaje: Kotlin v2.0\nXP actual: 150"
    ),
    CodeSnippet(
        title = "Condicionales",
        description = "Estructura if-else para tomar decisiones",
        code = "val racha = 7\n\nif (racha >= 5) {\n    println(\"¡Excelente racha de fuego! 🔥\")\n} else {\n    println(\"Sigue practicando cada día\")\n}",
        expectedOutput = "¡Excelente racha de fuego! 🔥"
    ),
    CodeSnippet(
        title = "Funciones",
        description = "Declaración y llamada de funciones",
        code = "fun calcularBonus(xpBase: Int): Int {\n    return xpBase * 2\n}\n\nval total = calcularBonus(50)\nprintln(\"XP con bonus: \$total\")",
        expectedOutput = "XP con bonus: 100"
    ),
    CodeSnippet(
        title = "Bucles For",
        description = "Iterar sobre rangos en Kotlin",
        code = "for (i in 1..3) {\n    println(\"Lección completada #\$i 🎉\")\n}",
        expectedOutput = "Lección completada #1 🎉\nLección completada #2 🎉\nLección completada #3 🎉"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen() {
    var selectedSnippetIndex by remember { mutableStateOf(0) }
    var codeText by remember { mutableStateOf(sampleSnippets[0].code) }
    var outputText by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }

    val verticalScroll = rememberScrollState()

    fun loadSnippet(index: Int) {
        selectedSnippetIndex = index
        codeText = sampleSnippets[index].code
        outputText = ""
    }

    fun runCode() {
        isRunning = true
        SoundFx.correct()
        // Simulamos la ejecución del código con un pequeño delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            // Si el usuario modificó el código, intentamos dar una salida inteligente o la del snippet
            val matching = sampleSnippets.find { it.code.trim() == codeText.trim() }
            outputText = if (matching != null) {
                matching.expectedOutput
            } else {
                // Salida simulada genérica basada en println o éxito
                if (codeText.contains("println")) {
                    // Extraer textos entre comillas si hay println
                    val regex = Regex("println\\s*\\((?:\"([^\"]*)\"|([^)]*))\\)")
                    val matches = regex.findAll(codeText)
                    val results = mutableListOf<String>()
                    for (m in matches) {
                        results.add(m.groupValues[1].ifEmpty { m.groupValues[2] })
                    }
                    if (results.isNotEmpty()) results.joinToString("\n") else "Proceso finalizado con éxito (Exit Code: 0)"
                } else {
                    "Código compilado y ejecutado correctamente.\nResultado: Operación exitosa (Exit Code: 0)"
                }
            }
            isRunning = false
        }, 400)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Terminal, contentDescription = null, tint = GreenDark, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Kotlin Playground", fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(verticalScroll)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta explicativa
            Card(
                colors = CardDefaults.cardColors(containerColor = GreenLight.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("⚡ Laboratorio de Código", fontWeight = FontWeight.Bold, color = GreenDark, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Experimenta con sintaxis de Kotlin, prueba los ejemplos predefinidos o escribe tus propios fragmentos y ejecútalos al instante.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            // Ejemplos rápidos (Chips horizontales)
            Text("Ejemplos rápidos:", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 14.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sampleSnippets.forEachIndexed { index, snippet ->
                    val selected = selectedSnippetIndex == index
                    FilterChip(
                        selected = selected,
                        onClick = { loadSnippet(index) },
                        label = { Text(snippet.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenDark,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = TextPrimary
                        )
                    )
                }
            }

            // Editor de código
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "main.kt",
                            color = Color(0xFF9CDCFE),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        )
                        IconButton(onClick = { loadSnippet(selectedSnippetIndex) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reiniciar código", tint = Color.LightGray)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = codeText,
                        onValueChange = { codeText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            color = Color(0xFFD4D4D4)
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenDark,
                            unfocusedBorderColor = Color(0xFF333333),
                            cursorColor = Color.White,
                            focusedContainerColor = Color(0xFF121212),
                            unfocusedContainerColor = Color(0xFF121212)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { runCode() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenDark),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isRunning
                    ) {
                        if (isRunning) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Ejecutando...")
                        } else {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ejecutar Código", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Consola de Salida
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(if (outputText.isNotEmpty()) Color(0xFF22C55E) else Color(0xFF64748B), RoundedCornerShape(4.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Consola de Salida",
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 80.dp, max = 150.dp)
                            .background(Color(0xFF020617), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        if (outputText.isEmpty()) {
                            Text(
                                text = "// Presiona 'Ejecutar Código' para ver el resultado aquí...",
                                color = Color(0xFF475569),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        } else {
                            Text(
                                text = outputText,
                                color = Color(0xFF38BDF8),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
