package com.loshiperrayos.hrai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("hr_ai", MODE_PRIVATE)
        setContent { HrAiApp(
            initialKey = prefs.getString("api_key", "") ?: "",
            saveKey = { prefs.edit().putString("api_key", it).apply() }
        ) }
    }
}

private data class ChatMessage(val text: String, val fromUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HrAiApp(initialKey: String, saveKey: (String) -> Unit) {
    val navy = Color(0xFF071426)
    val blue = Color(0xFF168BFF)
    var apiKey by remember { mutableStateOf(initialKey) }
    var showSettings by remember { mutableStateOf(initialKey.isBlank()) }
    var draftKey by remember { mutableStateOf(apiKey) }
    var prompt by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        primary = blue, background = navy, surface = Color(0xFF10243D),
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = navy, topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("HR AI", fontWeight = FontWeight.Black, fontSize = 23.sp, color = Color.White)
                        Text("LOS HIPER RAYOS • GEMINI", fontSize = 10.sp, color = Color(0xFF8CBCEB), letterSpacing = 1.5.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { draftKey = apiKey; showSettings = true }) {
                        Icon(Icons.Default.Settings, "Configuración", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = navy)
            )
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(
                Brush.verticalGradient(listOf(navy, Color(0xFF0B1E35), navy))
            ).padding(16.dp)) {
                if (messages.isEmpty()) {
                    Spacer(Modifier.height(36.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(88.dp).background(
                                Brush.linearGradient(listOf(Color(0xFF27B4FF), Color(0xFF164DAD))),
                                RoundedCornerShape(28.dp)
                            ), contentAlignment = Alignment.Center) {
                                Text("HR", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Color.White)
                            }
                            Spacer(Modifier.height(20.dp))
                            Text("¿En qué te puedo ayudar?", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            Text("Tu inteligencia artificial de Los Hiper Rayos.", color = Color(0xFF9CB4D0))
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(messages) { msg ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start) {
                            Surface(
                                color = if (msg.fromUser) Color(0xFF126CC4) else Color(0xFF142C48),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.widthIn(max = 320.dp)
                            ) { Text(msg.text, Modifier.padding(14.dp), color = Color.White) }
                        }
                    }
                    if (loading) item { Text("HR AI está pensando…", color = Color(0xFF8CBCEB)) }
                }
                if (error.isNotBlank()) Text(error, color = Color(0xFFFF8A8A), fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prompt, onValueChange = { prompt = it },
                        modifier = Modifier.weight(1f), placeholder = { Text("Escribe tu mensaje…") },
                        shape = RoundedCornerShape(20.dp), maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = blue, unfocusedBorderColor = Color(0xFF294563),
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )
                    FilledIconButton(
                        onClick = {
                            val question = prompt.trim()
                            if (question.isNotEmpty() && !loading) {
                                if (apiKey.isBlank()) { draftKey = ""; showSettings = true }
                                else {
                                    prompt = ""; messages.add(ChatMessage(question, true)); loading = true; error = ""
                                    scope.launch {
                                        try {
                                            val answer = askGemini(apiKey, question)
                                            messages.add(ChatMessage(answer, false))
                                        } catch (e: Exception) {
                                            error = e.message ?: "No se pudo conectar con Gemini."
                                        } finally { loading = false }
                                    }
                                }
                            }
                        },
                        enabled = !loading && prompt.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = blue)
                    ) { Icon(Icons.Default.Send, "Enviar", tint = Color.White) }
                }
                Text("HR AI puede cometer errores. Verifica la información importante.", Modifier.padding(top = 8.dp), color = Color(0xFF6F8BA8), fontSize = 10.sp)
            }
        }
        if (showSettings) {
            AlertDialog(
                onDismissRequest = { if (apiKey.isNotBlank()) showSettings = false },
                title = { Text("Configurar Gemini") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Introduce tu nueva clave API de Google AI Studio. No está incluida en el APK.")
                        OutlinedTextField(
                            value = draftKey, onValueChange = { draftKey = it },
                            label = { Text("API key de Gemini") }, singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Text("La clave se guarda localmente en este dispositivo. Para una app pública, lo ideal es usar un servidor seguro.", fontSize = 11.sp, color = Color.Gray)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        apiKey = draftKey.trim(); saveKey(apiKey); showSettings = false
                    }) { Text("Guardar") }
                },
                dismissButton = { if (apiKey.isNotBlank()) TextButton(onClick = { showSettings = false }) { Text("Cancelar") } }
            )
        }
    }
}

private suspend fun askGemini(apiKey: String, prompt: String): String = withContext(Dispatchers.IO) {
    val client = OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build()
    val body = JSONObject().put("contents", JSONArray().put(
        JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
    )).toString().toRequestBody("application/json; charset=utf-8".toMediaType())
    val request = Request.Builder()
        .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
        .post(body).build()
    client.newCall(request).execute().use { response ->
        val raw = response.body?.string().orEmpty()
        if (!response.isSuccessful) throw Exception("Gemini respondió ${response.code}: revisa tu clave o conexión.")
        val json = JSONObject(raw)
        json.optJSONArray("candidates")?.optJSONObject(0)
            ?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)
            ?.optString("text")?.takeIf { it.isNotBlank() }
            ?: throw Exception("Gemini no devolvió una respuesta.")
    }
}
