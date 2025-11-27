package com.nemezeck.serverproject.specification;

import com.nemezeck.serverproject.entity.SchoolClass; /**
 * Specification: Class is on a specific day
 */
public class ClassOnDaySpec implements Specification<SchoolClass> {

    private final int dayOfWeek;

    public ClassOnDaySpec(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    @Override
    public boolean isSatisfiedBy(SchoolClass schoolClass) {
        return schoolClass.getDays().contains(dayOfWeek);
    }
}
