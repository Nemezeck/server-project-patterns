package com.nemezeck.serverproject.service;

import com.nemezeck.serverproject.entity.SchoolClass;
import com.nemezeck.serverproject.repository.SchoolClassRepository;
import com.nemezeck.serverproject.service.serviceimpl.SchoolClassFilterService;
import com.nemezeck.serverproject.specification.ClassHasTeacherSpec;
import com.nemezeck.serverproject.specification.ClassInTimeRangeSpec;
import com.nemezeck.serverproject.specification.ClassOnDaySpec;
import com.nemezeck.serverproject.specification.Specification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolClassFilterServiceImpl implements SchoolClassFilterService {

    private final SchoolClassRepository schoolClassRepository;

    /**
     * Find all classes that need a teacher assigned
     * Uses Specification Pattern: NOT(ClassHasTeacherSpec)
     */
    @Transactional
    public List<SchoolClass> findUnassignedClasses() {
        Specification<SchoolClass> needsTeacher =
                new ClassHasTeacherSpec().not();

        return schoolClassRepository.findAll().stream()
                .filter(needsTeacher::isSatisfiedBy)
                .toList();
    }

    /**
     * Find morning classes (8:00 AM - 12:00 PM)
     * Uses Specification Pattern: ClassInTimeRangeSpec
     */
    @Transactional
    public List<SchoolClass> findMorningClasses() {
        Specification<SchoolClass> morningSpec =
                new ClassInTimeRangeSpec(
                        LocalTime.of(8, 0),
                        LocalTime.of(12, 0)
                );

        return schoolClassRepository.findAll().stream()
                .filter(morningSpec::isSatisfiedBy)
                .toList();
    }

    /**
     * Find Monday/Wednesday/Friday classes
     * Uses Specification Pattern: ClassOnDaySpec with OR composition
     */
    @Transactional
    public List<SchoolClass> findMWFClasses() {
        Specification<SchoolClass> mwfSpec =
                new ClassOnDaySpec(1)  // Monday
                        .or(new ClassOnDaySpec(3))  // Wednesday
                        .or(new ClassOnDaySpec(5)); // Friday

        return schoolClassRepository.findAll().stream()
                .filter(mwfSpec::isSatisfiedBy)
                .toList();
    }

    /**
     * Find afternoon classes (1:00 PM - 6:00 PM)
     * Uses Specification Pattern: ClassInTimeRangeSpec
     */
    @Transactional
    public List<SchoolClass> findAfternoonClasses() {
        Specification<SchoolClass> afternoonSpec =
                new ClassInTimeRangeSpec(
                        LocalTime.of(13, 0),
                        LocalTime.of(18, 0)
                );

        return schoolClassRepository.findAll().stream()
                .filter(afternoonSpec::isSatisfiedBy)
                .toList();
    }

    /**
     * Find Tuesday/Thursday classes
     * Uses Specification Pattern: ClassOnDaySpec with OR composition
     */
    @Transactional
    public List<SchoolClass> findTuesdayThursdayClasses() {
        Specification<SchoolClass> tthSpec =
                new ClassOnDaySpec(2)  // Tuesday
                        .or(new ClassOnDaySpec(4)); // Thursday

        return schoolClassRepository.findAll().stream()
                .filter(tthSpec::isSatisfiedBy)
                .toList();
    }

    /**
     * Find classes with assigned teacher
     * Uses Specification Pattern: ClassHasTeacherSpec
     */
    @Transactional
    public List<SchoolClass> findAssignedClasses() {
        Specification<SchoolClass> hasTeacher = new ClassHasTeacherSpec();

        return schoolClassRepository.findAll().stream()
                .filter(hasTeacher::isSatisfiedBy)
                .toList();
    }

    /**
     * Find classes by custom specification
     * This is the power of the Specification pattern - flexible filtering!
     *
     * Example usage:
     * Specification<SchoolClass> customSpec =
     *     new ClassOnDaySpec(1)
     *         .and(new ClassInTimeRangeSpec(LocalTime.of(9, 0), LocalTime.of(11, 0)))
     *         .and(new ClassHasTeacherSpec());
     *
     * List<SchoolClass> results = service.findBySpecification(customSpec);
     */
    @Transactional
    public List<SchoolClass> findBySpecification(Specification<SchoolClass> spec) {
        return schoolClassRepository.findAll().stream()
                .filter(spec::isSatisfiedBy)
                .toList();
    }

    /**
     * Complex example: Morning MWF classes with assigned teachers
     * Demonstrates the composability of specifications
     */
    @Transactional
    public List<SchoolClass> findMorningMWFWithTeachers() {
        Specification<SchoolClass> complexSpec =
                new ClassInTimeRangeSpec(LocalTime.of(8, 0), LocalTime.of(12, 0))
                        .and(new ClassOnDaySpec(1)
                                .or(new ClassOnDaySpec(3))
                                .or(new ClassOnDaySpec(5)))
                        .and(new ClassHasTeacherSpec());

        return schoolClassRepository.findAll().stream()
                .filter(complexSpec::isSatisfiedBy)
                .toList();
    }
}
