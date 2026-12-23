package com.alhaqli.noorramadan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alhaqli.noorramadan.data.model.AppThemeMode
import com.alhaqli.noorramadan.ui.screens.AboutScreen
import com.alhaqli.noorramadan.ui.screens.AdhkarListScreen
import com.alhaqli.noorramadan.ui.screens.AdhkarReaderScreen
import com.alhaqli.noorramadan.ui.screens.HomeScreen
import com.alhaqli.noorramadan.ui.screens.PrayerTimesScreen
import com.alhaqli.noorramadan.ui.screens.QuranIndexScreen
import com.alhaqli.noorramadan.ui.screens.QuranReaderScreen
import com.alhaqli.noorramadan.ui.screens.RamadanToolsScreen
import com.alhaqli.noorramadan.ui.screens.TasbihScreen
import com.alhaqli.noorramadan.ui.theme.NoorRamadanTheme
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val appTheme by viewModel.appTheme.collectAsState()
            NoorRamadanTheme(darkTheme = appTheme == AppThemeMode.DARK) {
                NoorRamadanRoot(viewModel)
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun NoorRamadanRoot(vm: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"

    val bottomItems = listOf(
        BottomNavItem("home", "الرئيسية", Icons.Rounded.Home),
        BottomNavItem("quran", "القرآن", Icons.Rounded.MenuBook),
        BottomNavItem("adhkar", "الأذكار", Icons.Rounded.AutoAwesome),
        BottomNavItem("tasbih", "المسبحة", Icons.Rounded.Fingerprint),
        BottomNavItem("prayer?tab=0", "المواقيت", Icons.Rounded.AccessTime)
    )

    val showBottomBar = currentRoute in setOf("home", "quran", "adhkar", "tasbih", "prayer?tab={tab}")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomItems.forEach { item ->
                        val baseRoute = item.route.substringBefore("?")
                        val selected = currentRoute.startsWith(baseRoute)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = {
                                Text(
                                    item.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    vm = vm,
                    onOpenQuran = { navController.navigate("quran") },
                    onContinueQuran = { s, a -> navController.navigate("quran_reader/$s/$a") },
                    onOpenAdhkarCategory = { id -> navController.navigate("adhkar_reader/$id") },
                    onOpenAllAdhkar = { navController.navigate("adhkar") },
                    onOpenTasbih = { navController.navigate("tasbih") },
                    onOpenPrayer = { tab -> navController.navigate("prayer?tab=$tab") },
                    onOpenTools = { tab -> navController.navigate("tools?tab=$tab") },
                    onOpenAbout = { navController.navigate("about") }
                )
            }

            composable("quran") {
                QuranIndexScreen(
                    vm = vm,
                    onOpenSurah = { s, a -> navController.navigate("quran_reader/$s/$a") },
                    onOpenKhatmDua = { navController.navigate("adhkar_reader/ramadan_duas") }
                )
            }

            composable(
                route = "quran_reader/{surah}/{ayah}",
                arguments = listOf(
                    navArgument("surah") { type = NavType.IntType },
                    navArgument("ayah") { type = NavType.IntType }
                )
            ) { entry ->
                val surahNum = entry.arguments?.getInt("surah") ?: 1
                val ayahNum = entry.arguments?.getInt("ayah") ?: 1
                QuranReaderScreen(
                    vm = vm,
                    surahNumber = surahNum,
                    initialAyah = ayahNum,
                    onNavigateSurah = { nextSurah ->
                        navController.navigate("quran_reader/$nextSurah/1") {
                            popUpTo("quran_reader/{surah}/{ayah}") { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("adhkar") {
                AdhkarListScreen(
                    vm = vm,
                    onOpenCategory = { id -> navController.navigate("adhkar_reader/$id") }
                )
            }

            composable(
                route = "adhkar_reader/{catId}",
                arguments = listOf(navArgument("catId") { type = NavType.StringType })
            ) { entry ->
                val catId = entry.arguments?.getString("catId") ?: "morning"
                AdhkarReaderScreen(
                    vm = vm,
                    catId = catId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("tasbih") {
                TasbihScreen(vm = vm)
            }

            composable(
                route = "prayer?tab={tab}",
                arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
            ) { entry ->
                val tab = entry.arguments?.getInt("tab") ?: 0
                PrayerTimesScreen(vm = vm, initialTab = tab)
            }

            composable(
                route = "tools?tab={tab}",
                arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
            ) { entry ->
                val tab = entry.arguments?.getInt("tab") ?: 0
                RamadanToolsScreen(
                    vm = vm,
                    initialTab = tab,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("about") {
                AboutScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
