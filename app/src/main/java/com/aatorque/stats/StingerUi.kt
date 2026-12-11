package com.aatorque.stats

import android.os.Bundle
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private val baseBg = Color(0xFF050706)
private val panelBg = Color(0xFF101411)
private val softText = Color(0xFFAFB8B0)
private val themeColors = linkedMapOf(
    "VERDE FOSFORITO" to Color(0xFFB7FF00),
    "VERDE NEÓN" to Color(0xFF39FF14),
    "ROJO NEÓN" to Color(0xFFFF303B),
    "AZUL ELÉCTRICO" to Color(0xFF00AFFF),
    "MORADO NEÓN" to Color(0xFFB833FF),
    "ROSA NEÓN" to Color(0xFFFF2EA6),
    "NARANJA" to Color(0xFFFF8A00),
    "BLANCO" to Color(0xFFEAF2EA),
    "PERSONALIZADO" to Color(0xFF39FF14)
)

object StingerPrefs {
    private const val FILE = "stinger_gt_preferences"
    private const val THEME = "theme"
    private const val GLOW = "glow"
    private const val BRIGHTNESS = "brightness"
    private const val CAR_BG = "car_background"
    private const val HIDE_AFTER = "hide_after_seconds"
    private const val CLOCK_IDS = "clock_ids"
    private const val CLOCK_STYLE = "clock_style"
    private const val CLOCK_SIZE = "clock_size"
    private const val CUSTOM_COLOR = "custom_color"

    fun store(context: android.content.Context) = context.getSharedPreferences(FILE, 0)
    fun theme(context: android.content.Context) = store(context).getString(THEME, "VERDE FOSFORITO") ?: "VERDE FOSFORITO"
    fun setTheme(context: android.content.Context, value: String) = store(context).edit().putString(THEME, value).apply()
    fun glow(context: android.content.Context) = store(context).getFloat(GLOW, .72f)
    fun setGlow(context: android.content.Context, value: Float) = store(context).edit().putFloat(GLOW, value).apply()
    fun brightness(context: android.content.Context) = store(context).getFloat(BRIGHTNESS, .82f)
    fun setBrightness(context: android.content.Context, value: Float) = store(context).edit().putFloat(BRIGHTNESS, value).apply()
    fun carBackground(context: android.content.Context) = store(context).getBoolean(CAR_BG, true)
    fun setCarBackground(context: android.content.Context, value: Boolean) = store(context).edit().putBoolean(CAR_BG, value).apply()
    fun hideAfter(context: android.content.Context) = store(context).getInt(HIDE_AFTER, 5)
    fun setHideAfter(context: android.content.Context, value: Int) = store(context).edit().putInt(HIDE_AFTER, value).apply()
    fun clockIds(context: android.content.Context) = store(context).getString(CLOCK_IDS, "boost,rpm,speed,oil")!!.split(",").filter { id -> gaugeSpecs.any { it.id == id } }
    fun setClockIds(context: android.content.Context, value: List<String>) = store(context).edit().putString(CLOCK_IDS, value.distinct().joinToString(",")).apply()
    fun clockStyle(context: android.content.Context) = store(context).getString(CLOCK_STYLE, "Circular") ?: "Circular"
    fun setClockStyle(context: android.content.Context, value: String) = store(context).edit().putString(CLOCK_STYLE, value).apply()
    fun clockSize(context: android.content.Context) = store(context).getFloat(CLOCK_SIZE, .72f)
    fun setClockSize(context: android.content.Context, value: Float) = store(context).edit().putFloat(CLOCK_SIZE, value).apply()
    fun customColor(context: android.content.Context) = Color(store(context).getInt(CUSTOM_COLOR, 0xFF39FF14.toInt()))
    fun setCustomColor(context: android.content.Context, value: Color) = store(context).edit().putInt(CUSTOM_COLOR, android.graphics.Color.rgb((value.red * 255).toInt(), (value.green * 255).toInt(), (value.blue * 255).toInt())).apply()
    fun resetLayout(context: android.content.Context) {
        store(context).edit().remove(CLOCK_IDS).remove(CLOCK_STYLE).remove(CLOCK_SIZE).apply()
    }
}

private data class GaugeSpec(val id: String, val label: String, val unit: String, val metric: String)
private val gaugeSpecs = listOf(
    GaugeSpec("boost", "TURBO", "bar", "boost"),
    GaugeSpec("rpm", "RPM", "rpm", "rpm"),
    GaugeSpec("speed", "VELOCIDAD", "km/h", "speed"),
    GaugeSpec("oil", "TEMP. ACEITE", "°C", "oil"),
    GaugeSpec("coolant", "REFRIGERANTE", "°C", "coolant"),
    GaugeSpec("intake", "TEMP. ADMISIÓN", "°C", "intake"),
    GaugeSpec("throttle", "ACELERADOR", "%", "throttle"),
    GaugeSpec("load", "CARGA MOTOR", "%", "load"),
    GaugeSpec("voltage", "BATERÍA", "V", "voltage"),
    GaugeSpec("fuel", "COMBUSTIBLE", "%", "fuel")
)

private fun selectedThemeColor(context: android.content.Context, name: String): Color =
    if (name == "PERSONALIZADO") StingerPrefs.customColor(context) else themeColors[name] ?: themeColors["VERDE FOSFORITO"]!!

@Composable
fun StingerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(primary = themeColors["VERDE FOSFORITO"]!!, background = baseBg, surface = panelBg), content = content)
}

@Composable
fun PhoneHome(context: android.content.Context, onConnect: () -> Unit) {
    var page by remember { mutableStateOf("Inicio") }
    var theme by remember { mutableStateOf(StingerPrefs.theme(context)) }
    var glow by remember { mutableStateOf(StingerPrefs.glow(context)) }
    var brightness by remember { mutableStateOf(StingerPrefs.brightness(context)) }
    var carBg by remember { mutableStateOf(StingerPrefs.carBackground(context)) }
    val liveMetrics = observeMetrics(context)
    val accent = selectedThemeColor(context, theme)

    Column(Modifier.fillMaxSize().background(baseBg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("STINGER GT", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                Text("PERFORMANCE", color = accent, letterSpacing = 3.sp, fontSize = 11.sp)
            }
            Text(if (liveMetrics["connected"] == "true") "OBD2 · CONECTADO" else "OBD2 · SIN CONEXIÓN", color = if (liveMetrics["connected"] == "true") accent else softText, fontSize = 11.sp)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Inicio", "Relojes", "Temas", "Ajustes").forEach { item ->
                val selected = page == item
                Text(item, color = if (selected) accent else softText, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).border(1.dp, if (selected) accent else Color(0xFF252B26), RoundedCornerShape(12.dp))
                        .clickable { page = item }.padding(vertical = 11.dp), textAlign = TextAlign.Center)
            }
        }
        Box(Modifier.weight(1f)) {
            when (page) {
                "Temas", "Ajustes" -> SettingsPage(context, accent, theme, { theme = it; StingerPrefs.setTheme(context, it) }, glow, { glow = it; StingerPrefs.setGlow(context, it) }, brightness, { brightness = it; StingerPrefs.setBrightness(context, it) }, carBg, { carBg = it; StingerPrefs.setCarBackground(context, it) })
                "Relojes" -> ClockSettings(context, accent)
                else -> HomePage(accent, onConnect)
            }
        }
    }
}

@Composable
private fun HomePage(accent: Color, onConnect: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val metrics = observeMetrics(context)
    val connected = metrics["connected"] == "true"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text("Panel del vehículo", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Lecturas en tiempo real aparecerán al conectar un adaptador OBD2.", color = softText, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GaugeTile("TURBO", metrics["boost"] ?: "—", "BAR", accent, Modifier.weight(1f))
            GaugeTile("RPM", metrics["rpm"] ?: "—", "rpm", accent, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GaugeTile("VELOCIDAD", metrics["speed"] ?: "—", "km/h", accent, Modifier.weight(1f))
            GaugeTile("TEMP. ACEITE", metrics["oil"] ?: "—", "°C", accent, Modifier.weight(1f))
        }
        Card(colors = CardDefaults.cardColors(containerColor = panelBg), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(if (connected) "ELM327 conectado" else "Conexión OBD2", color = Color.White, fontWeight = FontWeight.Bold)
                Text(if (connected) "Datos estándar SAE disponibles desde la ECU." else "Conecta un ELM327 Bluetooth emparejado.", color = softText, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                Button(onClick = onConnect, colors = ButtonDefaults.buttonColors(containerColor = accent), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Text(if (connected) "Conectar de nuevo" else "Conectar ELM327", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(if (connected) "Lecturas SAE genéricas · comprueba la disponibilidad en tu ECU" else "Datos sin conexión no disponibles", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingsPage(context: android.content.Context, accent: Color, theme: String, onTheme: (String) -> Unit, glow: Float, onGlow: (Float) -> Unit, brightness: Float, onBrightness: (Float) -> Unit, carBg: Boolean, onCarBg: (Boolean) -> Unit) {
    var custom by remember { mutableStateOf(StingerPrefs.customColor(context)) }
    val displayAccent = if (theme == "PERSONALIZADO") custom else accent
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Personalizar panel", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("TURBO", "RPM", "VELOCIDAD", "REFRIGERANTE").forEach { GaugeTile(it, "—", "", displayAccent, Modifier.weight(1f).height(112.dp), compact = true) }
        }
        Text("Tema de color", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        val colors = themeColors.entries.toList()
        colors.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (name, color) ->
                    Column(Modifier.weight(1f).border(if (name == theme) 2.dp else 1.dp, if (name == theme) displayAccent else Color(0xFF343A35), RoundedCornerShape(12.dp)).clickable { onTheme(name) }.padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(18.dp).background(color, CircleShape))
                        Text(name.replace(" ", "\n"), color = if (name == theme) displayAccent else softText, fontSize = 9.sp, textAlign = TextAlign.Center, lineHeight = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        SliderRow("Intensidad del neón", glow, onGlow, displayAccent)
        SliderRow("Brillo", brightness, onBrightness, displayAccent)
        if (theme == "PERSONALIZADO") {
            Text("Color personalizado", color = Color.White, fontWeight = FontWeight.Bold)
            ColorSliderRow("Rojo", custom.red, displayAccent) { value -> custom = Color(value, custom.green, custom.blue); StingerPrefs.setCustomColor(context, custom) }
            ColorSliderRow("Verde", custom.green, displayAccent) { value -> custom = Color(custom.red, value, custom.blue); StingerPrefs.setCustomColor(context, custom) }
            ColorSliderRow("Azul", custom.blue, displayAccent) { value -> custom = Color(custom.red, custom.green, value); StingerPrefs.setCustomColor(context, custom) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Coche de fondo", color = Color.White)
            Switch(checked = carBg, onCheckedChange = onCarBg)
        }
        Card(colors = CardDefaults.cardColors(containerColor = panelBg), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("Menú del coche", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Se oculta tras ${StingerPrefs.hideAfter(context)} s sin actividad.", color = softText, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    listOf(5, 8, 12).forEach { seconds ->
                        Text("${seconds}s", color = displayAccent, modifier = Modifier.border(1.dp, displayAccent, RoundedCornerShape(8.dp)).clickable { StingerPrefs.setHideAfter(context, seconds) }.padding(9.dp))
                    }
                }
            }
        }
        Button(onClick = { android.widget.Toast.makeText(context, "Ajustes guardados automáticamente en este móvil", android.widget.Toast.LENGTH_SHORT).show() }, colors = ButtonDefaults.buttonColors(containerColor = displayAccent), modifier = Modifier.fillMaxWidth()) { Text("Guardar perfil", color = Color.Black, fontWeight = FontWeight.Bold) }
        Text("Los cambios se aplican en Android Auto al conectar.", color = softText, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ClockSettings(context: android.content.Context, accent: Color) {
    var visible by remember { mutableStateOf(StingerPrefs.clockIds(context)) }
    var style by remember { mutableStateOf(StingerPrefs.clockStyle(context)) }
    var size by remember { mutableStateOf(StingerPrefs.clockSize(context)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Relojes del panel", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Activa los que quieras mostrar. Usa las flechas para cambiar su orden.", color = softText, fontSize = 12.sp)
        gaugeSpecs.forEach { spec ->
            val isVisible = spec.id in visible
            Card(colors = CardDefaults.cardColors(containerColor = panelBg), shape = RoundedCornerShape(13.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(spec.label, color = if (isVisible) Color.White else softText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(spec.unit, color = softText, fontSize = 11.sp)
                    }
                    Text("↑", color = accent, modifier = Modifier.clickable {
                        val index = visible.indexOf(spec.id)
                        if (index > 0) visible = visible.toMutableList().also { it.add(index - 1, it.removeAt(index)) }.also { StingerPrefs.setClockIds(context, it) }
                    }.padding(8.dp))
                    Text("↓", color = accent, modifier = Modifier.clickable {
                        val index = visible.indexOf(spec.id)
                        if (index >= 0 && index < visible.lastIndex) visible = visible.toMutableList().also { it.add(index + 1, it.removeAt(index)) }.also { StingerPrefs.setClockIds(context, it) }
                    }.padding(8.dp))
                    Switch(checked = isVisible, onCheckedChange = { enabled ->
                        visible = (if (enabled) (visible + spec.id) else visible - spec.id).also { StingerPrefs.setClockIds(context, it) }
                    })
                }
            }
        }
        Text("Estilo", color = Color.White, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Circular", "Digital", "Mixto").forEach { option ->
                Text(option, color = if (style == option) Color.Black else softText, fontSize = 11.sp,
                    modifier = Modifier.weight(1f).background(if (style == option) accent else panelBg, RoundedCornerShape(10.dp))
                        .clickable { style = option; StingerPrefs.setClockStyle(context, option) }.padding(10.dp), textAlign = TextAlign.Center)
            }
        }
        SliderRow("Tamaño del reloj", size, { size = it; StingerPrefs.setClockSize(context, it) }, accent)
        Button(onClick = { StingerPrefs.resetLayout(context); visible = StingerPrefs.clockIds(context); style = StingerPrefs.clockStyle(context); size = StingerPrefs.clockSize(context) },
            colors = ButtonDefaults.buttonColors(containerColor = panelBg), modifier = Modifier.fillMaxWidth()) { Text("Restablecer diseño original", color = accent) }
        Text("Los datos sin respuesta de la ECU aparecen como raya; no se rellenan con valores estimados.", color = softText, fontSize = 11.sp)
    }
}

@Composable
private fun ColorSliderRow(title: String, value: Float, accent: Color, onValue: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color.White, fontSize = 12.sp)
            Text((value * 255).toInt().toString(), color = accent, fontSize = 11.sp)
        }
        Slider(value = value, onValueChange = { onValue(it.coerceIn(0f, 1f)) }, valueRange = 0f..1f)
    }
}

@Composable
private fun SliderRow(title: String, value: Float, onValue: (Float) -> Unit, accent: Color) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color.White, fontSize = 13.sp)
            Text("${(value * 100).toInt()} %", color = accent, fontSize = 12.sp)
        }
        Slider(value = value, onValueChange = onValue, valueRange = .1f..1f)
    }
}

@Composable
fun AndroidAutoDashboard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val metrics = observeMetrics(context)
    var page by remember { mutableStateOf("RELOJES") }
    var menuVisible by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    val accent = selectedThemeColor(context, StingerPrefs.theme(context))
    val timeout = StingerPrefs.hideAfter(context).coerceIn(3, 30) * 1000L
    LaunchedEffect(menuVisible, refresh) {
        if (menuVisible) {
            delay(timeout)
            menuVisible = false
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(baseBg).pointerInput(Unit) {
        detectTapGestures(onTap = { menuVisible = !menuVisible; refresh++ })
    }) {
        val compact = maxWidth < 750.dp
        Column(Modifier.fillMaxSize().padding(if (compact) 10.dp else 22.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("STINGER GT PERFORMANCE", color = accent, fontSize = if (compact) 15.sp else 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text(if (metrics["connected"] == "true") "OBD2 · CONECTADO" else "OBD2 · SIN CONEXIÓN", color = if (metrics["connected"] == "true") accent else softText, fontSize = if (compact) 10.sp else 13.sp)
            }
            when (page) {
                "AJUSTES" -> CarSettings(context, accent)
                "DIAGNÓSTICO" -> CarInfoPage("DIAGNÓSTICO · SOLO LECTURA", listOf(
                    "Estado OBD2" to if (metrics["connected"] == "true") "Conectado" else "Sin conexión",
                    "Códigos actuales" to (metrics["dtcs"] ?: "Sin lectura"),
                    "Última lectura" to (metrics["updated"] ?: "—"),
                    "Borrar códigos" to "No disponible · nunca se envían comandos de borrado"
                ), accent)
                "VEHÍCULO" -> CarInfoPage("VEHÍCULO · SOLO LECTURA", listOf(
                    "Refrigerante (SAE)" to "${metrics["coolant"] ?: "—"} °C",
                    "Aceite (SAE 5C)" to "${metrics["oil"] ?: "—"} °C",
                    "Admisión (SAE)" to "${metrics["intake"] ?: "—"} °C",
                    "Batería ECU (SAE)" to "${metrics["voltage"] ?: "—"} V",
                    "Puertas, clima, ventanas" to "No disponible por OBD genérico",
                    "Arranque remoto" to "Deshabilitado · integración no verificada"
                ), accent)
                "RENDIMIENTO" -> CarInfoPage("RENDIMIENTO · LECTURAS SAE", listOf(
                    "Carga motor" to "${metrics["load"] ?: "—"} %",
                    "Acelerador" to "${metrics["throttle"] ?: "—"} %",
                    "RPM" to (metrics["rpm"] ?: "—"),
                    "Velocidad" to "${metrics["speed"] ?: "—"} km/h",
                    "Potencia / par" to "No estimados sin calibración"
                ), accent)
                "REGISTROS" -> CarInfoPage("REGISTROS", listOf(
                    "RPM máxima observada" to (metrics["max_rpm"] ?: "—"),
                    "Velocidad máxima observada" to "${metrics["max_speed"] ?: "—"} km/h",
                    "Temperatura refrigerante máxima" to "${metrics["max_coolant"] ?: "—"} °C",
                    "Códigos guardados" to (metrics["dtcs"] ?: "Sin lectura")
                ), accent)
                else -> {
                    val selectedClocks = StingerPrefs.clockIds(context).mapNotNull { id -> gaugeSpecs.firstOrNull { it.id == id } }.take(8)
                    if (selectedClocks.isEmpty()) {
                        Text("No hay relojes visibles. Personalízalos desde la app del móvil.", color = softText, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    } else {
                        selectedClocks.chunked(if (compact) 2 else 4).forEach { row ->
                            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                row.forEach { spec ->
                                    GaugeTile(spec.label, metrics[spec.metric] ?: "—", spec.unit, accent,
                                        Modifier.weight(1f).fillMaxHeight(.92f), style = StingerPrefs.clockStyle(context), sizeScale = StingerPrefs.clockSize(context))
                                }
                                repeat((if (compact) 2 else 4) - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
            if (menuVisible) {
                val sections = listOf("RELOJES", "RENDIMIENTO", "REGISTROS", "DIAGNÓSTICO", "VEHÍCULO", "AJUSTES")
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    sections.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { label ->
                                Text(label, color = if (page == label) accent else Color.White, fontWeight = FontWeight.Bold, fontSize = if (compact) 12.sp else 16.sp, textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f).border(1.dp, if (page == label) accent else Color(0xFF485149), RoundedCornerShape(12.dp)).clickable { page = label; refresh++ }.padding(vertical = if (compact) 9.dp else 14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun describeCode(code: String): String {
    val common = mapOf(
        "P0171" to "Mezcla demasiado pobre (banco 1)",
        "P0172" to "Mezcla demasiado rica (banco 1)",
        "P0299" to "Presión de sobrealimentación inferior a la solicitada",
        "P0234" to "Sobrepresión del turbocompresor",
        "P0300" to "Fallos de combustión aleatorios o múltiples",
        "P0420" to "Eficacia del catalizador por debajo del umbral (banco 1)",
        "P0430" to "Eficacia del catalizador por debajo del umbral (banco 2)",
        "P0101" to "Rango o funcionamiento del caudalímetro de aire",
        "P0113" to "Señal alta del sensor de temperatura de admisión",
        "P0128" to "Temperatura de refrigerante inferior a la regulada",
        "P0301" to "Fallos de combustión en cilindro 1",
        "P0302" to "Fallos de combustión en cilindro 2",
        "P0303" to "Fallos de combustión en cilindro 3",
        "P0304" to "Fallos de combustión en cilindro 4",
        "P0305" to "Fallos de combustión en cilindro 5",
        "P0306" to "Fallos de combustión en cilindro 6"
    )
    return common[code] ?: "$code · descripción específica no incluida; consulta un lector de taller"
}

@Composable
private fun observeMetrics(context: android.content.Context): Map<String, String> {
    val prefs = remember(context) { StingerPrefs.store(context) }
    fun snapshot(): Map<String, String> = mapOf(
        "connected" to prefs.getBoolean("obd_connected", false).toString(),
        "rpm" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_rpm", "—") ?: "—" else "—",
        "speed" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_speed", "—") ?: "—" else "—",
        "coolant" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_coolant", "—") ?: "—" else "—",
        "oil" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_oil", "—") ?: "—" else "—",
        "boost" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_boost", "—") ?: "—" else "—",
        "intake" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_intake", "—") ?: "—" else "—",
        "throttle" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_throttle", "—") ?: "—" else "—",
        "load" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_load", "—") ?: "—" else "—",
        "voltage" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_voltage", "—") ?: "—" else "—",
        "fuel" to if (prefs.getBoolean("obd_connected", false)) prefs.getString("obd_fuel", "—") ?: "—" else "—",
        "dtcs" to (prefs.getString("obd_dtcs", null)?.split(",")?.filter { it.isNotBlank() }?.joinToString(" · ") { describeCode(it) }?.ifBlank { "Sin códigos almacenados por la ECU" } ?: "Sin lectura"),
        "updated" to if (prefs.getLong("obd_last_update", 0L) > 0) java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date(prefs.getLong("obd_last_update", 0L))) else "—",
        "max_rpm" to prefs.getInt("obd_rpm_max", 0).takeIf { it > 0 }?.toString().orEmpty().ifBlank { "—" },
        "max_speed" to prefs.getInt("obd_speed_max", 0).takeIf { it > 0 }?.toString().orEmpty().ifBlank { "—" },
        "max_coolant" to prefs.getInt("obd_coolant_max", -40).takeIf { it > -40 }?.toString().orEmpty().ifBlank { "—" }
    )
    var values by remember(prefs) { mutableStateOf(snapshot()) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key?.startsWith("obd_") == true) values = snapshot()
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return values
}

@Composable
private fun CarSettings(context: android.content.Context, accent: Color) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("AJUSTES · PERSONALIZA DESDE EL MÓVIL", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            themeColors.forEach { (name, color) ->
                Box(Modifier.size(28.dp).background(color, CircleShape).border(if (name == StingerPrefs.theme(context)) 2.dp else 0.dp, Color.White, CircleShape).clickable { StingerPrefs.setTheme(context, name) })
            }
        }
        Text("Elige un color aquí. Para relojes, perfiles y ajustes complejos, usa la app móvil con el vehículo estacionado.", color = softText, fontSize = 13.sp)
    }
}

@Composable
private fun CarInfoPage(title: String, lines: List<Pair<String, String>>, accent: Color) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        lines.forEach { (label, value) ->
            Row(Modifier.fillMaxWidth().border(1.dp, Color(0xFF303630), RoundedCornerShape(10.dp)).padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, color = Color.White, fontSize = 14.sp)
                Text(value, color = softText, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun GaugeTile(label: String, value: String, unit: String, accent: Color, modifier: Modifier = Modifier, compact: Boolean = false, style: String = "Circular", sizeScale: Float = .72f) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val displayBrightness = StingerPrefs.brightness(context).coerceIn(.1f, 1f)
    val litAccent = accent.copy(alpha = displayBrightness)
    val glowStrength = StingerPrefs.glow(context) * displayBrightness
    val transition = rememberInfiniteTransition(label = "gauge-pulse")
    val halo by transition.animateFloat(initialValue = .45f, targetValue = .86f, animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "halo")
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF070A08)), shape = RoundedCornerShape(18.dp)) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(if (compact) 3.dp else 7.dp), contentAlignment = Alignment.Center) {
            if (style == "Digital") {
                Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Center) {
                    Text(label, color = litAccent, fontSize = if (compact) 9.sp else 13.sp, fontWeight = FontWeight.Bold)
                    Text(value, color = Color.White, fontSize = if (compact) 20.sp else (24 + 14 * sizeScale).sp, fontWeight = FontWeight.Black, maxLines = 1)
                    if (unit.isNotBlank()) Text(unit, color = softText, fontSize = 11.sp)
                    Box(Modifier.fillMaxWidth().padding(top = 8.dp).height(3.dp).background(litAccent.copy(alpha = glowStrength), RoundedCornerShape(4.dp)))
                }
            } else {
            val canvasSize = (if (compact) maxWidth * .92f else minOf(maxWidth, maxHeight) * .92f) * sizeScale.coerceIn(.35f, 1f)
            Canvas(Modifier.size(canvasSize)) {
                val stroke = size.minDimension * .075f
                val inset = stroke * 1.1f
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                val topLeft = Offset(inset, inset)
                drawArc(litAccent.copy(alpha = halo * glowStrength), 135f, 270f, false, topLeft, arcSize, style = Stroke(stroke * 1.65f, cap = StrokeCap.Round))
                drawArc(litAccent, 135f, 270f, false, topLeft, arcSize, style = Stroke(stroke * .42f, cap = StrokeCap.Round))
                for (i in 0..24) {
                    val a = Math.toRadians((135 + i * (270.0 / 24)).toDouble())
                    val outer = size.minDimension * .40f
                    val inner = outer - if (i % 3 == 0) stroke * 1.1f else stroke * .55f
                    val center = Offset(size.width / 2, size.height / 2)
                    drawLine(litAccent.copy(alpha = if (i % 3 == 0) .95f else .55f), Offset(center.x + cos(a).toFloat() * inner, center.y + sin(a).toFloat() * inner), Offset(center.x + cos(a).toFloat() * outer, center.y + sin(a).toFloat() * outer), strokeWidth = if (i % 3 == 0) stroke * .24f else stroke * .13f, cap = StrokeCap.Round)
                }
                val center = Offset(size.width / 2, size.height / 2)
                val needleAngle = Math.toRadians(225.0)
                val end = Offset(center.x + cos(needleAngle).toFloat() * size.minDimension * .29f, center.y + sin(needleAngle).toFloat() * size.minDimension * .29f)
                drawLine(litAccent.copy(alpha = .8f), center, end, strokeWidth = stroke * .3f, cap = StrokeCap.Round)
                drawCircle(litAccent, radius = stroke * .45f, center = center)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(label, color = Color.White, fontSize = if (compact) 8.sp else 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(value, color = Color.White, fontSize = if (compact) 17.sp else 30.sp, fontWeight = FontWeight.Black, lineHeight = if (compact) 20.sp else 34.sp)
                if (unit.isNotBlank()) Text(unit, color = litAccent, fontSize = if (compact) 8.sp else 13.sp, fontWeight = FontWeight.SemiBold)
            }
            }
        }
    }
}
