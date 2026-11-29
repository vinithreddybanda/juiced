package com.vinithreddybanda.juiced

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Destination(val label: String, val icon: ImageVector)
private val destinations = listOf(
    Destination("Home", Icons.Rounded.Home),
    Destination("Library", Icons.Rounded.LibraryMusic),
    Destination("Search", Icons.Rounded.Search),
    Destination("Charts", Icons.Rounded.BarChart),
    Destination("Account", Icons.Rounded.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    palette: AccentPalette,
    onPaletteSelected: (AccentPalette) -> Unit,
    darkMode: Boolean,
    onDarkModeChanged: (Boolean) -> Unit
) {
    var showAppearance by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Box(Modifier.fillMaxSize().background(colors.background)) {
        BackgroundGlow(palette)
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 22.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("juiced", fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.4).sp)
                    Text("LISTEN WITHOUT LIMITS", fontSize = 9.sp, letterSpacing = 2.2.sp, color = colors.onSurfaceVariant)
                }
                Surface(
                    onClick = { showAppearance = true },
                    shape = CircleShape,
                    color = colors.surface.copy(alpha = if (darkMode) .62f else .82f),
                    border = BorderStroke(1.dp, colors.outline.copy(alpha = .45f))
                ) {
                    Icon(Icons.Rounded.Tune, "Appearance", Modifier.padding(12.dp), tint = colors.onSurface)
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                        androidx.compose.animation.slideInHorizontally(
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            initialOffsetX = { it / 18 }
                        )).togetherWith(
                        fadeOut() + androidx.compose.animation.slideOutHorizontally(
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            targetOffsetX = { -it / 24 }
                        )
                    )
                },
                label = "destination"
            ) { tab ->
                when (tab) {
                    0 -> HomePage(palette)
                    1 -> EmptyPage("Your library", "Your saved music will live here.", Icons.Rounded.LibraryMusic)
                    2 -> SearchPage()
                    3 -> EmptyPage("Your listening story", "Your charts will take shape as you listen.", Icons.Rounded.Insights)
                    else -> AccountPage(darkMode, onDarkModeChanged, palette, onPaletteSelected)
                }
            }

            Spacer(Modifier.weight(1f))
            GlassDock(selectedTab, onTabSelected, palette)
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showAppearance) {
        ModalBottomSheet(
            onDismissRequest = { showAppearance = false },
            containerColor = colors.surface.copy(alpha = .96f),
            tonalElevation = 0.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
                Text("Appearance", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Text("COLOUR", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, letterSpacing = 1.8.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccentPalette.entries.forEach { option ->
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                                .border(1.dp, if (palette == option) option.accent else colors.outline, RoundedCornerShape(18.dp))
                                .clickable { onPaletteSelected(option) }.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(Modifier.size(30.dp).clip(CircleShape).background(option.accent))
                            Spacer(Modifier.height(8.dp))
                            Text(option.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("MODE", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, letterSpacing = 1.8.sp)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(selected = darkMode, onClick = { onDarkModeChanged(true) }, label = { Text("Dark") }, leadingIcon = { Icon(Icons.Rounded.DarkMode, null) })
                    FilterChip(selected = !darkMode, onClick = { onDarkModeChanged(false) }, label = { Text("Light") }, leadingIcon = { Icon(Icons.Rounded.LightMode, null) })
                }
            }
        }
    }
}

@Composable
private fun BackgroundGlow(palette: AccentPalette) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 100.dp, y = (-80).dp).size(280.dp)
                .background(Brush.radialGradient(listOf(palette.accent.copy(alpha = .13f), Color.Transparent)), CircleShape)
        )
        Box(
            Modifier.align(Alignment.BottomStart).offset(x = (-130).dp, y = 120.dp).size(300.dp)
                .background(Brush.radialGradient(listOf(palette.soft.copy(alpha = .12f), Color.Transparent)), CircleShape)
        )
    }
}

@Composable
private fun HomePage(palette: AccentPalette) {
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(24.dp))
        Text("A little more", fontSize = 37.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.8).sp)
        Text("you in every note.", fontSize = 37.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold, color = palette.accent, letterSpacing = (-1.8).sp)
        Spacer(Modifier.height(16.dp))
        Text("Your music. Your mood. Your own frequency.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(38.dp))
        Box(
            Modifier.fillMaxWidth().height(210.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.linearGradient(
                        listOf(palette.soft.copy(alpha = .72f), palette.accent.copy(alpha = .26f), MaterialTheme.colorScheme.surface.copy(alpha = .7f))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = .13f), RoundedCornerShape(30.dp))
        ) {
            Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.GraphicEq, null, Modifier.size(34.dp), tint = palette.accent)
                Spacer(Modifier.height(12.dp))
                Text("Your next favourite starts here.", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text("Connect a music source when you're ready.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(26.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Made for the moments", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            Text("JUICED", color = palette.accent, letterSpacing = 1.5.sp, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(12.dp))
        Text("No feed to catch up on. No noise to scroll through. Just a space for your sound.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
    }
}

@Composable
private fun EmptyPage(title: String, subtitle: String, icon: ImageVector) {
    Column(Modifier.fillMaxWidth().padding(top = 58.dp), horizontalAlignment = Alignment.Start) {
        Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
        Spacer(Modifier.height(12.dp))
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(52.dp))
        Box(
            Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = .58f))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .35f), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, null, Modifier.size(34.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                Text("Nothing here yet", fontWeight = FontWeight.SemiBold)
                Text("It'll appear when you add your music.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun SearchPage() {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(top = 28.dp)) {
        Text("Find your", fontSize = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.5).sp)
        Text("frequency.", fontSize = 36.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, letterSpacing = (-1.5).sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Tracks, artists, albums...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Clear") } },
            shape = RoundedCornerShape(20.dp),
            singleLine = true
        )
        Spacer(Modifier.height(24.dp))
        Text(if (query.isBlank()) "Search is ready when you are." else "No sources connected yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AccountPage(
    darkMode: Boolean,
    onDarkModeChanged: (Boolean) -> Unit,
    palette: AccentPalette,
    onPaletteSelected: (AccentPalette) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(top = 28.dp)) {
        Text("Your space", fontSize = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.5).sp)
        Text("Make it feel like yours.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        Text("APPEARANCE", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.8.sp)
        Spacer(Modifier.height(12.dp))
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface.copy(alpha = .7f), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .35f))) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Dark appearance", Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Switch(checked = darkMode, onCheckedChange = onDarkModeChanged)
                }
                Spacer(Modifier.height(16.dp))
                Text("COLOUR THEME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccentPalette.entries.forEach { option ->
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                                .border(1.dp, if (palette == option) option.accent else MaterialTheme.colorScheme.outline.copy(alpha = .4f), RoundedCornerShape(16.dp))
                                .clickable { onPaletteSelected(option) }.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(Modifier.size(25.dp).clip(CircleShape).background(option.accent))
                            Spacer(Modifier.height(6.dp))
                            Text(option.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("JUICED", color = palette.accent, letterSpacing = 2.sp, style = MaterialTheme.typography.labelSmall)
        Text("A quieter place for louder feelings.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun GlassDock(selectedTab: Int, onTabSelected: (Int) -> Unit, palette: AccentPalette) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(colors.surface.copy(alpha = .92f), colors.surfaceVariant.copy(alpha = .76f))
                )
            )
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .25f), colors.outline.copy(alpha = .32f))), RoundedCornerShape(28.dp))
            .padding(horizontal = 5.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        destinations.forEachIndexed { index, destination ->
            val selected = selectedTab == index
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).clickable { onTabSelected(index) }
                    .background(if (selected) palette.accent.copy(alpha = .16f) else Color.Transparent)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(destination.icon, contentDescription = destination.label, tint = if (selected) palette.accent else colors.onSurfaceVariant, modifier = Modifier.size(21.dp))
                Spacer(Modifier.height(3.dp))
                Text(destination.label, fontSize = 9.sp, color = if (selected) palette.accent else colors.onSurfaceVariant, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}
