package com.nemezeck.serverproject.repository;

import com.nemezeck.serverproject.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, String> {

    @Query("SELECT sc FROM SchoolClass sc WHERE sc.teacher.code = :teacherCode")
    List<SchoolClass> findByTeacherCode(@Param("teacherCode") String teacherCode);

    // Note: Day overlap checking needs to be done in service layer
    // because we're storing days as comma-separated string in DB
    @Query("SELECT sc FROM SchoolClass sc WHERE sc.classroom = :classroom " +
            "AND ((sc.startTime < :endTime AND sc.endTime > :startTime))")
    List<SchoolClass> findConflictingClasses(
            @Param("classroom") String classroom,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

    @Query("SELECT sc FROM SchoolClass sc WHERE sc.classroom = :classroom " +
            "AND sc.code != :classCode " +
            "AND ((sc.startTime < :endTime AND sc.endTime > :startTime))")
    List<SchoolClass> findConflictingClassesExcludingCurrent(
            @Param("classroom") String classroom,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("classCode") String classCode
    );
}