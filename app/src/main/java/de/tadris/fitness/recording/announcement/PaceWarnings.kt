/*
 * Copyright (c) 2026 Jannis Scheibe <jannis@tadris.de>
 *
 * This file is part of FitoTrack
 *
 * FitoTrack is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     FitoTrack is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package de.tadris.fitness.recording.announcement

import android.content.Context
import de.tadris.fitness.R
import de.tadris.fitness.data.preferences.UserPreferences
import de.tadris.fitness.recording.information.CurrentPace
import de.tadris.fitness.recording.information.CurrentSpeed

// Compare in the same m/s precision as the stored limits, even for inverse pace units.
internal data class SpeedLimits(val minimum: Float?, val maximum: Float?) {
    fun warning(speed: Float): Int? = when {
        !speed.isFinite() || speed <= 0f -> null
        minimum != null && speed < minimum -> R.string.ttsBelowTargetSpeed
        maximum != null && speed > maximum -> R.string.ttsAboveTargetSpeed
        else -> null
    }
}

internal class PaceWarnings(context: Context, prefs: UserPreferences) {
    val limits = SpeedLimits(
        prefs.lowerTargetSpeedLimit.takeIf { prefs.hasLowerTargetSpeedLimit() && it > 0 && it.isFinite() },
        prefs.upperTargetSpeedLimit.takeIf { prefs.hasUpperTargetSpeedLimit() && it > 0 && it.isFinite() },
    )
    val metric = if (prefs.usePaceForWarnings) CurrentPace(context) else CurrentSpeed(context)
}
