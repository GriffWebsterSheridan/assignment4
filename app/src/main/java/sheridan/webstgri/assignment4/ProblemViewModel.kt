package sheridan.webstgri.assignment4

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProblemViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        ProblemDatabase.getDatabase(application)

    private val problemDao = database.ProblemDao()

    private val preferences =
        application.getSharedPreferences(
            "problem_settings",
            0
        )

    val problems = problemDao
        .getAllProblems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var serverOptions by mutableStateOf<ServerOptions?>(null)
        private set

    var settings by mutableStateOf<GeneratorSettings?>(null)
        private set

    var isLoadingOptions by mutableStateOf(false)
        private set

    var isLoadingProblems by mutableStateOf(false)
        private set

    var optionsError by mutableStateOf<String?>(null)
        private set

    var problemError by mutableStateOf<String?>(null)
        private set

    init {

        applyOptions(ServerOptions())

        loadServerOptions()
    }

    fun loadServerOptions() {

        if (isLoadingOptions || isLoadingProblems) {
            return
        }

        isLoadingOptions = true

        optionsError = null

        viewModelScope.launch {

            try {

                GeneratorApi.checkConnection()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                optionsError =
                    "Unable to connect to the server.\n" +
                            "Make sure Spring Boot is running."

            } finally {

                isLoadingOptions = false
            }
        }
    }

    private fun applyOptions(options: ServerOptions) {

        val defaults = options.defaultSettings()

        val number = preferences.getInt(
            "numberOfProblems",
            defaults.numberOfProblems
        )

        val difficulty = preferences.getString(
            "difficulty",
            defaults.difficulty
        ) ?: defaults.difficulty

        val category = preferences.getString(
            "category",
            defaults.category
        ) ?: defaults.category

        serverOptions = options

        val loadedSettings = GeneratorSettings(

            numberOfProblems = if (
                options.isValidNumber(number)
            ) {
                number
            } else {
                defaults.numberOfProblems
            },

            difficulty = if (
                difficulty in options.difficulties
            ) {
                difficulty
            } else {
                defaults.difficulty
            },

            category = if (
                category in options.categories
            ) {
                category
            } else {
                defaults.category
            }
        )

        saveSettings(loadedSettings)
    }

    fun saveSettings(
        newSettings: GeneratorSettings
    ): Boolean {

        val options = serverOptions ?: return false

        if (!options.isValid(newSettings)) {
            return false
        }

        settings = newSettings

        preferences.edit()

            .putInt(
                "numberOfProblems",
                newSettings.numberOfProblems
            )

            .putString(
                "difficulty",
                newSettings.difficulty
            )

            .putString(
                "category",
                newSettings.category
            )

            .apply()

        return true
    }

    fun getNewProblems() {

        if (isLoadingProblems || isLoadingOptions) {
            return
        }

        val options = serverOptions ?: return

        val currentSettings = settings ?: return

        isLoadingProblems = true
        problemError = null

        viewModelScope.launch {

            try {

                val newProblems =
                    GeneratorApi.getProblems(
                        options,
                        currentSettings
                    )

                problemDao.replaceProblems(newProblems)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                problemError =
                    "Unable to download problems.\n" +
                            (e.message ?: "Check your server connection.")

            } finally {

                isLoadingProblems = false
            }
        }
    }
}
