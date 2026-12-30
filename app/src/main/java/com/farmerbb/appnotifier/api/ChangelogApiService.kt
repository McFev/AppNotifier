/* Copyright 2020 Braden Farmer
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.farmerbb.appnotifier.api

import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

class ChangelogApiService @Inject constructor(
    private val pref: SharedPreferences,
) {

    suspend fun fetchChangelog(packageName: String): String? =
        withContext(Dispatchers.IO) {
            val urlTemplate = pref.getString(PREF_KEY, "")?.trim().orEmpty()
            if (urlTemplate.isBlank()) return@withContext null

            val urlString = urlTemplate.replace("{package}", packageName)

            var connection: HttpURLConnection? = null

            try {
                connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 50_000
                    requestMethod = "GET"
                    instanceFollowRedirects = true
                }

                connection.inputStream.bufferedReader().use { reader ->
                    val body = reader.readText().trim()

                    if (body.isBlank()) {
                        null
                    } else {
                        parseChangelog(body)
                    }
                }
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    private fun parseChangelog(body: String): String? {
        if (!body.startsWith("{")) {
            return body
        }

        return try {
            val json = JSONObject(body)

            listOf(
                "description",
                "changelog",
                "whatsNew",
                "changes",
                "releaseNotes"
            ).firstNotNullOfOrNull { key ->
                json.optString(key).takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val PREF_KEY = "changelog_api_url"
    }
}