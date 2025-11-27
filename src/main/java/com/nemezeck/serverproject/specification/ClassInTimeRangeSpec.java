package com.nemezeck.serverproject.specification;

import com.nemezeck.serverproject.entity.SchoolClass; /**
 * Specification: Class is in a specific time range
 */
public class ClassInTimeRangeSpec implements Specification<SchoolClass> {

    private final java.time.LocalTime startTime;
    private final java.time.LocalTime endTime;

    public ClassInTimeRangeSpec(java.time.LocalTime startTime, java.time.LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Override
    public boolean isSatisfiedBy(SchoolClass schoolClass) {
        return !schoolClass.getStartTime().isBefore(startTime) &&
                !schoolClass.getEndTime().isAfter(endTime);
    }
}
