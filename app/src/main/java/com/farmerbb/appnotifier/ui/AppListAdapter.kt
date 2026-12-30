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

import android.content.pm.PackageManager
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.farmerbb.appnotifier.R
import com.farmerbb.appnotifier.getPlayStoreLaunchIntent
import com.farmerbb.appnotifier.models.TrackedApp
import com.farmerbb.appnotifier.startActivitySafely
import java.util.concurrent.TimeUnit

class AppListAdapter(
    private val packageManager: PackageManager,
) : ListAdapter<TrackedApp, AppListAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tracked_app, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val appIcon: ImageView = itemView.findViewById(R.id.appIcon)
        private val appLabel: TextView = itemView.findViewById(R.id.appLabel)
        private val lastUpdated: TextView = itemView.findViewById(R.id.lastUpdated)
        private val updateFrequency: TextView = itemView.findViewById(R.id.updateFrequency)
        private val changelog: TextView = itemView.findViewById(R.id.changelog)

        fun bind(app: TrackedApp) {
            appLabel.text = app.label

            lastUpdated.text = itemView.context.getString(
                R.string.last_updated,
                DateUtils.getRelativeTimeSpanString(app.lastUpdatedAt.time),
            )

            updateFrequency.text = formatFrequency(app)

            val description = app.latestChangesDescription
            if (description.isNullOrBlank()) {
                changelog.visibility = View.GONE
            } else {
                changelog.visibility = View.VISIBLE
                changelog.text = description
            }

            try {
                appIcon.setImageDrawable(
                    packageManager.getApplicationIcon(app.packageName),
                )
            } catch (_: PackageManager.NameNotFoundException) {
                appIcon.setImageResource(R.drawable.app_updated)
            }

            itemView.setOnClickListener {
                val intent = getPlayStoreLaunchIntent(app.packageName)
                itemView.context.startActivitySafely(intent)
            }
        }

        private fun formatFrequency(app: TrackedApp): String {
            val interval = app.averageUpdateIntervalMs ?: return itemView.context.getString(
                R.string.update_frequency_once,
            )

            val days = TimeUnit.MILLISECONDS.toDays(interval)
            return when {
                days >= 30 -> itemView.context.getString(
                    R.string.update_frequency_months,
                    days / 30,
                )
                days >= 7 -> itemView.context.getString(
                    R.string.update_frequency_weeks,
                    days / 7,
                )
                days >= 1 -> itemView.context.getString(
                    R.string.update_frequency_days,
                    days,
                )
                else -> itemView.context.getString(
                    R.string.update_frequency_hours,
                    TimeUnit.MILLISECONDS.toHours(interval).coerceAtLeast(1),
                )
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<TrackedApp>() {
        override fun areItemsTheSame(oldItem: TrackedApp, newItem: TrackedApp) =
            oldItem.packageName == newItem.packageName

        override fun areContentsTheSame(oldItem: TrackedApp, newItem: TrackedApp) =
            oldItem == newItem
    }
}
