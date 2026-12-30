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

package com.farmerbb.appnotifier.ui

import android.app.NotificationManager
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.preference.CheckBoxPreference
import androidx.preference.EditTextPreference
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.core.net.toUri
import com.farmerbb.appnotifier.*
import com.farmerbb.appnotifier.api.ChangelogApiService
import com.farmerbb.appnotifier.ui.AppListActivity
import dagger.hilt.android.AndroidEntryPoint
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment: PreferenceFragmentCompat() {

    @Inject lateinit var pref: SharedPreferences
    @Inject lateinit var manager: NotificationManager
    @Inject lateinit var controller: NotificationController

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.prefs)
        setListeners("notify_installs", "notify_updates", "notify_play_store", "notify_other_sources")

        findPreference<Preference>("about_content")?.apply {
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("America/Denver")).apply {
                timeInMillis = BuildConfig.TIMESTAMP
            }

            summary = getString(R.string.about_content, calendar.get(Calendar.YEAR))

            setOnPreferenceClickListener {
                val intent = Intent(Intent.ACTION_VIEW, APP_PLAY_STORE_URL.toUri()).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }

                startActivitySafely(intent)
                true
            }
        }

        findPreference<ListPreference>("notification_text_style")?.apply {
            var recreateNotification = false

            val listener = Preference.OnPreferenceChangeListener { _, newValue ->
                val index = findIndexOfValue(newValue.toString())
                summary = if(index >= 0) entries[index] else null

                if(recreateNotification && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    for(notification in manager.activeNotifications) {
                        if(notification.id == APP_UPDATE_ID)
                            controller.replayAppUpdates()
                    }
                }

                true
            }

            onPreferenceChangeListener = listener
            listener.onPreferenceChange(this, pref.getString(key, "original"))

            recreateNotification = true
        }

        findPreference<EditTextPreference>(ChangelogApiService.PREF_KEY)?.apply {
            summary = pref.getString(key, "").orEmpty().ifBlank {
                getString(R.string.changelog_api_url_summary)
            }
            setOnPreferenceChangeListener { _, newValue ->
                summary = newValue.toString().ifBlank {
                    getString(R.string.changelog_api_url_summary)
                }
                true
            }
        }

        findPreference<Preference>("app_list")?.setOnPreferenceClickListener {
            startActivity(Intent(requireContext(), AppListActivity::class.java))
            true
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setDivider(ColorDrawable(Color.TRANSPARENT))
        setDividerHeight(0)
    }

    private fun setListeners(vararg keys: String) {
        for(key in keys) {
            findPreference<CheckBoxPreference>(key)?.setOnPreferenceChangeListener { _, _ ->
                Handler(Looper.getMainLooper()).post {
                    requireContext().initAppNotifierService()
                }

                true
            }
        }
    }
}
