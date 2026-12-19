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

import de.tadris.fitness.recording.announcement.SpeedLimits
import de.tadris.fitness.ui.settings.LimitInput
import de.tadris.fitness.util.unit.Imperial
import de.tadris.fitness.util.unit.Metric
import de.tadris.fitness.util.unit.MetricPhysical
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class PaceWarningsTest {
    private val metric = Metric()
    private val imperial = Imperial()

    @Test
    fun paceUsesLongDistanceEvenWhenSpeedIsInMetersPerSecond() {
        val fast = LimitInput(true, "4", "45")
        assertEquals(1000f / 285, fast.speed(metric))
        assertEquals(1000f / 285, fast.speed(MetricPhysical()))
        assertEquals((1609.344 / 285).toFloat(), fast.speed(imperial))
        assertEquals(1000f / 315, LimitInput(true, "5", "15").speed(metric))
    }

    @Test
    fun switchingModesPreservesExactSpeedAndRoundsAcrossMinuteBoundary() {
        val original = 1000f / 299.9f
        val pace = LimitInput.from(original, true, metric)
        assertEquals("5", pace.value)
        assertEquals("00", pace.seconds)
        assertEquals(original, LimitInput.from(pace.speed(metric), false, metric).speed(metric))
        val mile = LimitInput.from((1609.344 / 285).toFloat(), true, imperial)
        assertEquals("4", mile.value)
        assertEquals("45", mile.seconds)
    }

    @Test
    fun rejectsInvalidDurations() {
        for (seconds in listOf("", "60", "-1", "abc")) {
            assertNull(LimitInput(true, "4", seconds).speed(metric))
        }
        assertNull(LimitInput(true, "0", "00").speed(metric))
        assertNull(LimitInput(true, "-1", "59").speed(metric))
        assertEquals(1000f / 59, LimitInput(true, "0", "59").speed(metric))
    }

    @Test
    fun decimalSpeedUsesLocalSeparatorAndRequiresCompleteNumber() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.FRANCE)
            assertEquals(3f, LimitInput(true, "10,8", null).speed(metric))
            assertEquals(10.8f, LimitInput(true, "10,8", null).speed(MetricPhysical()))
            for (value in listOf("10,8x", "0", "-1", "NaN", "")) {
                assertNull(LimitInput(true, value, null).speed(metric))
            }
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun fasterPaceMeansHigherSpeedAndEndpointsAreInclusive() {
        val fast = LimitInput(true, "4", "45").speed(metric)!!
        val slow = LimitInput(true, "5", "15").speed(metric)!!
        val limits = SpeedLimits(slow, fast)
        assertNull(limits.warning(slow))
        assertNull(limits.warning(fast))
        assertNull(limits.warning(1000f / 300))
        assertEquals(R.string.ttsAboveTargetSpeed, limits.warning(Math.nextUp(fast)))
        assertEquals(R.string.ttsBelowTargetSpeed, limits.warning(Math.nextDown(slow)))
        assertNull(SpeedLimits(fast, fast).warning(fast))
    }

    @Test
    fun disabledLimitsAndStoppedOrInvalidSamplesDoNotWarn() {
        val disabled = LimitInput(false, "5", "00").speed(metric)
        assertNull(disabled)
        assertNull(SpeedLimits(disabled, 3f).warning(1f))
        assertNull(SpeedLimits(3f, disabled).warning(5f))
        for (speed in listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY)) {
            assertNull(SpeedLimits(2f, 3f).warning(speed))
        }
    }
}
