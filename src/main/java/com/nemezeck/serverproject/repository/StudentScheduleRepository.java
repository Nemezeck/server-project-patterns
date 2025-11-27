package com.nemezeck.serverproject.repository;


import com.nemezeck.serverproject.entity.StudentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentScheduleRepository extends JpaRepository<StudentSchedule, Long> {

    @Query("SELECT ss FROM StudentSchedule ss WHERE ss.student.code = :studentCode")
    List<StudentSchedule> findByStudentCode(@Param("studentCode") String studentCode);

    @Query("SELECT ss FROM StudentSchedule ss WHERE ss.schoolClass.code = :classCode")
    List<StudentSchedule> findByClassCode(@Param("classCode") String classCode);

    @Query("SELECT ss FROM StudentSchedule ss WHERE ss.student.code = :studentCode AND ss.schoolClass.code = :classCode")
    Optional<StudentSchedule> findByStudentCodeAndClassCode(@Param("studentCode") String studentCode, @Param("classCode") String classCode);
}
