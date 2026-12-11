package com.aatorque.stats

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
    "VERDE NE�N" to Color(0xFF39FF14),
    "ROJO NE�N" to Color(0xFFFF303B),
    "AZUL EL�CTRICO" to Color(0xFF00AFFF),
    "MORADO NE�N" to Color(0xFFB833FF),
    "ROSA NE�N" to Color(0xFFFF2EA6),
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
}

class PhoneMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(5, 7, 6)
        window.navigationBarColor = android.graphics.Color.rgb(5, 7, 6)
        setContent { StingerTheme { PhoneHome(this) } }
    }
}

@Composable
private fun StingerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(primary = themeColors["VERDE FOSFORITO"]!!, background = baseBg, surface = panelBg), content = content)
}

@Composable
fun PhoneHome(context: android.content.Context) {
    var page by remember { mutableStateOf("Inicio") }
    var theme by remember { mutableStateOf(StingerPrefs.theme(context)) }
    var glow by remember { mutableStateOf(StingerPrefs.glow(context)) }
    var brightness by remember { mutableStateOf(StingerPrefs.brightness(context)) }
    var carBg by remember { mutableStateOf(StingerPrefs.carBackground(context)) }
    val accent = themeColors[theme] ?: Color(0xFF39FF14)

    Column(Modifier.fillMaxSize().background(baseBg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("STINGER GT", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                Text("PERFORMANCE", color = accent, letterSpacing = 3.sp, fontSize = 11.sp)
            }
            Text("OBD2 � SIN CONEXI�N", color = softText, fontSize = 11.sp)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Inicio", "Relojes", "Temas", "Ajustes").forEach { item ->
                val selected = page == item
                Text(item, color = if (selected) accent else softText, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).border(1.dp, if (selected) accent else Color(0xFF252B26), RoundedCornerShape(12.dp))
                        .clickable { page = item }.padding(vertical = 11.dp), textAlign = TextAlign.Center)
            }
        }
        when (page) {
            "Temas", "Ajustes" -> SettingsPage(context, accent, theme, { theme = it; StingerPrefs.setTheme(context, it) }, glow, { glow = it; StingerPrefs.setGlow(context, it) }, brightness, { brightness = it; StingerPrefs.setBrightness(context, it) }, carBg, { carBg = it; StingerPrefs.setCarBackground(context, it) })
            "Relojes" -> ClockSettings(accent)
            else -> HomePage(accent)
        }
    }
}

@Composable
private fun HomePage(accent: Color) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text("Panel del veh�culo", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Lecturas en tiempo real aparecer�n al conectar un adaptador OBD2.", color = softText, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GaugeTile("TURBO", "-", "BAR", accent, Modifier.weight(1f))
            GaugeTile("RPM", "-", "rpm", accent, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GaugeTile("VELOCIDAD", "-", "km/h", accent, Modifier.weight(1f))
            GaugeTile("TEMP. ACEITE", "-", "�C", accent, Modifier.weight(1f))
        }
        Card(colors = CardDefaults.cardColors(containerColor = panelBg), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Conexi�n OBD2", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Conecta un ELM327 Bluetooth desde la secci�n Ajustes.", color = softText, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Text("Datos sin conexi�n no disponibles", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingsPage(context: android.content.Context, accent: Color, theme: String, onTheme: (String) -> Unit, glow: Float, onGlow: (Float) -> Unit, brightness: Float, onBrightness: (Float) -> Unit, carBg: Boolean, onCarBg: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Personalizar panel", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("TURBO", "RPM", "VELOCIDAD", "ACEITE").forEach { GaugeTile(it, "-", "", accent, Modifier.weight(1f).height(112.dp), compact = true) }
        }
        Text("Tema de color", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        val colors = themeColors.entries.toList()
        colors.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (name, color) ->
                    Column(Modifier.weight(1f).border(if (name == theme) 2.dp else 1.dp, if (name == theme) color else Color(0xFF343A35), RoundedCornerShape(12.dp)).clickable { onTheme(name) }.padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(18.dp).background(color, CircleShape))
                        Text(name.replace(" ", "\n"), color = if (name == theme) color else softText, fontSize = 9.sp, textAlign = TextAlign.Center, lineHeight = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        SliderRow("Intensidad del ne�n", glow, onGlow, accent)
        SliderRow("Brillo", brightness, onBrightness, accent)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Coche de fondo", color = Color.White)
            Switch(checked = carBg, onCheckedChange = onCarBg)
        }
        Card(colors = CardDefaults.cardColors(containerColor = panelBg), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("Men� del coche", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Se oculta tras ${StingerPrefs.hideAfter(context)} s sin actividad.", color = softText, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    listOf(5, 8, 12).forEach { seconds ->
                        Text("${seconds}s", color = accent, modifier = Modifier.border(1.dp, accent, RoundedCornerShape(8.dp)).clickable { StingerPrefs.setHideAfter(context, seconds) }.padding(9.dp))
                    }
                }
            }
        }
        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = accent), modifier = Modifier.fillMaxWidth()) { Text("Guardar perfil", color = Color.Black, fontWeight = FontWeight.Bold) }
        Text("Los cambios se aplican en Android Auto al conectar.", color = softText, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ClockSettings(accent: Color) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Relojes", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        listOf("TURBO � Presi�n de sobrealimentaci�n", "RPM � Revoluciones", "VELOCIDAD � km/h", "TEMP. ACEITE � �C", "REFRIGERANTE � �C").forEach { item ->
            Card(colors = CardDefaults.cardColors(containerColor = panelBg), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(item, color = Color.White, fontSize = 13.sp)
                    Text("VISIBLE", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("A�adir, ocultar, ordenar y cambiar el tama�o estar� disponible en esta pantalla.", color = softText, fontSize = 12.sp)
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
    var page by remember { mutableStateOf("RELOJES") }
    var menuVisible by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    val accent = themeColors[StingerPrefs.theme(context)] ?: themeColors["VERDE FOSFORITO"]!!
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
                Text("OBD2 � SIN CONEXI�N", color = softText, fontSize = if (compact) 10.sp else 13.sp)
            }
            when (page) {
                "AJUSTES" -> CarSettings(accent)
                "DIAGN�STICO" -> CarInfoPage("DIAGN�STICO", listOf("Estado OBD2" to "Sin conexi�n", "C�digos de aver�a" to "-", "Historial" to "Sin lecturas"), accent)
                "VEH�CULO" -> CarInfoPage("VEH�CULO � SOLO LECTURA", listOf("Temperatura refrigerante" to "- �C", "Voltaje de bater�a" to "- V", "Puertas" to "No disponible", "Climatizador" to "No disponible", "Arranque remoto" to "No disponible"), accent)
                "RENDIMIENTO" -> CarInfoPage("RENDIMIENTO", listOf("Potencia estimada" to "-", "Par estimado" to "-", "Consumo" to "-", "Aceleraci�n 0-100" to "-"), accent)
                "REGISTROS" -> CarInfoPage("REGISTROS", listOf("Sesiones" to "Sin datos", "Valores m�ximos" to "-", "C�digos guardados" to "-"), accent)
                else -> {
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("TURBO" to "BAR", "RPM" to "rpm", "VELOCIDAD" to "km/h", "TEMP. ACEITE" to "�C").forEach { (label, unit) -> GaugeTile(label, "-", unit, accent, Modifier.weight(1f).fillMaxHeight(.82f)) }
                    }
                }
            }
            if (menuVisible) {
                val sections = listOf("RELOJES", "RENDIMIENTO", "REGISTROS", "DIAGN�STICO", "VEH�CULO", "AJUSTES")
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

@Composable
private fun CarSettings(accent: Color) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("AJUSTES � PERSONALIZA DESDE EL M�VIL", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            themeColors.forEach { (name, color) ->
                Box(Modifier.size(28.dp).background(color, CircleShape).border(if (color == accent) 2.dp else 0.dp, Color.White, CircleShape).clickable { })
            }
        }
        Text("Perfiles, disposici�n y ajustes complejos: abre la app en el m�vil con el coche estacionado.", color = softText, fontSize = 13.sp)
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
private fun GaugeTile(label: String, value: String, unit: String, accent: Color, modifier: Modifier = Modifier, compact: Boolean = false) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val glowStrength = StingerPrefs.glow(context)
    val transition = rememberInfiniteTransition(label = "gauge-pulse")
    val halo by transition.animateFloat(initialValue = .45f, targetValue = .86f, animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "halo")
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF070A08)), shape = RoundedCornerShape(18.dp)) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(if (compact) 3.dp else 7.dp), contentAlignment = Alignment.Center) {
            val canvasSize = if (compact) maxWidth * .92f else minOf(maxWidth, maxHeight) * .92f
            Canvas(Modifier.size(canvasSize)) {
                val stroke = size.minDimension * .075f
                val inset = stroke * 1.1f
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                val topLeft = Offset(inset, inset)
                drawArc(accent.copy(alpha = halo * glowStrength), 135f, 270f, false, topLeft, arcSize, style = Stroke(stroke * 1.65f, cap = StrokeCap.Round))
                drawArc(accent, 135f, 270f, false, topLeft, arcSize, style = Stroke(stroke * .42f, cap = StrokeCap.Round))
                for (i in 0..24) {
                    val a = Math.toRadians((135 + i * (270.0 / 24)).toDouble())
                    val outer = size.minDimension * .40f
                    val inner = outer - if (i % 3 == 0) stroke * 1.1f else stroke * .55f
                    val center = Offset(size.width / 2, size.height / 2)
                    drawLine(accent.copy(alpha = if (i % 3 == 0) .95f else .55f), Offset(center.x + cos(a).toFloat() * inner, center.y + sin(a).toFloat() * inner), Offset(center.x + cos(a).toFloat() * outer, center.y + sin(a).toFloat() * outer), strokeWidth = if (i % 3 == 0) stroke * .24f else stroke * .13f, cap = StrokeCap.Round)
                }
                val center = Offset(size.width / 2, size.height / 2)
                val needleAngle = Math.toRadians(225.0)
                val end = Offset(center.x + cos(needleAngle).toFloat() * size.minDimension * .29f, center.y + sin(needleAngle).toFloat() * size.minDimension * .29f)
                drawLine(accent.copy(alpha = .8f), center, end, strokeWidth = stroke * .3f, cap = StrokeCap.Round)
                drawCircle(accent, radius = stroke * .45f, center = center)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(label, color = Color.White, fontSize = if (compact) 8.sp else 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(value, color = Color.White, fontSize = if (compact) 17.sp else 30.sp, fontWeight = FontWeight.Black, lineHeight = if (compact) 20.sp else 34.sp)
                if (unit.isNotBlank()) Text(unit, color = accent, fontSize = if (compact) 8.sp else 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

