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

package com.farmerbb.appnotifier.repository

import android.content.pm.PackageInfo
import com.farmerbb.appnotifier.api.ChangelogApiService
import com.farmerbb.appnotifier.models.TrackedApp
import com.farmerbb.appnotifier.room.TrackedAppDAO
import java.util.*
import javax.inject.Inject

class AppTracker @Inject constructor(
    private val dao: TrackedAppDAO,
    private val changelogApi: ChangelogApiService,
) {

    suspend fun trackUpdate(pkgInfo: PackageInfo, label: String) {
        val now = Date()
        val existing = dao.getByPackageName(pkgInfo.packageName)
        val changelog = changelogApi.fetchChangelog(pkgInfo.packageName)

        val tracked = if (existing == null) {
            TrackedApp(
                packageName = pkgInfo.packageName,
                label = label,
                lastUpdatedAt = now,
                firstUpdatedAt = now,
                updateCount = 1,
                latestChangesDescription = changelog,
                latestVersion = pkgInfo.versionName,
            )
        } else {
            existing.copy(
                label = label,
                lastUpdatedAt = now,
                updateCount = existing.updateCount + 1,
                latestChangesDescription = changelog ?: existing.latestChangesDescription,
                latestVersion = pkgInfo.versionName,
            )
        }

        dao.insert(tracked)
    }
}
