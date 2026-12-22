package com.maibaoo.talk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maibaoo.talk.data.AppTab
import com.maibaoo.talk.ui.MainViewModel
import com.maibaoo.talk.ui.screens.*
import com.maibaoo.talk.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaibaooTalkTheme {
                MaibaooApp()
            }
        }
    }
}

@Composable
fun MaibaooApp(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaibaooCream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                val items = listOf(
                    Triple(AppTab.TRANSLATE, Icons.Default.Translate, "Tərcümə"),
                    Triple(AppTab.TALK, Icons.Default.Forum, "Danışıq"),
                    Triple(AppTab.LANGUAGES, Icons.Default.Download, "Dillər"),
                    Triple(AppTab.HISTORY, Icons.Default.History, "Tarixçə"),
                    Triple(AppTab.MORE, Icons.Default.Menu, "Digər")
                )
                items.forEach { (tab, icon, label) ->
                    NavigationBarItem(
                        selected = state.activeTab == tab,
                        onClick = { vm.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaibaooOrange,
                            selectedTextColor = MaibaooOrange,
                            indicatorColor = Color.Transparent,
                            unselectedIconColor = Color(0xFF737373),
                            unselectedTextColor = Color(0xFF737373)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (state.activeTab) {
                AppTab.TRANSLATE -> TranslateScreen(state, vm)
                AppTab.TALK -> ConversationScreen(state, vm)
                AppTab.LANGUAGES -> LanguagesScreen(state, vm)
                AppTab.HISTORY -> HistoryScreen(state, vm)
                AppTab.MORE -> MoreScreen()
            }
        }
    }
}
