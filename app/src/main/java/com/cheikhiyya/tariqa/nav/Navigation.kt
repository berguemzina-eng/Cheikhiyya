package com.cheikhiyya.tariqa.nav

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import com.cheikhiyya.tariqa.settings.AppSettings
import com.cheikhiyya.tariqa.ui.screens.ClassicHomeScreen
import com.cheikhiyya.tariqa.ui.screens.DrawerContent
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import com.cheikhiyya.tariqa.ui.screens.AwradScreen
import com.cheikhiyya.tariqa.ui.screens.CalendarScreen
import com.cheikhiyya.tariqa.ui.screens.ZawiyaMapScreen
import com.cheikhiyya.tariqa.ui.screens.LibraryScreen
import com.cheikhiyya.tariqa.ui.theme.EmeraldDeep
import com.cheikhiyya.tariqa.ui.theme.EmeraldNight
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.GoldLight
import com.cheikhiyya.tariqa.ui.theme.TextMuted
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cheikhiyya.tariqa.data.MUSEUM_KOTOB
import com.cheikhiyya.tariqa.data.MUSEUM_RASAIL
import com.cheikhiyya.tariqa.data.findArticle
import com.cheikhiyya.tariqa.ui.screens.ArticleScreen
import com.cheikhiyya.tariqa.ui.screens.GalleryScreen
import com.cheikhiyya.tariqa.ui.screens.HadraScreen
import com.cheikhiyya.tariqa.ui.screens.HizbAlFalahScreen
import com.cheikhiyya.tariqa.ui.screens.HomeScreen
import com.cheikhiyya.tariqa.ui.screens.MuseumScreen
import com.cheikhiyya.tariqa.ui.screens.PendingScreen
import com.cheikhiyya.tariqa.ui.screens.SearchScreen
import com.cheikhiyya.tariqa.ui.screens.SettingsScreen
import com.cheikhiyya.tariqa.ui.screens.Silsila2Screen
import com.cheikhiyya.tariqa.ui.screens.SilsilaChooserScreen
import com.cheikhiyya.tariqa.ui.screens.SilsilaScreen
import com.cheikhiyya.tariqa.ui.screens.TasbihScreen
import com.cheikhiyya.tariqa.ui.screens.TassawofScreen
import com.cheikhiyya.tariqa.ui.screens.YaqoutaScreen
import com.cheikhiyya.tariqa.ui.screens.galleryImages
import java.net.URLDecoder
import java.net.URLEncoder

private fun encodeRoute(id: String): String =
    URLEncoder.encode(id, "UTF-8")

private fun decodeRoute(id: String): String =
    URLDecoder.decode(id, "UTF-8")

/**
 * الشاشات الخاصة (ليست مقالات نصية). أي وجهة أخرى تُفتح كمقال.
 * عند إضافة شاشة جديدة: أضف اسمها هنا مرة واحدة فقط، ثم سجّلها في NavHost.
 */
private val NATIVE_ROUTES = setOf(
    "home",
    "hizb_al_falah",
    "hadra",
    "yaqouta",
    "tasbih",
    "silsila_chooser",
    "silsila",
    "silsila2",
    "tassawof",
    "museum_kotob",
    "museum_rasail",
    "gallery_cheikhs",
    "gallery_zaouia",
    "search",
    "settings",
    "awrad",
    "library",
    "calendar",
    "zawiya_map",
)

/** ينتقل إلى أي وجهة: شاشة خاصة، أو "yaqouta?verse=N"، أو مقال. */
private fun NavHostController.go(destination: String) {
    val base = destination.substringBefore('?')
    if (base in NATIVE_ROUTES) {
        navigate(destination) { launchSingleTop = true }
    } else {
        navigate("article/${encodeRoute(destination)}")
    }
}

/** تبويبات الشريط السفلي. */
private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val BOTTOM_TABS = listOf(
    BottomTab("home", "الرئيسية", Icons.Filled.Home),
    BottomTab("awrad", "الأوراد", Icons.Filled.DonutLarge),
    BottomTab("library", "المكتبة", Icons.Filled.LocalLibrary),
    BottomTab("search", "البحث", Icons.Filled.Search),
)

@Composable
fun RootNavigation() {
    val navController: NavHostController = rememberNavController()
    val back: () -> Unit = { navController.popBackStack() }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val classic = AppSettings.classicDesign
    // الشريط السفلي في التصميمين، والقائمة الجانبية تبقى أيضا في الكلاسيكي
    val showBottomBar = BOTTOM_TABS.any { it.route == currentRoute }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // القائمة الجانبية تعمل في التصميم الكلاسيكي فقط
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = classic,
        drawerContent = {
            if (classic) {
                DrawerContent(onNavigate = { destination ->
                    scope.launch { drawerState.close() }
                    navController.go(destination)
                })
            }
        },
    ) {
    Scaffold(
        containerColor = com.cheikhiyya.tariqa.ui.theme.Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = com.cheikhiyya.tariqa.ui.theme.BarBg, tonalElevation = 0.dp) {
                    BOTTOM_TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldLight,
                                selectedTextColor = GoldLight,
                                indicatorColor = Gold.copy(alpha = 0.16f),
                                unselectedIconColor = if (classic) com.cheikhiyya.tariqa.ui.theme.CreamFixed.copy(alpha = 0.7f) else TextMuted,
                                unselectedTextColor = if (classic) com.cheikhiyya.tariqa.ui.theme.CreamFixed.copy(alpha = 0.7f) else TextMuted,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding),
            // انتقال ناعم بين الشاشات: ظهور تدريجي مع تكبير خفيف
            enterTransition = {
                androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(260)) +
                    androidx.compose.animation.scaleIn(androidx.compose.animation.core.tween(260), initialScale = 0.96f)
            },
            exitTransition = { androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(180)) },
            popEnterTransition = { androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220)) },
            popExitTransition = {
                androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200)) +
                    androidx.compose.animation.scaleOut(androidx.compose.animation.core.tween(200), targetScale = 0.96f)
            },
        ) {
            composable("home") {
                if (classic) {
                    ClassicHomeScreen(
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNavigate = { destination -> navController.go(destination) },
                    )
                } else {
                    HomeScreen(onNavigate = { destination -> navController.go(destination) })
                }
            }

            composable("awrad") {
                AwradScreen(onNavigate = { destination -> navController.go(destination) })
            }

            composable("library") {
                LibraryScreen(onNavigate = { destination -> navController.go(destination) })
            }

            composable("search") {
                SearchScreen(onBack = back, onOpen = { destination -> navController.go(destination) })
            }

            composable("settings") {
                SettingsScreen(onBack = back)
            }

            // المتحف: إذا أُضيفت الصور (gallery_kotob_1 ...) يظهر معرض الصور،
            // وإلا تظهر قائمة العناوين كما كانت.
            composable("museum_kotob") {
                val context = LocalContext.current
                val hasImages = remember { galleryImages(context, "kotob").isNotEmpty() }
                if (hasImages) {
                    GalleryScreen(title = "كتب", galleryKey = "kotob", onBack = back)
                } else {
                    MuseumScreen(title = "كتب", items = MUSEUM_KOTOB, onBack = back)
                }
            }

            composable("museum_rasail") {
                val context = LocalContext.current
                val hasImages = remember { galleryImages(context, "rasail").isNotEmpty() }
                if (hasImages) {
                    GalleryScreen(title = "رسائل", galleryKey = "rasail", onBack = back)
                } else {
                    MuseumScreen(title = "رسائل", items = MUSEUM_RASAIL, onBack = back)
                }
            }

            composable("gallery_cheikhs") {
                GalleryScreen(title = "صور شيوخ الطريقة", galleryKey = "cheikhs", onBack = back)
            }

            composable("gallery_zaouia") {
                GalleryScreen(title = "صور زوايا الطريقة", galleryKey = "zaouia", onBack = back)
            }

            composable("calendar") {
                CalendarScreen(onBack = back, onOpen = { destination -> navController.go(destination) })
            }

            composable("zawiya_map") {
                ZawiyaMapScreen(onBack = back, onOpen = { destination -> navController.go(destination) })
            }

            composable("tassawof") {
                TassawofScreen(onBack = back)
            }

            composable("hizb_al_falah") {
                HizbAlFalahScreen(onBack = back)
            }

            composable("hadra") {
                HadraScreen(onBack = back)
            }

            composable(
                route = "yaqouta?verse={verse}",
                arguments = listOf(navArgument("verse") { type = NavType.IntType; defaultValue = -1 }),
            ) { entry ->
                YaqoutaScreen(onBack = back, initialVerse = entry.arguments?.getInt("verse") ?: -1)
            }

            composable("tasbih") {
                TasbihScreen(onBack = back)
            }

            composable("silsila_chooser") {
                SilsilaChooserScreen(
                    onBack = back,
                    onChoose = { choice -> navController.navigate(choice) },
                )
            }

            composable("silsila") {
                SilsilaScreen(onBack = back)
            }

            composable("silsila2") {
                Silsila2Screen(onBack = back)
            }

            // أي مسار آخر: إن كان مقالا حقيقيا نعرضه، وإن بدأ بـ "pending:"
            // نعرض شاشة "سيضاف قريبا".
            composable("article/{articleId}") { backStackEntry ->
                val raw = backStackEntry.arguments?.getString("articleId").orEmpty()
                val id = decodeRoute(raw)
                if (id.startsWith("pending:")) {
                    PendingScreen(title = id.removePrefix("pending:"), onBack = back)
                } else {
                    val article = findArticle(id)
                    if (article != null) {
                        ArticleScreen(article = article, onBack = back, onOpen = { destination -> navController.go(destination) })
                    } else {
                        PendingScreen(title = id, onBack = back)
                    }
                }
            }
        }
    }
}
}
