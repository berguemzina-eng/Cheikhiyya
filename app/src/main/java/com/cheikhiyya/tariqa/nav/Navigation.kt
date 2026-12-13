package com.cheikhiyya.tariqa.nav

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.cheikhiyya.tariqa.ui.screens.DrawerContent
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
import kotlinx.coroutines.launch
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

@Composable
fun RootNavigation() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController: NavHostController = rememberNavController()
    val back: () -> Unit = { navController.popBackStack() }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(onNavigate = { destination ->
                scope.launch { drawerState.close() }
                navController.go(destination)
            })
        },
    ) {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onNavigate = { destination -> navController.go(destination) },
                )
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
