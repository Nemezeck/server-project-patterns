package com.nemezeck.serverproject.specification;

import com.nemezeck.serverproject.entity.SchoolClass; /**
 * Specification: Class has a teacher assigned
 */
public class ClassHasTeacherSpec implements Specification<SchoolClass> {

    @Override
    public boolean isSatisfiedBy(SchoolClass schoolClass) {
        return schoolClass.getTeacher() != null;
    }
}
