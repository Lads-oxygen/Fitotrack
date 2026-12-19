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
package de.tadris.fitness.ui.settings

import de.tadris.fitness.util.unit.DistanceUnitSystem
import java.text.NumberFormat
import java.text.ParsePosition
import kotlin.math.roundToInt

internal data class LimitInput(
    val enabled: Boolean,
    val value: String,
    val seconds: String?, // null for decimal speed
    val original: Float? = null, // Preserve unedited m/s when converting rounded display values.
) {
    fun speed(system: DistanceUnitSystem): Float? {
        if (!enabled) return null
        if (original != null) return original
        val speed = if (seconds == null) {
            val position = ParsePosition(0)
            val format = NumberFormat.getNumberInstance().apply { isGroupingUsed = false }
            val number = format.parse(value, position) ?: return null
            if (position.index != value.length) return null
            system.getMeterPerSecondFromSpeed(number.toDouble())
        } else {
            val minutes = value.toIntOrNull() ?: return null
            val secs = seconds.toIntOrNull() ?: return null
            if (minutes < 0 || secs !in 0..59) return null
            system.getMetersFromLongDistance(1.0) / (minutes * 60.0 + secs)
        }
        return speed.toFloat().takeIf { it.isFinite() && it > 0f }
    }

    companion object {
        fun from(speed: Float?, pace: Boolean, system: DistanceUnitSystem): LimitInput {
            if (speed == null || !speed.isFinite() || speed <= 0f) {
                return LimitInput(speed != null, "", if (pace) "" else null)
            }
            if (!pace) {
                return LimitInput(true, "%.2f".format(system.getSpeedFromMeterPerSecond(speed.toDouble())), null, speed)
            }
            val total = (system.getMetersFromLongDistance(1.0) / speed).roundToInt()
            return LimitInput(true, (total / 60).toString(), "%02d".format(total % 60), speed)
        }
    }
}
