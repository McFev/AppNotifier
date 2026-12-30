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

package com.farmerbb.appnotifier.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity
data class TrackedApp(
    @PrimaryKey
    val packageName: String,
    val label: String,
    val lastUpdatedAt: Date,
    val firstUpdatedAt: Date,
    val updateCount: Int,
    val latestChangesDescription: String? = null,
    val latestVersion: String? = null,
) {
    val averageUpdateIntervalMs: Long?
        get() = if (updateCount > 1) {
            (lastUpdatedAt.time - firstUpdatedAt.time) / (updateCount - 1)
        } else null
}
