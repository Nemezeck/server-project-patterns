package com.nemezeck.serverproject.specification;

import com.nemezeck.serverproject.entity.SchoolClass; /**
 * Specification: Class is in a specific classroom
 */
public class ClassInRoomSpec implements Specification<SchoolClass> {

    private final String classroom;

    public ClassInRoomSpec(String classroom) {
        this.classroom = classroom;
    }

    @Override
    public boolean isSatisfiedBy(SchoolClass schoolClass) {
        return schoolClass.getClassroom().equalsIgnoreCase(classroom);
    }
}
