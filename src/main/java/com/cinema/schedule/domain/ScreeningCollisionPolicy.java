package com.cinema.schedule.domain;

import java.util.List;

/**
 * Domain service that checks for scheduling collisions between screenings.
 *
 * <p>Two screenings overlap if: startA < endB AND startB < endA
 *
 * <p>Requirements: 5.2, 5.3
 */
public class ScreeningCollisionPolicy {

    /**
     * Returns true if the new screening time overlaps with any of the existing times.
     * Adjacent screenings (one ends exactly when another starts) do NOT collide.
     *
     * @param newTime       the proposed new screening time
     * @param existingTimes list of existing screening times to check against
     * @return true if there is a collision, false otherwise
     */
    public boolean hasCollision(ScreeningTime newTime, List<ScreeningTime> existingTimes) {
        for (ScreeningTime existing : existingTimes) {
            // Overlap condition: startA < endB AND startB < endA
            boolean overlaps = newTime.startTime().isBefore(existing.endTime())
                && existing.startTime().isBefore(newTime.endTime());
            if (overlaps) {
                return true;
            }
        }
        return false;
    }
}
