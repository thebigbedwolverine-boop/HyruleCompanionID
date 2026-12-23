package id.hyrule.companion

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val ComponentActivity.store by preferencesDataStore(name = "hyrule_progress")
private val forest = Color(0xFFB6D5A8)
private val gold = Color(0xFFE7C77A)
private val surfaceDark = Color(0xFF1B2B24)
private val page = Color(0xFF101B17)

private val goals = listOf(
    "Selesaikan Great Sky Island", "Aktifkan Lookout Landing", "Selesaikan Regional Phenomena: Rito",
    "Selesaikan Regional Phenomena: Goron", "Selesaikan Regional Phenomena: Zora",
    "Selesaikan Regional Phenomena: Gerudo", "Dapatkan Master Sword", "Temui Hestu",
    "Buka akses Great Fairy", "Buka kemampuan Autobuild", "Buka Camera dan Hyrule Compendium",
    "Selesaikan Researcher in the Depths", "Kumpulkan 10 Korok Seed", "Kumpulkan 50 Korok Seed",
    "Kumpulkan 100 Korok Seed", "Selesaikan 10 Shrine", "Selesaikan 50 Shrine",
    "Selesaikan semua 152 Shrine", "Aktifkan 15 Skyview Tower", "Aktifkan 120 Lightroot",
    "Temukan 11 Geoglyph", "Kumpulkan Bubbul Gem", "Lengkapi satu set armor",
    "Jelajahi sumur", "Jelajahi gua", "Kumpulkan Sage's Will", "Kumpulkan Schema Stone",
    "Dapatkan medali monster", "Selesaikan pertarungan terakhir", "Lengkapi Hyrule Compendium"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scope = rememberCoroutineScope()
            val completed by store.data.map { prefs ->
                goals.indices.associateWith { prefs[booleanPreferencesKey("goal_$it")] ?: false }
            }.collectAsState(initial = emptyMap())
            HyruleHome(completed) { index, value ->
                scope.launch { store.edit { it[booleanPreferencesKey("goal_$index")] = value } }
            }
        }
    }
}

@Composable
private fun HyruleHome(done: Map<Int, Boolean>, toggle: (Int, Boolean) -> Unit) {
    var pageIndex by remember { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    val labels = listOf("Peta", "Checklist", "Database", "Statistik", "Panduan")
    val icons = listOf(Icons.Default.Map, Icons.Default.Checklist, Icons.Default.Storage, Icons.Default.Insights, Icons.Default.MenuBook)
    val titles = listOf("Peta Hyrule", "Checklist", "Database TOTK", "Statistik", "Panduan")
    MaterialTheme(colorScheme = darkColorScheme(primary = forest, secondary = gold, background = page, surface = surfaceDark)) {
        Scaffold(
            containerColor = page,
            topBar = {
                Row(Modifier.fillMaxWidth().height(58.dp).background(Color(0xFF14221C)).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            labels.forEachIndexed { i, label ->
                                DropdownMenuItem(text = { Text(label) }, leadingIcon = { Icon(icons[i], contentDescription = null) }, onClick = { pageIndex = i; menuOpen = false })
                            }
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(titles[pageIndex], color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("HYRULE COMPANION ID  •  TOTK", color = gold, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    IconButton(onClick = { pageIndex = 2 }) { Icon(Icons.Default.Search, contentDescription = "Cari database", tint = Color.White) }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF14221C), tonalElevation = 0.dp) {
                    labels.forEachIndexed { i, label ->
                        NavigationBarItem(selected = pageIndex == i, onClick = { pageIndex = i }, icon = { Icon(icons[i], contentDescription = label) }, label = { Text(label, fontSize = 10.sp) }, alwaysShowLabel = true)
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (pageIndex) {
                    0 -> MapPage()
                    1 -> TrackerPage(done, toggle)
                    2 -> CatalogPage()
                    3 -> ProgressPage(done)
                    else -> GuidePage()
                }
            }
        }
    }
}
private data class MapPoint(val name:String,val category:String,val layer:String,val x:Float,val y:Float,val detail:String)
@Composable
private fun MapPage() {
 val ctx=LocalContext.current
 var layer by remember { mutableStateOf("Permukaan") }; var category by remember { mutableStateOf("Semua") }; var query by remember { mutableStateOf("") }
 var points by remember { mutableStateOf<List<MapPoint>>(emptyList()) }; var selected by remember { mutableStateOf<MapPoint?>(null) }
 LaunchedEffect(Unit) {
  val all=mutableListOf<MapPoint>()
  fun load(file:String,parse:(List<String>)->MapPoint?) { ctx.assets.open("totk/$file").bufferedReader().useLines { it.drop(1).forEach { line -> runCatching { parse(csvCells(line)) }.getOrNull()?.let(all::add) } } }
  load("shrines.csv"){c->if(c.size<13)null else MapPoint(c[0],"Shrine",c[6],c[9].toFloatOrNull()?:0f,c[10].toFloatOrNull()?:0f,"${c[4]} • X ${c[9]} / Y ${c[10]} / Z ${c[11]}")}
  load("korok_seeds.csv"){c->if(c.size<6)null else {val z=c[4].toFloatOrNull()?:0f;MapPoint("Korok Seed","Korok",if(z>1000)"Langit" else if(z < -100)"Kedalaman" else "Permukaan",c[2].toFloatOrNull()?:0f,c[3].toFloatOrNull()?:0f,"${c[1]} • X ${c[2]} / Y ${c[3]} / Z ${c[4]}")}}
  load("skyview_towers.csv"){c->if(c.size<4)null else MapPoint(c[0].trim(),"Tower","Permukaan",c[1].trim().toFloatOrNull()?:0f,c[2].trim().toFloatOrNull()?:0f,"X ${c[1]} / Y ${c[2]} / Z ${c[3]}")}
  load("dispensers.csv"){c->if(c.size<18)null else MapPoint(c[0]+" — "+c[1],"Dispenser",c[2],c[15].toFloatOrNull()?:0f,c[16].toFloatOrNull()?:0f,"X ${c[15]} / Y ${c[16]} / Z ${c[17]}")}
  load("shop_data.csv"){c->if(c.size<7)null else MapPoint(c[0]+" — "+c[1],"Toko","Permukaan",c[4].toFloatOrNull()?:0f,c[5].toFloatOrNull()?:0f,"${c[2]} • X ${c[4]} / Y ${c[5]} / Z ${c[6]}")}
  points=all
 }
 val shown=points.filter{it.layer==layer&&(category=="Semua"||it.category==category)&&(it.name.contains(query,true)||it.detail.contains(query,true))}
 Column(Modifier.fillMaxSize().padding(12.dp)){
  Text("PETA HYRULE OFFLINE",color=gold,fontWeight=FontWeight.Bold); Text("Data lokasi tersimpan di perangkat • tanpa internet",color=forest,fontSize=11.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){listOf("Langit","Permukaan","Kedalaman").forEach{FilterChip(selected=layer==it,onClick={layer=it;selected=null},label={Text(it,fontSize=10.sp)})}}
  Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){listOf("Semua","Shrine","Korok","Tower","Dispenser","Toko").forEach{FilterChip(selected=category==it,onClick={category=it;selected=null},label={Text(it,fontSize=9.sp)})}}
  OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),label={Text("Cari lokasi")},singleLine=true)
  Text("${shown.size} lokasi • ${points.size} total titik",color=forest,fontSize=11.sp)
  Box(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF243D32),RoundedCornerShape(12.dp)).padding(8.dp)){
   Canvas(Modifier.fillMaxSize()){
    val w=size.width;val h=size.height
    for(i in 0..10){val x=w*i/10f;val y=h*i/10f;drawLine(Color(0x334F8068),Offset(x,0f),Offset(x,h),1f);drawLine(Color(0x334F8068),Offset(0f,y),Offset(w,y),1f)}
    shown.forEach{p->val x=((p.x+5000f)/10000f).coerceIn(0f,1f)*w;val y=(1f-(p.y+5000f)/10000f).coerceIn(0f,1f)*h;val c=when(p.category){"Shrine"->gold;"Korok"->Color(0xFF9BD36A);"Tower"->Color(0xFF80C9FF);"Dispenser"->Color(0xFFFFA66B);else->Color.White};drawCircle(c,if(selected==p)8f else 4f,Offset(x,y))}
   }
   Text("PETA KOORDINAT • ${layer.uppercase()}",color=Color.White,fontSize=10.sp,modifier=Modifier.align(Alignment.TopCenter))
  }
  selected?.let{Text(it.name+" • "+it.detail,color=gold,fontSize=11.sp)}
  LazyColumn(Modifier.weight(0.8f),verticalArrangement=Arrangement.spacedBy(3.dp)){items(shown.take(500)){p->Row(Modifier.fillMaxWidth().background(surfaceDark,RoundedCornerShape(8.dp)).clickable{selected=p}.padding(8.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Place,null,tint=gold);Spacer(Modifier.width(8.dp));Column{Text(p.name,color=Color.White,fontSize=12.sp);Text(p.category+" • "+p.detail,color=Color.LightGray,fontSize=9.sp)}}}}
 }
}

@Composable
private fun TrackerPage(done: Map<Int, Boolean>, toggle: (Int, Boolean) -> Unit) {
    var search by remember { mutableStateOf("") }
    val filtered = goals.mapIndexed { i, name -> i to name }.filter { it.second.contains(search, true) }
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Text("TRACKER PETUALANGAN", color = gold, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Cari target") }, singleLine = true)
        Text("${done.values.count { it }} / ${goals.size} selesai", color = forest, modifier = Modifier.padding(vertical = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(filtered) { (index, name) ->
                Row(Modifier.fillMaxWidth().background(surfaceDark, RoundedCornerShape(10.dp)).clickable { toggle(index, done[index] != true) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = done[index] == true, onCheckedChange = { toggle(index, it) })
                    Text(name, color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun GuidePage() {
    val tips = listOf(
        "Shrine dan Lightroot" to "Ada 152 Shrine dan 120 Lightroot. Banyak Lightroot berada di bawah lokasi Shrine.",
        "Korok Seed" to "Bawa Korok Seed ke Hestu untuk memperluas kapasitas senjata, busur, dan perisai.",
        "Gua dan Bubbulfrog" to "Kalahkan Bubbulfrog di dalam gua untuk memperoleh Bubbul Gem dan tukarkan dengan Koltin.",
        "Armor dan Great Fairy" to "Kumpulkan bahan armor dan buka Great Fairy untuk meningkatkan pertahanan serta efek set.",
        "Depths" to "Gunakan Brightbloom Seed untuk menerangi Depths. Lightroot menjadi titik perjalanan cepat.",
        "Sage's Will" to "Kumpulkan empat Sage's Will untuk meningkatkan kekuatan serangan seorang Sage.",
        "Zonai Devices" to "Gabungkan perangkat Zonai dengan Ultrahand dan tingkatkan Energy Cell untuk perjalanan lebih lama."
    )
    LazyColumn(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("PANDUAN", color = gold, fontWeight = FontWeight.Bold) }
        items(tips) { (title, body) ->
            Column(Modifier.fillMaxWidth().background(surfaceDark, RoundedCornerShape(12.dp)).padding(14.dp)) {
                Text(title, color = gold, fontWeight = FontWeight.Bold)
                Text(body, color = Color.White, fontSize = 13.sp)
            }
        }
        item { Text("Panduan ringkas buatan sendiri, bukan panduan resmi Nintendo.", color = Color.LightGray, fontSize = 10.sp) }
    }
}

@Composable
private fun ProgressPage(done: Map<Int, Boolean>) {
    val total = goals.size
    val count = done.values.count { it }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("PROGRES PETUALANGAN", color = gold, fontWeight = FontWeight.Bold)
        Text("$count dari $total target selesai", color = Color.White, fontSize = 22.sp)
        LinearProgressIndicator(progress = { count.toFloat() / total }, modifier = Modifier.fillMaxWidth(), color = forest)
        Text("${count * 100 / total}% target tracker", color = forest, fontWeight = FontWeight.Bold)
        Text("Progres tersimpan otomatis di perangkat. Persentase ini hanya mengukur target aplikasi, bukan completion resmi game.", color = Color.LightGray, fontSize = 12.sp)
    }
}


private data class CatalogRow(val title: String, val detail: String, val questId: Int? = null)

private fun csvCells(line: String): List<String> {
    val out = mutableListOf<String>()
    val cell = StringBuilder()
    var quoted = false
    var i = 0
    while (i < line.length) {
        val ch = line[i]
        if (ch == '"') {
            if (quoted && i + 1 < line.length && line[i + 1] == '"') {
                cell.append('"'); i++
            } else quoted = !quoted
        } else if (ch == ',' && !quoted) {
            out.add(cell.toString()); cell.clear()
        } else cell.append(ch)
        i++
    }
    out.add(cell.toString())
    return out
}

@Composable
private fun CatalogPage() {
    val context = LocalContext.current
    val activity = context as MainActivity
    val scope = rememberCoroutineScope()
    val completedQuests by activity.store.data.map { prefs ->
        (0 until 253).filter { prefs[booleanPreferencesKey("quest_$it")] == true }.toSet()
    }.collectAsState(initial = emptySet())
    var category by remember { mutableStateOf("Shrine") }
    var query by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf<List<CatalogRow>>(emptyList()) }
    var total by remember { mutableIntStateOf(0) }
    LaunchedEffect(category) {
        val file = when (category) {
            "Korok" -> "korok_seeds.csv"
            "Perlengkapan" -> "items_reference.csv"
            "Misi" -> "quests_full_253.csv"
            else -> "shrines.csv"
        }
        val parsed = context.assets.open("totk/$file").bufferedReader().useLines { lines ->
            lines.drop(1).mapNotNull { line ->
                val c = csvCells(line)
                when (category) {
                    "Korok" -> if (c.size >= 6) CatalogRow("Titik Korok", "${c[1]} • X ${c[2]} / Y ${c[3]} / Z ${c[4]}") else null
                    "Perlengkapan" -> if (c.size >= 4) CatalogRow(c[2], when(c[3]) { "5" -> "Armor"; "1" -> "Busur"; "2" -> "Perisai"; "3" -> "Senjata"; else -> "Item" }) else null
                    "Misi" -> if (c.size >= 4) CatalogRow(c[2], c[1] + if (c[3].isNotBlank()) " • " + c[3] else "", c[0].toIntOrNull()) else null
                    else -> if (c.size >= 13) CatalogRow(c[0], "${c[5]} • ${c[6]} • X ${c[10]} / Y ${c[11]} / Z ${c[12]}") else null
                }
            }.toList()
        }
        rows = parsed
        total = parsed.size
    }
    val filtered = rows.filter { it.title.contains(query, true) || it.detail.contains(query, true) }
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Text("DATABASE TOTK", color = gold, fontWeight = FontWeight.Bold)
        Text("Data referensi dengan pencarian lokal", color = Color.LightGray, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Shrine", "Korok", "Perlengkapan", "Misi").forEach { item ->
                FilterChip(selected = category == item, onClick = { category = item; query = "" }, label = { Text(item, fontSize = 10.sp) })
            }
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Cari dalam database") }, singleLine = true)
        if (category == "Misi") {
            Text("${completedQuests.size} / 253 misi selesai", color = forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            LinearProgressIndicator(progress = { completedQuests.size / 253f }, modifier = Modifier.fillMaxWidth(), color = forest)
        }
        Text(if (category == "Misi") "$total misi • ${filtered.size} ditampilkan" else "$total data • ${filtered.size} ditampilkan", color = forest, fontSize = 12.sp, modifier = Modifier.padding(vertical = 7.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items(filtered) { row ->
                Row(Modifier.fillMaxWidth().background(surfaceDark, RoundedCornerShape(9.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (category == "Misi" && row.questId != null) {
                        Checkbox(checked = row.questId in completedQuests, onCheckedChange = { checked ->
                            scope.launch { activity.store.edit { prefs ->
                                prefs[booleanPreferencesKey("quest_${row.questId}")] = checked
                            } }
                        })
                    }
                    Column(Modifier.weight(1f).padding(4.dp)) {
                        Text(row.title, color = gold, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(row.detail, color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
