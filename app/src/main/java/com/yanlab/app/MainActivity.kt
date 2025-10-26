package com.yanlab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yanlab.app.presentation.common.theme.ThemeViewModel
import com.yanlab.app.presentation.main.MainScreen
import com.yanlab.app.ui.theme.YANLABTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("MainActivity Created")

        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            val darkMode by themeViewModel.darkMode.collectAsState()

            YANLABTheme(
                darkTheme = darkMode,
                themeMode = themeMode
            ) {
                MainScreen()
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    MainContent(
//                        modifier = Modifier.padding(innerPadding),
//                        onThemeChange = { themeViewModel.setThemeMode(it) },
//                        onToggleDarkMode = { themeViewModel.toggleDarkMode() }
//                    )
//                }
            }
        }
    }
}

@Composable
fun MainContent(
    modifier: Modifier = Modifier,
    onThemeChange: (com.yanlab.app.ui.theme.ThemeMode) -> Unit,
    onToggleDarkMode: () -> Unit
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "欢迎使用 YANLAB",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(onClick = { onThemeChange(com.yanlab.app.ui.theme.ThemeMode.PINK) }) {
            Text("粉色主题")
        }

        Button(onClick = { onThemeChange(com.yanlab.app.ui.theme.ThemeMode.YELLOW) }) {
            Text("黄色主题")
        }

        Button(onClick = { onThemeChange(com.yanlab.app.ui.theme.ThemeMode.BLUE) }) {
            Text("蓝色主题")
        }

        Button(onClick = onToggleDarkMode) {
            Text("切换深色模式")
        }
    }
}
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.padding
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.hilt.navigation.compose.hiltViewModel
////import com.yanlab.app.ui.TestViewModel
//import com.yanlab.app.ui.theme.YANLABTheme
//import dagger.hilt.android.AndroidEntryPoint
//import timber.log.Timber
//// 添加注解
//@AndroidEntryPoint
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        // 确保Timber已初始化
//        Timber.plant(Timber.DebugTree())
//        // 添加日志记录
//        Timber.d("MainActivity Created!")
//
//        enableEdgeToEdge()
//        setContent {
//            YANLABTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//
//                    // Hilt 注入 -> OkHttp -> Interceptor -> Retrofit链路测试代码，正确的测试位置：在实际运行的UI中
////                    val testViewModel: TestViewModel = hiltViewModel()
////                    LaunchedEffect(Unit) {
////                        testViewModel.testApi()
////                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Welcome to $name!",
//        modifier = modifier
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    YANLABTheme {
//        // Preview 中只保留纯UI组件
//        Greeting("YANLAB")
//    }
//}