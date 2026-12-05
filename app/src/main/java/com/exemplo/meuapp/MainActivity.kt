package com.exemplo.meuapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.exemplo.meuapp.data.ArenaStore
import com.exemplo.meuapp.ui.AccountScreen
import com.exemplo.meuapp.ui.AdminChannelEditorScreen
import com.exemplo.meuapp.ui.AdminEventEditorScreen
import com.exemplo.meuapp.ui.AdminScreen
import com.exemplo.meuapp.ui.CategoryScreen
import com.exemplo.meuapp.ui.ChannelScreen
import com.exemplo.meuapp.ui.ChannelsScreen
import com.exemplo.meuapp.ui.EventDetailScreen
import com.exemplo.meuapp.ui.FavoritesScreen
import com.exemplo.meuapp.ui.HomeScreen
import com.exemplo.meuapp.ui.IptvScreen
import com.exemplo.meuapp.ui.LiveScreen
import com.exemplo.meuapp.ui.SportsScreen
import com.exemplo.meuapp.ui.theme.ArenaBlack
import com.exemplo.meuapp.ui.theme.ArenaGrey
import com.exemplo.meuapp.ui.theme.ArenaPurple
import com.exemplo.meuapp.ui.theme.ArenaWhite
import com.exemplo.meuapp.ui.theme.MeuAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MeuAppTheme {
                ArenaApp()
            }
        }
    }
}

private data class BottomItem(val route: String, val label: String, val icon: String)

private val BOTTOM_ITEMS = listOf(
    BottomItem("inicio", "Início", "🏠"),
    BottomItem("esportes", "Esportes", "⚽"),
    BottomItem("aovivo", "Ao vivo", "📺"),
    BottomItem("canais", "Canais", "📡"),
    BottomItem("favoritos", "Favoritos", "❤️"),
    BottomItem("conta", "Minha conta", "👤")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArenaApp() {
    val context = LocalContext.current
    val store = remember { ArenaStore(context.applicationContext) }
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "inicio"
    val currentTab = BOTTOM_ITEMS.indexOfFirst { it.route == currentRoute }.takeIf { it >= 0 } ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.arena_logo),
                            contentDescription = "ARENA+",
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("ARENA+", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ArenaBlack)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = ArenaBlack) {
                BOTTOM_ITEMS.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = currentTab == index,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        },
                        icon = { Text(item.icon, fontSize = 20.sp) },
                        label = { Text(item.label, fontSize = 10.sp, color = ArenaWhite) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ArenaWhite,
                            selectedTextColor = ArenaPurple,
                            unselectedIconColor = ArenaGrey,
                            unselectedTextColor = ArenaGrey,
                            indicatorColor = ArenaPurple
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            composable("inicio") { HomeScreen(store, navController) }
            composable("esportes") { SportsScreen(store, navController) }
            composable("aovivo") { LiveScreen(store, navController) }
            composable("canais") { ChannelsScreen(store, navController) }
            composable("favoritos") { FavoritesScreen(store, navController) }
            composable("conta") { AccountScreen(store, navController) }
            composable("evento/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                EventDetailScreen(store, id, navController)
            }
            composable("categoria/{index}") { backStackEntry ->
                val index = backStackEntry.arguments?.getString("index")?.toIntOrNull() ?: 0
                CategoryScreen(store, index, navController)
            }
            composable("canal/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                ChannelScreen(store, id, navController)
            }
            composable("iptv") { IptvScreen(store, navController) }
            composable("admin") { AdminScreen(store, navController) }
            composable("admin_evento/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: "novo"
                AdminEventEditorScreen(store, id, navController)
            }
            composable("admin_canal/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: "novo"
                AdminChannelEditorScreen(store, id, navController)
            }
        }
    }
}

// Mantido para compatibilidade com o nome usado na versão anterior.
@Composable
fun App() {
    ArenaApp()
}
