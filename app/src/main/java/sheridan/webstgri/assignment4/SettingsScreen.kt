
package sheridan.webstgri.assignment4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    viewModel: ProblemViewModel,
    onBack: () -> Unit
) {

    val options = viewModel.serverOptions

    val settings = viewModel.settings

    Scaffold(

        topBar = {

            PageTopBar(
                title = "Settings",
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            Text(

                text = "Customize your problems",

                style =
                    MaterialTheme.typography.headlineSmall,

                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Choose your preferred generation settings."
            )

            if (viewModel.isLoadingOptions) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Loading server settings...")
            }

            viewModel.optionsError?.let { error ->

                ErrorMessage(error)

                Button(

                    onClick = {
                        viewModel.loadServerOptions()
                    },

                    enabled =
                        !viewModel.isLoadingOptions &&
                                !viewModel.isLoadingProblems,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text("Retry Server Connection")
                }
            }

            if (options != null && settings != null) {

                SettingsForm(

                    options = options,

                    settings = settings,

                    enabled = !viewModel.isLoadingOptions,

                    onSave = { newSettings ->

                        if (viewModel.saveSettings(newSettings)) {
                            onBack()
                        }
                    }
                )

            } else if (!viewModel.isLoadingOptions) {

                Text(
                    text = "Server settings are unavailable. " +
                            "Make sure Spring Boot is running."
                )
            }
        }
    }
}

@Composable
fun SettingsForm(
    options: ServerOptions,
    settings: GeneratorSettings,
    enabled: Boolean,
    onSave: (GeneratorSettings) -> Unit
) {

    var numberText by rememberSaveable(
        settings.numberOfProblems
    ) {

        mutableStateOf(
            settings.numberOfProblems.toString()
        )
    }

    var selectedDifficulty by rememberSaveable(
        settings.difficulty
    ) {

        mutableStateOf(settings.difficulty)
    }

    var selectedCategory by rememberSaveable(
        settings.category
    ) {

        mutableStateOf(settings.category)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    val number = numberText.toIntOrNull()

    val validNumber = number != null &&
            options.isValidNumber(number)

    // Number of problems

    Text(

        text = "Number of problems",

        style =
            MaterialTheme.typography.titleMedium,

        fontWeight = FontWeight.SemiBold
    )

    OutlinedTextField(

        value = numberText,

        onValueChange = { newValue ->

            if (
                newValue.all { character ->
                    character in '0'..'9'
                }
            ) {

                numberText = newValue
            }
        },

        label = {
            Text("Number of problems")
        },

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),

        singleLine = true,

        enabled = enabled,

        isError = !validNumber,

        supportingText = {

            Text(
                text = options.numberHint()
            )
        },

        modifier = Modifier.fillMaxWidth()
    )

    // Problem difficulty

    Text(

        text = "Problem difficulty",

        style =
            MaterialTheme.typography.titleMedium,

        fontWeight = FontWeight.SemiBold
    )

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(

            onClick = {
                expanded = true
            },

            enabled = enabled,

            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)

        ) {

            Text(
                text = formatLabel(selectedDifficulty)
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Icon(

                imageVector = Icons.Default.ArrowDropDown,

                contentDescription = "Select difficulty"
            )
        }

        DropdownMenu(

            expanded = expanded,

            onDismissRequest = {
                expanded = false
            }

        ) {

            options.difficulties.forEach { difficulty ->

                DropdownMenuItem(

                    text = {

                        Text(
                            text = formatLabel(difficulty)
                        )
                    },

                    onClick = {

                        selectedDifficulty = difficulty

                        expanded = false
                    }
                )
            }
        }
    }

    // Problem category

    Text(

        text = "Problem category",

        style =
            MaterialTheme.typography.titleMedium,

        fontWeight = FontWeight.SemiBold
    )

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface
        )

    ) {

        Column(

            modifier = Modifier
                .selectableGroup()
                .padding(8.dp)

        ) {

            options.categories.forEach { category ->

                Row(

                    modifier = Modifier

                        .fillMaxWidth()

                        .heightIn(min = 48.dp)

                        .selectable(

                            selected =
                                selectedCategory == category,

                            enabled = enabled,

                            onClick = {
                                selectedCategory = category
                            },

                            role = Role.RadioButton
                        )

                        .padding(horizontal = 8.dp),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    RadioButton(

                        selected =
                            selectedCategory == category,

                        onClick = null,

                        enabled = enabled
                    )

                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Text(
                        text = formatLabel(category)
                    )
                }
            }
        }
    }

    // Save Settings button

    Button(

        onClick = {

            if (number != null) {

                val newSettings = GeneratorSettings(

                    numberOfProblems = number,

                    difficulty = selectedDifficulty,

                    category = selectedCategory
                )

                onSave(newSettings)
            }
        },

        enabled =
            enabled &&
                    validNumber &&
                    selectedDifficulty in options.difficulties &&
                    selectedCategory in options.categories,

        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)

    ) {

        Text("Save Settings")
    }
}
