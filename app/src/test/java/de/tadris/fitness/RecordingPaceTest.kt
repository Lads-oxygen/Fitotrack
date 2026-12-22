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
package de.tadris.fitness

import de.tadris.fitness.recording.event.AggregatedRecordingValuesEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class RecordingPaceTest {
    private val run = AggregatedRecordingValuesEvent.EMPTY.copy(
        activeDuration = 600_000L,
        pauseDuration = 60_000L,
        distance = 2000.0,
        currentSpeed = 4.0,
    )

    @Test
    fun onlyTotalPaceIncludesPauses() {
        assertEquals(5.0, run.averagePaceMotion, 1e-9)
        assertEquals(5.5, run.averagePaceTotal, 1e-9)
        assertEquals(4.0 + 10.0 / 60, run.currentPace, 1e-9)
    }

    @Test
    fun averagesMatchWithoutPauses() {
        val continuous = run.copy(pauseDuration = 0L)
        assertEquals(continuous.averagePaceMotion, continuous.averagePaceTotal, 0.0)
    }

    @Test
    fun stoppedAndEmptyReadingsAreFinite() {
        val stopped = run.copy(currentSpeed = 0.0)
        assertEquals(0.0, stopped.currentPace, 0.0)
        assertEquals(5.5, stopped.averagePaceTotal, 1e-9)
        assertEquals(0.0, run.copy(distance = 0.0).averagePaceTotal, 0.0)
        assertEquals(0.0, AggregatedRecordingValuesEvent.EMPTY.averagePaceMotion, 0.0)
    }
}
