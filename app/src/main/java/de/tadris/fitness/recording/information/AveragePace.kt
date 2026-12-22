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
package de.tadris.fitness.recording.information

import android.content.Context
import de.tadris.fitness.R
import de.tadris.fitness.recording.event.AggregatedRecordingValuesEvent

class AveragePace(context: Context, private val basis: Basis) : RecordingInformation(context) {

    enum class Basis { MOTION, TOTAL }

    override val id = if (basis == Basis.MOTION) "avg_pace" else "avg_pace_total"
    override val isEnabledByDefault = false
    override fun canBeDisplayed() = true

    override fun getTitle(): String =
        getString(if (basis == Basis.MOTION) R.string.avgPaceInMotion else R.string.avgPaceTotal)

    private fun pace(values: AggregatedRecordingValuesEvent) =
        if (basis == Basis.MOTION) values.averagePaceMotion else values.averagePaceTotal

    override fun getDisplayedText(values: AggregatedRecordingValuesEvent): String =
        distanceUnitUtils.getPace(pace(values))

    override fun getSpokenText(values: AggregatedRecordingValuesEvent): String =
        getTitle() + ": " + distanceUnitUtils.getPace(pace(values), true)
}
