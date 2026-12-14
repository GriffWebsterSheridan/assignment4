
package sheridan.webstgri.assignment4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onProblemListClick: () -> Unit,
    onSettingsClick: () -> Unit
) {

    Scaffold(

        topBar = {
            PageTopBar("Home")
        },

        containerColor =
            MaterialTheme.colorScheme.background

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            Card(

                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )

            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    Text(
                        text = "√ x + y",

                        style =
                            MaterialTheme.typography.displayMedium,

                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Problem Generator",

                        style =
                            MaterialTheme.typography.headlineMedium,

                        fontWeight = FontWeight.Bold,

                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Practice new problems and " +
                                "customize your learning.",

                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(

                onClick = onProblemListClick,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)

            ) {

                Text("Problem List")
            }

            OutlinedButton(

                onClick = onSettingsClick,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)

            ) {

                Text("Settings")
            }

            Text(

                text = "Griff Webster • Assignment 4",

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.secondary,

                textAlign = TextAlign.Center
            )
        }
    }
}
