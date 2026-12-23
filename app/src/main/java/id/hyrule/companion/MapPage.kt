package id.hyrule.companion

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class MapPoint(val name: String, val category: String, val layer: String, val x: Float, val y: Float, val detail: String) {
    val key get() = "$category|$name|$x|$y"
}

private val colors = mapOf(
    "Shrine" to Color(0xFFE7C77A), "Korok" to Color(0xFF9BD36A), "Tower" to Color(0xFF80C9FF),
    "Dispenser" to Color(0xFFFFA66B), "Toko" to Color.White
)

private fun layerName(raw: String) = when (raw.trim().lowercase()) {
    "sky" -> "Langit"
    "depths" -> "Kedalaman"
    else -> "Permukaan"
}

private fun loadPoints(context: Context): List<MapPoint> {
    val all = mutableListOf<MapPoint>()
    fun load(file: String, parse: (List<String>) -> MapPoint?) {
        context.assets.open("totk/$file").bufferedReader().useLines { lines ->
            lines.drop(1).forEach { line ->
                runCatching { parse(csvCells(line).map { it.trim() }) }.getOrNull()?.let(all::add)
            }
        }
    }
    load("shrines.csv") { c -> MapPoint(c[0], "Shrine", layerName(c[6]), c[9].toFloat(), c[10].toFloat(), c[5]) }
    load("korok_seeds.csv") { c ->
        val z = c[4].toFloat()
        val layer = if (z > 1000) "Langit" else if (z < -100) "Kedalaman" else "Permukaan"
        MapPoint("Korok", "Korok", layer, c[2].toFloat(), c[3].toFloat(), c[1])
    }
    load("skyview_towers.csv") { c -> MapPoint(c[0], "Tower", "Permukaan", c[1].toFloat(), c[2].toFloat(), "Skyview Tower") }
    load("dispensers.csv") { c -> MapPoint(c[0], "Dispenser", layerName(c[2]), c[15].toFloat(), c[16].toFloat(), c[1]) }
    load("shop_data.csv") { c -> MapPoint(c[0], "Toko", "Permukaan", c[4].toFloat(), c[5].toFloat(), c[2]) }
    return all
}

@Composable
fun MapPage() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("map_found", Context.MODE_PRIVATE) }
    var found by remember { mutableStateOf(prefs.getStringSet("found", emptySet())!!.toSet()) }
    var points by remember { mutableStateOf<List<MapPoint>>(emptyList()) }
    var layer by remember { mutableStateOf("Permukaan") }
    var active by remember { mutableStateOf(colors.keys.toSet()) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<MapPoint?>(null) }
    var scale by remember { mutableFloatStateOf(0f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(Unit) { points = withContext(Dispatchers.IO) { loadPoints(context) } }
    val shown = points.filter {
        it.layer == layer && it.category in active &&
            (it.name.contains(query, true) || it.detail.contains(query, true))
    }
    val current by rememberUpdatedState(shown)
    // Dunia: X -5000..5000, Y -4000..4000 (utara di atas)
    fun place(p: MapPoint) = Offset(p.x + 5000f, 4000f - p.y) * scale + offset

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(query, { query = it; selected = null }, Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            placeholder = { Text("Cari lokasi") }, singleLine = true)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Langit", "Permukaan", "Kedalaman").forEach { l ->
                FilterChip(layer == l, { layer = l; selected = null }, { Text(l) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { (name, color) ->
                FilterChip(name in active, {
                    active = if (name in active) active - name else active + name
                    selected = null
                }, { Text(name, color = color) })
            }
        }
        Canvas(
            Modifier.weight(1f).fillMaxWidth().clipToBounds()
                .onSizeChanged {
                    if (scale == 0f) {
                        scale = minOf(it.width / 10000f, it.height / 8000f)
                        offset = Offset((it.width - 10000 * scale) / 2, (it.height - 8000 * scale) / 2)
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { center, pan, zoom, _ ->
                        val next = (scale * zoom).coerceIn(0.05f, 2f)
                        offset = center - (center - offset) * (next / scale) + pan
                        scale = next
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        selected = current.map { it to (place(it) - tap).getDistance() }
                            .filter { it.second < 24.dp.toPx() }
                            .minByOrNull { it.second }?.first
                    }
                }
        ) {
            drawRect(Color(0xFF243D32))
            for (i in 0..10) {
                val x = offset.x + i * 1000 * scale
                drawLine(Color(0x554F8068), Offset(x, offset.y), Offset(x, offset.y + 8000 * scale))
            }
            for (i in 0..8) {
                val y = offset.y + i * 1000 * scale
                drawLine(Color(0x554F8068), Offset(offset.x, y), Offset(offset.x + 10000 * scale, y))
            }
            shown.forEach { p ->
                val alpha = if (p.key in found) 0.25f else 1f
                drawCircle(colors.getValue(p.category).copy(alpha = alpha), (if (p == selected) 9 else 4).dp.toPx(), place(p))
            }
        }
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text("${shown.size} lokasi, ${shown.count { it.key in found }} sudah ditemukan")
            selected?.let { p ->
                Text("${p.name}: ${p.detail} (X ${p.x.toInt()}, Y ${p.y.toInt()})")
                Button({
                    found = if (p.key in found) found - p.key else found + p.key
                    prefs.edit().putStringSet("found", found).apply()
                }) { Text(if (p.key in found) "Batalkan tanda" else "Tandai ditemukan") }
            }
        }
    }
}
