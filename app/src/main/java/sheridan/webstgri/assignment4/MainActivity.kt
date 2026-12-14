package sheridan.webstgri.assignment4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private val AppColors = lightColorScheme(

    primary = Color(0xFF254F88),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFDCE9FF),
    onPrimaryContainer = Color(0xFF17365F),

    secondary = Color(0xFF486585),

    background = Color(0xFFF2F6FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFE4EAF2),

    onSurface = Color(0xFF182B43)
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val problemViewModel = ViewModelProvider(this)
            .get(ProblemViewModel::class.java)

        setContent {

            MaterialTheme(
                colorScheme = AppColors
            ) {

                ProblemGeneratorApp(problemViewModel)
            }
        }
    }
}

@Composable
fun ProblemGeneratorApp(
    problemViewModel: ProblemViewModel
) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeRoute
    ) {

        composable<HomeRoute> {

            HomeScreen(

                onProblemListClick = {
                    navController.navigate(ProblemListRoute)
                },

                onSettingsClick = {
                    navController.navigate(SettingsRoute)
                }
            )
        }

        composable<ProblemListRoute> {

            ProblemListScreen(

                viewModel = problemViewModel,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<SettingsRoute> {

            SettingsScreen(

                viewModel = problemViewModel,

                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageTopBar(
    title: String,
    onBack: (() -> Unit)? = null
) {

    TopAppBar(

        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
        },

        navigationIcon = {

            if (onBack != null) {

                IconButton(
                    onClick = onBack
                ) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Filled.ArrowBack,

                        contentDescription = "Back"
                    )
                }
            }
        },

        colors = TopAppBarDefaults.topAppBarColors(

            containerColor =
                MaterialTheme.colorScheme.primary,

            titleContentColor =
                MaterialTheme.colorScheme.onPrimary,

            navigationIconContentColor =
                MaterialTheme.colorScheme.onPrimary
        )
    )
}
