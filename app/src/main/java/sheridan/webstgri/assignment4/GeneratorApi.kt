package sheridan.webstgri.assignment4

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class GeneratorSettings(
    val numberOfProblems: Int = 5,
    val difficulty: String = "moderate",
    val category: String = "addition"
)

class ServerOptions {
    val minimumProblems = 1

    val maximumProblems = 10

    val difficulties = listOf(
        "beginner",
        "easy",
        "intermediate",
        "moderate",
        "advanced",
        "challenging"
    )

    val categories = listOf(
        "addition",
        "subtraction",
        "multiplication",
        "division"
    )

    fun isValidNumber(number: Int): Boolean {

        return number in minimumProblems..maximumProblems
    }

    fun numberHint(): String {

        return "Enter a number between 1 and 10"
    }

    fun defaultSettings(): GeneratorSettings {

        return GeneratorSettings()
    }

    fun isValid(settings: GeneratorSettings): Boolean {

        return isValidNumber(settings.numberOfProblems) &&
                settings.difficulty in difficulties &&
                settings.category in categories
    }
}

object GeneratorApi {

    private const val BASE_URL =
        "http://10.0.2.2:8080"

    suspend fun checkConnection() =
        withContext(Dispatchers.IO) {

            sendRequest(
                "$BASE_URL/generator-api-docs"
            )
        }

    suspend fun getProblems(
        options: ServerOptions,
        settings: GeneratorSettings
    ): List<Problem> = withContext(Dispatchers.IO) {

        require(options.isValid(settings)) {
            "Invalid problem settings."
        }

        val requestUrl =
            "$BASE_URL/api/problems/generator" +
                    "?number=${settings.numberOfProblems}" +
                    "&category=${settings.category}" +
                    "&level=${settings.difficulty}"

        val response = sendRequest(requestUrl)

        val jsonArray = JSONArray(response)

        val problems = mutableListOf<Problem>()

        for (i in 0 until jsonArray.length()) {

            val jsonObject = jsonArray.getJSONObject(i)

            // Validate the fields returned by the server
            jsonObject.getString("text")
            jsonObject.getInt("answer")
            jsonObject.getString("level")

            val problem = Problem(
                content = jsonObject.toString()
            )

            problems.add(problem)
        }

        require(problems.size == settings.numberOfProblems) {
            "The server returned an unexpected number of problems."
        }

        problems
    }

    private fun sendRequest(requestUrl: String): String {

        val url = URL(requestUrl)

        val connection =
            url.openConnection() as HttpURLConnection

        try {

            connection.requestMethod = "GET"

            connection.connectTimeout = 10000

            connection.readTimeout = 15000

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {

                throw Exception(
                    "Server returned HTTP error $responseCode"
                )
            }

            return connection.inputStream
                .bufferedReader()
                .use {
                    it.readText()
                }

        } finally {

            connection.disconnect()
        }
    }
}