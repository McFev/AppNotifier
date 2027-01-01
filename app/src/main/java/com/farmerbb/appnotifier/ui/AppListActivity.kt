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

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.farmerbb.appnotifier.NotificationController
import com.farmerbb.appnotifier.OPENED_FROM_NOTIFICATION
import com.farmerbb.appnotifier.R
import com.farmerbb.appnotifier.room.TrackedAppDAO
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AppListActivity : AppCompatActivity() {

    @Inject lateinit var trackedAppDAO: TrackedAppDAO
    @Inject lateinit var controller: NotificationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_list)

        // Opened by tapping the "apps updated" notification:
        // acknowledge all updates, so the counter starts fresh on the next app update
        if(intent?.getBooleanExtra(OPENED_FROM_NOTIFICATION, false) == true)
            controller.clearAppUpdates()

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.app_list_title)
        }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val emptyView = findViewById<View>(R.id.emptyView)
        val adapter = AppListAdapter(packageManager)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            trackedAppDAO.getAllFlow().collect { apps ->
                adapter.submitList(apps)
                val isEmpty = apps.isEmpty()
                recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
                emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
