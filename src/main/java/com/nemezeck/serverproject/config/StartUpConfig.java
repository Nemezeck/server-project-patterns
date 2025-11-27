package com.nemezeck.serverproject.config;

import com.nemezeck.serverproject.entity.*;
import com.nemezeck.serverproject.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

@Configuration
public class StartUpConfig {
    @Bean
    CommandLineRunner initDatabase(
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            SchoolClassRepository classRepository,
            StudentScheduleRepository scheduleRepository) {

        return args -> {
            // Clear existing data (optional - comment out if you want to keep existing data)
            scheduleRepository.deleteAll();
            classRepository.deleteAll();
            studentRepository.deleteAll();
            teacherRepository.deleteAll();

            // ========== CREATE TEACHERS ==========
            Teacher teacher1 = new Teacher("TCH001", "Dr. Robert Smith", new HashSet<>());
            Teacher teacher2 = new Teacher("TCH002", "Prof. Maria Garcia", new HashSet<>());
            Teacher teacher3 = new Teacher("TCH003", "Dr. James Wilson", new HashSet<>());

            List<Teacher> teachers = Arrays.asList(teacher1, teacher2, teacher3);
            teacherRepository.saveAll(teachers);
            System.out.println("✓ Created 3 teachers");

            // ========== CREATE CLASSES ==========

            // Classes WITH teachers assigned
            SchoolClass math101 = new SchoolClass(
                    "MATH101",
                    "Calculus I",
                    "Room A101",
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 0),
                    Arrays.asList(1, 3, 5), // Monday, Wednesday, Friday
                    teacher1,
                    new HashSet<>()
            );

            SchoolClass phys101 = new SchoolClass(
                    "PHYS101",
                    "Physics I",
                    "Lab B202",
                    LocalTime.of(11, 0),
                    LocalTime.of(13, 0),
                    Arrays.asList(2, 4), // Tuesday, Thursday
                    teacher2,
                    new HashSet<>()
            );

            SchoolClass chem101 = new SchoolClass(
                    "CHEM101",
                    "General Chemistry",
                    "Lab C303",
                    LocalTime.of(14, 0),
                    LocalTime.of(16, 0),
                    Arrays.asList(1, 3, 5), // Monday, Wednesday, Friday
                    teacher3,
                    new HashSet<>()
            );

            // Classes WITHOUT teachers (TBD)
            SchoolClass cs101 = new SchoolClass(
                    "CS101",
                    "Introduction to Programming",
                    "Lab D404",
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 0),
                    Arrays.asList(2, 4), // Tuesday, Thursday
                    null, // No teacher assigned yet
                    new HashSet<>()
            );

            SchoolClass eng101 = new SchoolClass(
                    "ENG101",
                    "English Composition",
                    "Room E505",
                    LocalTime.of(16, 0),
                    LocalTime.of(18, 0),
                    Arrays.asList(1, 3), // Monday, Wednesday
                    null, // No teacher assigned yet
                    new HashSet<>()
            );

            SchoolClass hist101 = new SchoolClass(
                    "HIST101",
                    "World History",
                    "Room F606",
                    LocalTime.of(13, 0),
                    LocalTime.of(15, 0),
                    Arrays.asList(2, 4, 5), // Tuesday, Thursday, Friday
                    null, // No teacher assigned yet
                    new HashSet<>()
            );

            List<SchoolClass> classes = Arrays.asList(math101, phys101, chem101, cs101, eng101, hist101);
            classRepository.saveAll(classes);
            System.out.println("✓ Created 6 classes (3 with teachers, 3 without)");

            // ========== CREATE STUDENTS ==========
            Student student1 = new Student("20212020127", "Javier Cordoba", 3, new HashSet<>());
            Student student2 = new Student("20212020456", "Maria Rodriguez", 2, new HashSet<>());
            Student student3 = new Student("20212020789", "Carlos Martinez", 1, new HashSet<>());
            Student student4 = new Student("20212021001", "Ana Lopez", 2, new HashSet<>());
            Student student5 = new Student("20212021234", "Luis Hernandez", 3, new HashSet<>());

            List<Student> students = Arrays.asList(student1, student2, student3, student4, student5);
            studentRepository.saveAll(students);
            System.out.println("✓ Created 5 students");

            // ========== CREATE ENROLLMENTS ==========

            // Javier enrolls in Math, Physics, and CS
            StudentSchedule schedule1 = new StudentSchedule(null, student1, math101, LocalDate.now().minusDays(10));
            StudentSchedule schedule2 = new StudentSchedule(null, student1, phys101, LocalDate.now().minusDays(10));
            StudentSchedule schedule3 = new StudentSchedule(null, student1, cs101, LocalDate.now().minusDays(8));

            // Maria enrolls in Math, Chem, and English
            StudentSchedule schedule4 = new StudentSchedule(null, student2, math101, LocalDate.now().minusDays(9));
            StudentSchedule schedule5 = new StudentSchedule(null, student2, chem101, LocalDate.now().minusDays(9));
            StudentSchedule schedule6 = new StudentSchedule(null, student2, eng101, LocalDate.now().minusDays(7));

            // Carlos enrolls in Physics, CS, and History
            StudentSchedule schedule7 = new StudentSchedule(null, student3, phys101, LocalDate.now().minusDays(8));
            StudentSchedule schedule8 = new StudentSchedule(null, student3, cs101, LocalDate.now().minusDays(8));
            StudentSchedule schedule9 = new StudentSchedule(null, student3, hist101, LocalDate.now().minusDays(6));

            // Ana enrolls in Math and English
            StudentSchedule schedule10 = new StudentSchedule(null, student4, math101, LocalDate.now().minusDays(7));
            StudentSchedule schedule11 = new StudentSchedule(null, student4, eng101, LocalDate.now().minusDays(7));

            // Luis enrolls in Chemistry, CS, and History
            StudentSchedule schedule12 = new StudentSchedule(null, student5, chem101, LocalDate.now().minusDays(6));
            StudentSchedule schedule13 = new StudentSchedule(null, student5, cs101, LocalDate.now().minusDays(6));
            StudentSchedule schedule14 = new StudentSchedule(null, student5, hist101, LocalDate.now().minusDays(5));

            List<StudentSchedule> schedules = Arrays.asList(
                    schedule1, schedule2, schedule3, schedule4, schedule5, schedule6, schedule7,
                    schedule8, schedule9, schedule10, schedule11, schedule12, schedule13, schedule14
            );
            scheduleRepository.saveAll(schedules);
            System.out.println("✓ Created 14 enrollments");

            // ========== SUMMARY ==========
            System.out.println("\n========== DATA INITIALIZATION COMPLETE ==========");
            System.out.println("Teachers created: " + teacherRepository.count());
            System.out.println("  - Dr. Robert Smith (TCH001)");
            System.out.println("  - Prof. Maria Garcia (TCH002)");
            System.out.println("  - Dr. James Wilson (TCH003)");

            System.out.println("\nClasses created: " + classRepository.count());
            System.out.println("  WITH Teachers:");
            System.out.println("    - MATH101: Calculus I (Dr. Smith) - MWF 9-11am");
            System.out.println("    - PHYS101: Physics I (Prof. Garcia) - TTh 11am-1pm");
            System.out.println("    - CHEM101: Chemistry (Dr. Wilson) - MWF 2-4pm");
            System.out.println("  WITHOUT Teachers (TBD):");
            System.out.println("    - CS101: Programming - TTh 9-11am");
            System.out.println("    - ENG101: English Composition - MW 4-6pm");
            System.out.println("    - HIST101: World History - TThF 1-3pm");

            System.out.println("\nStudents created: " + studentRepository.count());
            System.out.println("  - Javier Cordoba (20212020127) - Year 3");
            System.out.println("  - Maria Rodriguez (20212020456) - Year 2");
            System.out.println("  - Carlos Martinez (20212020789) - Year 1");
            System.out.println("  - Ana Lopez (20212021001) - Year 2");
            System.out.println("  - Luis Hernandez (20212021234) - Year 3");

            System.out.println("\nEnrollments created: " + scheduleRepository.count());
            System.out.println("==================================================\n");
        };
    }
}
