/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import app.zaxor.extension.photos.network.FullSpeedSchedule;
import org.junit.Test;
import static org.junit.Assert.*;

public final class PhotosFullSpeedScheduleTest {
    @Test public void stockFirstGateAlwaysWins() {
        assertFalse(FullSpeedSchedule.shouldBoostNow(false, false, 60, 0, 120, false, true, false, true));
    }

    @Test public void overnightWindowWrapsMidnight() {
        assertTrue(FullSpeedSchedule.isWithinWindow(23 * 60, 23 * 60, 7 * 60));
        assertTrue(FullSpeedSchedule.isWithinWindow(6 * 60, 23 * 60, 7 * 60));
        assertFalse(FullSpeedSchedule.isWithinWindow(7 * 60, 23 * 60, 7 * 60));
    }

    @Test public void equalBoundariesRepresentAllDay() {
        assertTrue(FullSpeedSchedule.isWithinWindow(0, 420, 420));
        assertEquals(0, FullSpeedSchedule.minutesUntilNextTransition(420, 420, 420));
    }

    @Test public void guardsPreventBoost() {
        assertFalse(FullSpeedSchedule.shouldBoostNow(true, false, 60, 0, 120, true, false, false, true));
        assertFalse(FullSpeedSchedule.shouldBoostNow(true, false, 60, 0, 120, false, true, true, false));
    }
}
