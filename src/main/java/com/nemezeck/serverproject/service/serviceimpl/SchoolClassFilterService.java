package com.nemezeck.serverproject.service.serviceimpl;

import com.nemezeck.serverproject.entity.SchoolClass;

import java.util.List;

public interface SchoolClassFilterService {
    List<SchoolClass> findUnassignedClasses();
    List<SchoolClass> findMorningClasses();
    List<SchoolClass> findMWFClasses();
}
