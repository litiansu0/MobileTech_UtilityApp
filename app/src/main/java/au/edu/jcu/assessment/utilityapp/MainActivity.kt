package au.edu.jcu.assessment.utilityapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import au.edu.jcu.assessment.utilityapp.ui.settings.SettingsScreen
import au.edu.jcu.assessment.utilityapp.ui.theme.MobileTech_UtilityAppTheme
import au.edu.jcu.assessment.utilityapp.ui.weather.WeatherScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileTech_UtilityAppTheme {
                UtilityApp()
            }
        }
    }
}

/**
 * The two bottom-navigation tabs.
 * 底部导航栏的两个标签页。
 */
private enum class AppTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    TODAY(R.string.tab_today, Icons.Default.Home),
    SETTINGS(R.string.tab_settings, Icons.Default.Settings),
}

// No preview here: the weather tab needs WeatherApplication's container, which previews
// don't have. See the previews in WeatherScreen.kt instead.
// 此处不提供预览：天气标签页需要 WeatherApplication 的容器，而预览环境中没有。
// 请改看 WeatherScreen.kt 中的预览。
@Composable
fun UtilityApp() {
    // rememberSaveable keeps the selected tab when the screen rotates.
    // rememberSaveable 让屏幕旋转后仍保留所选的标签页。
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        // The label already names the tab, so the icon needs no description.
                        // 标签文字已说明了标签页，因此图标无需内容描述。
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                AppTab.TODAY -> WeatherScreen()
                AppTab.SETTINGS -> SettingsScreen()
            }
        }
    }
}
