
package sheridan.webstgri.assignment4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

@Composable
fun ProblemListScreen(
    viewModel: ProblemViewModel,
    onBack: () -> Unit
) {

    val problems by viewModel.problems
        .collectAsStateWithLifecycle()

    Scaffold(

        topBar = {

            PageTopBar(
                title = "Problem List",
                onBack = onBack
            )
        },

        containerColor =
            MaterialTheme.colorScheme.background

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Button(

                onClick = {
                    viewModel.getNewProblems()
                },

                enabled =
                    !viewModel.isLoadingProblems &&
                            !viewModel.isLoadingOptions &&
                            viewModel.serverOptions != null,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)

            ) {

                Text("Get New Problems")
            }

            if (
                viewModel.isLoadingProblems ||
                viewModel.isLoadingOptions
            ) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Text(

                    text = if (viewModel.isLoadingProblems) {
                        "Downloading problems..."
                    } else {
                        "Connecting to server..."
                    }
                )
            }

            viewModel.optionsError?.let { error ->

                ErrorMessage(error)

                TextButton(

                    onClick = {
                        viewModel.loadServerOptions()
                    },

                    enabled =
                        !viewModel.isLoadingOptions &&
                                !viewModel.isLoadingProblems

                ) {

                    Text("Retry Server Connection")
                }
            }

            viewModel.problemError?.let { error ->

                ErrorMessage(error)
            }

            viewModel.settings?.let { settings ->

                Text(

                    text = "${settings.numberOfProblems} requested" +
                            " • ${formatLabel(settings.difficulty)}" +
                            " • ${formatLabel(settings.category)}",

                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }

            Text(

                text = "Saved problems (${problems.size})",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold
            )

            if (problems.isEmpty()) {

                Box(

                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentAlignment = Alignment.Center

                ) {

                    Text(

                        text = "No problems available.\n\n" +
                                "Press Get New Problems to begin.",

                        textAlign = TextAlign.Center,

                        color =
                            MaterialTheme.colorScheme.secondary
                    )
                }

            } else {

                LazyColumn(

                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp),

                    contentPadding =
                        PaddingValues(bottom = 16.dp)

                ) {

                    itemsIndexed(

                        items = problems,

                        key = { _, problem ->
                            problem.id
                        }

                    ) { index, problem ->

                        ProblemCard(
                            problem = problem,
                            problemNumber = index + 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProblemCard(
    problem: Problem,
    problemNumber: Int
) {

    val fields = remember(problem.content) {
        getProblemFields(problem.content)
    }

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = "Problem $problemNumber",

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.Bold,

                color =
                    MaterialTheme.colorScheme.primary
            )

            HorizontalDivider()

            for ((label, value) in fields) {

                if (label.isNotBlank()) {

                    Text(

                        text = label,

                        style =
                            MaterialTheme.typography.labelLarge,

                        color =
                            MaterialTheme.colorScheme.secondary
                    )
                }

                Text(

                    text = value,

                    style =
                        MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

private fun getProblemFields(
    content: String
): List<Pair<String, String>> {

    return try {

        val json = JSONTokener(content).nextValue()

        when (json) {

            is JSONObject -> {

                json.keys().asSequence()

                    .filter {
                        it != "id" && !json.isNull(it)
                    }

                    .map {

                        formatLabel(it) to
                                readableValue(json.get(it))
                    }

                    .toList()

                    .ifEmpty {
                        listOf("" to content)
                    }
            }

            else -> {

                listOf("" to readableValue(json))
            }
        }

    } catch (_: Exception) {

        listOf("" to content)
    }
}

private fun readableValue(value: Any): String {

    return when (value) {

        is JSONObject -> {

            value.keys().asSequence()
                .joinToString("\n") { key ->

                    "${formatLabel(key)}: " +
                            readableValue(value.get(key))
                }
        }

        is JSONArray -> {

            (0 until value.length())
                .joinToString("\n") {

                    readableValue(value.get(it))
                }
        }

        else -> value.toString()
    }
}

fun formatLabel(value: String): String {

    return value

        .replace(
            Regex("([a-z0-9])([A-Z])"),
            "$1 $2"
        )

        .replace("_", " ")

        .lowercase()

        .replaceFirstChar {
            it.uppercase()
        }
}

@Composable
fun ErrorMessage(message: String) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.errorContainer
        )

    ) {

        Text(

            text = message,

            modifier = Modifier.padding(12.dp),

            color =
                MaterialTheme.colorScheme.onErrorContainer,

            style =
                MaterialTheme.typography.bodyMedium
        )
    }
}
