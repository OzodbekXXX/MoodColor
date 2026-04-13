package com.moodcolor.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moodcolor.app.data.model.ColorOptions
import com.moodcolor.app.data.model.ScenePart
import com.moodcolor.app.data.model.SceneParts
import com.moodcolor.app.data.model.SceneTypes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingScreen(
    onFinish: (Map<String, Triple<Int, Int, Int>>) -> Unit,
    onBack: () -> Unit
) {
    var selectedPart by remember { mutableStateOf<ScenePart?>(null) }
    var colors by remember { mutableStateOf(mapOf<String, Triple<Int, Int, Int>>()) }
    var showColorPicker by remember { mutableStateOf(false) }
    var selectedScene by remember { mutableStateOf(SceneTypes.types.first()) }
    var showSceneSelector by remember { mutableStateOf(false) }
    var currentParts by remember { mutableStateOf(SceneParts.getPartsForScene(selectedScene.id)) }

    // Scene o'zgarganda yangilanish
    LaunchedEffect(selectedScene) {
        currentParts = SceneParts.getPartsForScene(selectedScene.id)
        colors = emptyMap()
        selectedPart = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showSceneSelector = true }
                    ) {
                        Text("${selectedScene.emoji} ${selectedScene.name}")
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "O'zgartirish")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Orqaga")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Rasm ko'rsatish
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                DrawingCanvas(
                    sceneId = selectedScene.id,
                    colors = colors
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Qismlar ro'yxati
            Text(
                text = "Bo'yash uchun qismni tanlang:",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.height(150.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(currentParts) { part ->
                    val isSelected = selectedPart?.id == part.id
                    val hasColor = colors.containsKey(part.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedPart = part
                                showColorPicker = true
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (hasColor) 4.dp else 0.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = part.emoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = part.name,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (hasColor) {
                                val color = colors[part.id]!!
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(color.first, color.second, color.third))
                                        .border(1.dp, Color.Gray, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress ko'rsatish
            val coloredCount = colors.size
            val totalCount = currentParts.size
            LinearProgressIndicator(
                progress = coloredCount.toFloat() / totalCount,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "$coloredCount / $totalCount ta bo'yalgan",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onFinish(colors) },
                modifier = Modifier.fillMaxWidth(),
                enabled = colors.isNotEmpty()
            ) {
                Text(if (coloredCount == totalCount) "Tugatish va tahlil qilish" else "Tahlil qilish")
            }
        }
    }

    // Scene tanlash dialogi
    if (showSceneSelector) {
        AlertDialog(
            onDismissRequest = { showSceneSelector = false },
            title = { Text("Rasm tanlang") },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SceneTypes.types) { scene ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedScene = scene
                                    showSceneSelector = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (scene.id == selectedScene.id)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = scene.emoji, fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = scene.name,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = scene.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSceneSelector = false }) {
                    Text("Yopish")
                }
            }
        )
    }

    // Rang tanlash dialogi
    if (showColorPicker) {
        ColorPickerDialog(
            onDismiss = { showColorPicker = false },
            onColorSelected = { color ->
                selectedPart?.let { part ->
                    colors = colors + (part.id to color)
                }
                showColorPicker = false
            }
        )
    }
}

@Composable
fun DrawingCanvas(
    sceneId: String,
    colors: Map<String, Triple<Int, Int, Int>>
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Orqa fon
        drawRect(color = Color(200, 220, 240))

        when (sceneId) {
            "nature" -> drawNature(w, h, colors)
            "house" -> drawHouse(w, h, colors)
            "car" -> drawCar(w, h, colors)
            "animal" -> drawAnimal(w, h, colors)
            "flower" -> drawFlower(w, h, colors)
            "city" -> drawCity(w, h, colors)
            "sea" -> drawSea(w, h, colors)
            "food" -> drawFood(w, h, colors)
            "space" -> drawSpace(w, h, colors)
            else -> drawNature(w, h, colors)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNature(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Quyosh
    val quyoshColor = colors["quyosh"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = quyoshColor, radius = 40.dp.toPx(), center = Offset(w * 0.8f, h * 0.12f))
    drawCircle(color = Color.Black, radius = 40.dp.toPx(), center = Offset(w * 0.8f, h * 0.12f), style = Stroke(width = 3.dp.toPx()))

    // Bulut
    val bulutColor = colors["bulut"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = bulutColor, radius = 25.dp.toPx(), center = Offset(w * 0.25f, h * 0.12f))
    drawCircle(color = bulutColor, radius = 30.dp.toPx(), center = Offset(w * 0.35f, h * 0.1f))
    drawCircle(color = bulutColor, radius = 25.dp.toPx(), center = Offset(w * 0.45f, h * 0.12f))

    // Tepalik
    val tepalikColor = colors["tepalik"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawOval(color = tepalikColor, topLeft = Offset(w * 0.15f, h * 0.45f), size = androidx.compose.ui.geometry.Size(w * 0.7f, h * 0.3f))

    // Daraxt tanasi
    val tanaColor = colors["daraxt_tana"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = tanaColor, topLeft = Offset(w * 0.2f, h * 0.4f), size = androidx.compose.ui.geometry.Size(w * 0.06f, h * 0.25f))
    drawRect(color = tanaColor, topLeft = Offset(w * 0.7f, h * 0.4f), size = androidx.compose.ui.geometry.Size(w * 0.06f, h * 0.25f))

    // Daraxt barglari
    val bargColor = colors["daraxt_barg"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = bargColor, radius = 35.dp.toPx(), center = Offset(w * 0.23f, h * 0.32f))
    drawCircle(color = bargColor, radius = 35.dp.toPx(), center = Offset(w * 0.73f, h * 0.32f))

    // Gul
    val gulColor = colors["gul"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = gulColor, radius = 15.dp.toPx(), center = Offset(w * 0.5f, h * 0.65f))

    // Zamin
    val zaminColor = colors["zamin"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = zaminColor, topLeft = Offset(0f, h * 0.78f), size = androidx.compose.ui.geometry.Size(w, h * 0.22f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHouse(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Tom
    val tomColor = colors["tom"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = tomColor, topLeft = Offset(w * 0.2f, h * 0.1f), size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.15f))

    // Devor
    val devorColor = colors["devor"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = devorColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w * 0.7f, h * 0.45f))

    // Deraza
    val derazaColor = colors["deraza"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = derazaColor, topLeft = Offset(w * 0.3f, h * 0.35f), size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.15f))
    drawRect(color = derazaColor, topLeft = Offset(w * 0.55f, h * 0.35f), size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.15f))

    // Eshik
    val eshikColor = colors["eshik"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = eshikColor, topLeft = Offset(w * 0.4f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w * 0.2f, h * 0.2f))

    // Balkon
    val balkonColor = colors["balkon"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = balkonColor, topLeft = Offset(w * 0.28f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w * 0.1f, h * 0.08f))

    // Jomber
    val jomberColor = colors["jomber"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = jomberColor, topLeft = Offset(w * 0.05f, h * 0.3f), size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.35f))

    // Yo'l
    val yolColor = colors["yo_l"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = yolColor, topLeft = Offset(0f, h * 0.8f), size = androidx.compose.ui.geometry.Size(w, h * 0.2f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCar(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Kuzov
    val kuzovColor = colors["kuzov"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = kuzovColor, topLeft = Offset(w * 0.1f, h * 0.35f), size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.25f))
    drawRect(color = Color.Black, topLeft = Offset(w * 0.1f, h * 0.35f), size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.25f), style = Stroke(width = 2.dp.toPx()))

    // Shisha
    val shishaColor = colors["shisha"]?.let { Color(it.first, it.second, it.third) } ?: Color(200, 230, 255)
    drawRect(color = shishaColor, topLeft = Offset(w * 0.25f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.15f))

    // G'ildiraklar
    val gildirakColor = colors["g_ildirak1"]?.let { Color(it.first, it.second, it.third) } ?: Color.DarkGray
    drawCircle(color = gildirakColor, radius = 20.dp.toPx(), center = Offset(w * 0.25f, h * 0.62f))
    drawCircle(color = Color.Black, radius = 20.dp.toPx(), center = Offset(w * 0.25f, h * 0.62f), style = Stroke(width = 2.dp.toPx()))
    drawCircle(color = gildirakColor, radius = 20.dp.toPx(), center = Offset(w * 0.75f, h * 0.62f))
    drawCircle(color = Color.Black, radius = 20.dp.toPx(), center = Offset(w * 0.75f, h * 0.62f), style = Stroke(width = 2.dp.toPx()))

    // Bamper
    val bamperColor = colors["bamper"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = bamperColor, topLeft = Offset(w * 0.05f, h * 0.55f), size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.1f))
    drawRect(color = bamperColor, topLeft = Offset(w * 0.87f, h * 0.55f), size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.1f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAnimal(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Tan'a
    val tanaColor = colors["tan_a"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawOval(color = tanaColor, topLeft = Offset(w * 0.3f, h * 0.3f), size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.4f))

    // Bosh
    val boshColor = colors["bosh"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = boshColor, radius = 35.dp.toPx(), center = Offset(w * 0.7f, h * 0.3f))

    // Quloq
    val quloqColor = colors["quloq"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawOval(color = quloqColor, topLeft = Offset(w * 0.65f, h * 0.08f), size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.12f))

    // Ko'z
    val kozColor = colors["ko_z"]?.let { Color(it.first, it.second, it.third) } ?: Color.White
    drawCircle(color = kozColor, radius = 8.dp.toPx(), center = Offset(w * 0.75f, h * 0.28f))
    drawCircle(color = Color.Black, radius = 4.dp.toPx(), center = Offset(w * 0.75f, h * 0.28f))

    // Dum
    val dumColor = colors["dum"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawOval(color = dumColor, topLeft = Offset(w * 0.1f, h * 0.45f), size = androidx.compose.ui.geometry.Size(w * 0.2f, h * 0.1f))

    // Bakenbard
    val bakenbardColor = colors["bakenbard"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawOval(color = bakenbardColor, topLeft = Offset(w * 0.82f, h * 0.32f), size = androidx.compose.ui.geometry.Size(w * 0.06f, h * 0.08f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFlower(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Idish
    val idishColor = colors["idish"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawRect(color = idishColor, topLeft = Offset(w * 0.35f, h * 0.65f), size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.2f))

    // ShoX
    val shoxColor = colors["shox"]?.let { Color(it.first, it.second, it.third) } ?: Color(50, 150, 50)
    drawRect(color = shoxColor, topLeft = Offset(w * 0.48f, h * 0.4f), size = androidx.compose.ui.geometry.Size(w * 0.04f, h * 0.25f))

    // Gullar
    val gul1Color = colors["gul1"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = gul1Color, radius = 25.dp.toPx(), center = Offset(w * 0.5f, h * 0.25f))
    drawCircle(color = Color.Yellow, radius = 8.dp.toPx(), center = Offset(w * 0.5f, h * 0.25f))

    val gul2Color = colors["gul2"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = gul2Color, radius = 20.dp.toPx(), center = Offset(w * 0.3f, h * 0.35f))

    val gul3Color = colors["gul3"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = gul3Color, radius = 20.dp.toPx(), center = Offset(w * 0.7f, h * 0.35f))

    // Yaproqlar
    val yaprak1Color = colors["yaproq1"]?.let { Color(it.first, it.second, it.third) } ?: Color(100, 180, 100)
    drawOval(color = yaprak1Color, topLeft = Offset(w * 0.2f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w * 0.12f, h * 0.08f))

    val yaprak2Color = colors["yaproq2"]?.let { Color(it.first, it.second, it.third) } ?: Color(100, 180, 100)
    drawOval(color = yaprak2Color, topLeft = Offset(w * 0.68f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w * 0.12f, h * 0.08f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCity(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Osm'ona
    val osmonColor = colors["osm_ona"]?.let { Color(it.first, it.second, it.third) } ?: Color(50, 50, 100)
    drawRect(color = osmonColor, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(w, h))

    // Binolar
    val bino1Color = colors["bino1"]?.let { Color(it.first, it.second, it.third) } ?: Color.Gray
    drawRect(color = bino1Color, topLeft = Offset(w * 0.05f, h * 0.3f), size = androidx.compose.ui.geometry.Size(w * 0.2f, h * 0.5f))

    val bino2Color = colors["bino2"]?.let { Color(it.first, it.second, it.third) } ?: Color.DarkGray
    drawRect(color = bino2Color, topLeft = Offset(w * 0.4f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.25f, h * 0.6f))

    val bino3Color = colors["bino3"]?.let { Color(it.first, it.second, it.third) } ?: Color.Gray
    drawRect(color = bino3Color, topLeft = Offset(w * 0.75f, h * 0.35f), size = androidx.compose.ui.geometry.Size(w * 0.2f, h * 0.45f))

    // Yorug'lik
    val yoruglikColor = colors["yorug_lik"]?.let { Color(it.first, it.second, it.third) } ?: Color.Yellow
    drawCircle(color = yoruglikColor, radius = 5.dp.toPx(), center = Offset(w * 0.1f, h * 0.35f))
    drawCircle(color = yoruglikColor, radius = 5.dp.toPx(), center = Offset(w * 0.15f, h * 0.45f))
    drawCircle(color = yoruglikColor, radius = 5.dp.toPx(), center = Offset(w * 0.5f, h * 0.25f))
    drawCircle(color = yoruglikColor, radius = 5.dp.toPx(), center = Offset(w * 0.55f, h * 0.35f))

    // Daraxt
    val daraxtColor = colors["daraxt"]?.let { Color(it.first, it.second, it.third) } ?: Color(50, 150, 50)
    drawCircle(color = daraxtColor, radius = 25.dp.toPx(), center = Offset(w * 0.9f, h * 0.6f))
    drawRect(color = Color(139, 69, 19), topLeft = Offset(w * 0.88f, h * 0.65f), size = androidx.compose.ui.geometry.Size(w * 0.04f, h * 0.15f))

    // Ko'cha
    val kochаColor = colors["ko_cha"]?.let { Color(it.first, it.second, it.third) } ?: Color(60, 60, 60)
    drawRect(color = kochаColor, topLeft = Offset(0f, h * 0.85f), size = androidx.compose.ui.geometry.Size(w, h * 0.15f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSea(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Osmon
    val osmonColor = colors["osmon"]?.let { Color(it.first, it.second, it.third) } ?: Color(100, 150, 200)
    drawRect(color = osmonColor, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(w, h * 0.5f))

    // Quyosh
    val quyoshColor = colors["quyosh_s"]?.let { Color(it.first, it.second, it.third) } ?: Color.Yellow
    drawCircle(color = quyoshColor, radius = 30.dp.toPx(), center = Offset(w * 0.8f, h * 0.15f))

    // Bulut
    val bulutColor = colors["bulut_s"]?.let { Color(it.first, it.second, it.third) } ?: Color.White
    drawCircle(color = bulutColor, radius = 20.dp.toPx(), center = Offset(w * 0.3f, h * 0.15f))
    drawCircle(color = bulutColor, radius = 25.dp.toPx(), center = Offset(w * 0.4f, h * 0.12f))

    // Suv
    val suvColor = colors["suv"]?.let { Color(it.first, it.second, it.third) } ?: Color(30, 100, 150)
    drawRect(color = suvColor, topLeft = Offset(0f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w, h * 0.35f))

    // Qirg'oq
    val qirgoqColor = colors["qirgoq"]?.let { Color(it.first, it.second, it.third) } ?: Color(240, 220, 180)
    drawRect(color = qirgoqColor, topLeft = Offset(0f, h * 0.75f), size = androidx.compose.ui.geometry.Size(w, h * 0.1f))

    // Kum
    val qumColor = colors["qum"]?.let { Color(it.first, it.second, it.third) } ?: Color(240, 220, 150)
    drawRect(color = qumColor, topLeft = Offset(0f, h * 0.85f), size = androidx.compose.ui.geometry.Size(w, h * 0.15f))

    // Kema
    val kemаColor = colors["kema"]?.let { Color(it.first, it.second, it.third) } ?: Color(139, 69, 19)
    drawRect(color = kemаColor, topLeft = Offset(w * 0.4f, h * 0.45f), size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.08f))
    drawRect(color = Color(200, 180, 150), topLeft = Offset(w * 0.7f, h * 0.3f), size = androidx.compose.ui.geometry.Size(w * 0.02f, h * 0.15f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFood(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Pitsa
    val pizzaColor = colors["pizza"]?.let { Color(it.first, it.second, it.third) } ?: Color(255, 200, 100)
    drawCircle(color = pizzaColor, radius = 50.dp.toPx(), center = Offset(w * 0.5f, h * 0.35f))

    // Olma
    val olmaColor = colors["olma"]?.let { Color(it.first, it.second, it.third) } ?: Color.Red
    drawCircle(color = olmaColor, radius = 20.dp.toPx(), center = Offset(w * 0.2f, h * 0.7f))

    // Banan
    val bananColor = colors["banan"]?.let { Color(it.first, it.second, it.third) } ?: Color.Yellow
    drawOval(color = bananColor, topLeft = Offset(w * 0.6f, h * 0.65f), size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.08f))

    // Apelsin
    val apelsinColor = colors["apelsin"]?.let { Color(it.first, it.second, it.third) } ?: Color(255, 150, 50)
    drawCircle(color = apelsinColor, radius = 20.dp.toPx(), center = Offset(w * 0.8f, h * 0.7f))

    // Piyola
    val piyolaColor = colors["piyola"]?.let { Color(it.first, it.second, it.third) } ?: Color.White
    drawRect(color = piyolaColor, topLeft = Offset(w * 0.35f, h * 0.7f), size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.15f))

    // Usti
    val ustiColor = colors["usti"]?.let { Color(it.first, it.second, it.third) } ?: Color(139, 69, 19)
    drawRect(color = ustiColor, topLeft = Offset(w * 0.35f, h * 0.68f), size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.03f))

    // Tort
    val tortColor = colors["tort"]?.let { Color(it.first, it.second, it.third) } ?: Color(255, 200, 220)
    drawRect(color = tortColor, topLeft = Offset(w * 0.05f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w * 0.2f, h * 0.15f))
    drawRect(color = Color.White, topLeft = Offset(w * 0.05f, h * 0.45f), size = androidx.compose.ui.geometry.Size(w * 0.2f, h * 0.06f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSpace(w: Float, h: Float, colors: Map<String, Triple<Int, Int, Int>>) {
    // Osmon
    val osmonColor = colors["osmon_s"]?.let { Color(it.first, it.second, it.third) } ?: Color(10, 10, 40)
    drawRect(color = osmonColor, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(w, h))

    // Oy
    val oyColor = colors["oy"]?.let { Color(it.first, it.second, it.third) } ?: Color.LightGray
    drawCircle(color = oyColor, radius = 40.dp.toPx(), center = Offset(w * 0.2f, h * 0.25f))

    // Yulduzlar
    val yulduz1Color = colors["yulduz1"]?.let { Color(it.first, it.second, it.third) } ?: Color.White
    drawCircle(color = yulduz1Color, radius = 3.dp.toPx(), center = Offset(w * 0.5f, h * 0.15f))
    drawCircle(color = yulduz1Color, radius = 3.dp.toPx(), center = Offset(w * 0.7f, h * 0.3f))
    drawCircle(color = yulduz1Color, radius = 3.dp.toPx(), center = Offset(w * 0.4f, h * 0.4f))
    drawCircle(color = yulduz1Color, radius = 3.dp.toPx(), center = Offset(w * 0.85f, h * 0.5f))

    val yulduz2Color = colors["yulduz2"]?.let { Color(it.first, it.second, it.third) } ?: Color.Yellow
    drawCircle(color = yulduz2Color, radius = 5.dp.toPx(), center = Offset(w * 0.6f, h * 0.2f))

    // Sayyora
    val sayyoraColor = colors["sayyora"]?.let { Color(it.first, it.second, it.third) } ?: Color(200, 100, 50)
    drawCircle(color = sayyoraColor, radius = 30.dp.toPx(), center = Offset(w * 0.7f, h * 0.6f))

    // Raketa
    val raketaColor = colors["raketa"]?.let { Color(it.first, it.second, it.third) } ?: Color.White
    drawRect(color = raketaColor, topLeft = Offset(w * 0.3f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.25f))
    drawRect(color = Color.Red, topLeft = Offset(w * 0.3f, h * 0.72f), size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.05f))

    // Kometa
    val kometaColor = colors["kometa"]?.let { Color(it.first, it.second, it.third) } ?: Color.Cyan
    drawCircle(color = kometaColor, radius = 8.dp.toPx(), center = Offset(w * 0.15f, h * 0.6f))
    drawRect(color = kometaColor.copy(alpha = 0.5f), topLeft = Offset(0f, h * 0.59f), size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.02f))
}

@Composable
fun ColorPickerDialog(
    onDismiss: () -> Unit,
    onColorSelected: (Triple<Int, Int, Int>) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rang tanlang") },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ColorOptions.colors) { colorOption ->
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(colorOption.rgb.first, colorOption.rgb.second, colorOption.rgb.third))
                            .border(2.dp, Color.Gray, CircleShape)
                            .clickable { onColorSelected(colorOption.rgb) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}
