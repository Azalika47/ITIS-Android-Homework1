package com.example.travel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val sea = Color(0xFF006D69)
private val ink = Color(0xFF16353C)
private val paper = Color(0xFFF3F7F6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("travel", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = sea, onSurface = ink)) {
                var welcome by remember { mutableStateOf(!prefs.getBoolean("finished", false)) }
                var sort by remember { mutableStateOf(Sort.valueOf(prefs.getString("sort", "NAME")!!)) }
                var choosing by rememberSaveable { mutableStateOf(false) }

                TripList(sort) { choosing = true }
                if (welcome) {
                    Welcome {
                        prefs.edit().putBoolean("finished", true).apply()
                        welcome = false
                    }
                } else if (choosing) {
                    SortSheet(sort, { choosing = false }) {
                        sort = it
                        prefs.edit().putString("sort", it.name).apply()
                        choosing = false
                    }
                }
            }
        }
    }
}

@Composable
private fun TripList(sort: Sort, onSort: () -> Unit) {
    Scaffold(
        containerColor = paper,
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onSort, containerColor = sea, contentColor = Color.White) {
                Text("⇅   Сортировка", fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Text("Мои путешествия", Modifier.padding(top = 20.dp), color = ink,
                fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("20 городов   ·   " + sort.title, Modifier.padding(vertical = 10.dp), color = sea)
            key(sort) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 96.dp)) {
                    items(sortedTrips(sort), key = { it.id }) { trip ->
                        Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp))
                            .padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(trip.flag, fontSize = 26.sp)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(trip.city, fontSize = 17.sp, color = ink, fontWeight = FontWeight.Bold)
                                Text(trip.country, fontSize = 13.sp, color = Color(0xFF586D73))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(trip.date.split("-").reversed().joinToString("."), color = ink, fontSize = 13.sp)
                                Text("ID " + trip.id, color = sea, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Welcome(finish: () -> Unit) {
    val pictures = listOf(R.drawable.paris, R.drawable.tokyo, R.drawable.rome,
        R.drawable.london, R.drawable.istanbul)
    val cities = listOf("Париж", "Токио", "Рим", "Лондон", "Стамбул")
    var page by rememberSaveable { mutableIntStateOf(0) }
    val last = page == pictures.lastIndex
    ModalBottomSheet(
        onDismissRequest = {},
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetGesturesEnabled = false,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false, shouldDismissOnClickOutside = false),
        dragHandle = null, containerColor = Color.White
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedContent(page, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)),
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    slideInHorizontally(tween(370)) { it * direction } togetherWith
                        slideOutHorizontally(tween(370)) { -it * direction }
                }, label = "Город") { index ->
                Image(painterResource(pictures[index]), cities[index],
                    Modifier.fillMaxWidth().aspectRatio(400f / 210f))
            }
            Text(cities[page], Modifier.padding(top = 14.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.padding(vertical = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pictures.indices.forEach { index ->
                    Box(Modifier.size(10.dp).background(if (page == index) sea else Color(0xFFD5E3E1), CircleShape))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { if (page > 0) page-- }, enabled = page > 0,
                    modifier = Modifier.weight(1f).height(50.dp)) { Text("Назад") }
                Button(onClick = { if (page == pictures.lastIndex) finish() else page++ },
                    modifier = Modifier.weight(1f).height(50.dp)) { Text(if (last) "Завершить" else "Вперёд") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortSheet(selected: Sort, close: () -> Unit, choose: (Sort) -> Unit) {
    ModalBottomSheet(onDismissRequest = close, containerColor = Color.White,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Text("Сортировка", Modifier.padding(horizontal = 24.dp), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Sort.entries.forEach { option ->
            Row(Modifier.fillMaxWidth().clickable { choose(option) }.padding(horizontal = 24.dp, vertical = 17.dp),
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected == option, onClick = null)
                Text(option.title, Modifier.padding(start = 16.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
