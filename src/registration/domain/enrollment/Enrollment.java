package registration.domain.enrollment;

import registration.domain.Identifiable;
import registration.domain.course.Course;
import registration.domain.student.Student;

import java.util.Objects;

/**
 * 수강신청 내역: 어떤 학생이 어떤 과목을 신청했는지를 나타낸다.
 * 학생과 과목은 서로를 직접 들고 있지 않고, 이 객체가 둘을 이어 준다.
 */
public class Enrollment implements Identifiable {
    private final String id;
    private final Student student;
    private final Course course;

    public Enrollment(Student student, Course course) {
        this.student = Objects.requireNonNull(student);
        this.course = Objects.requireNonNull(course);
        this.id = idOf(student.getId(), course.getId());
    }

    /** 학번과 과목 코드로 신청 내역 ID를 만든다. 한 학생은 같은 과목을 한 번만 신청할 수 있으므로 겹치지 않는다. */
    public static String idOf(String studentId, String courseCode) {
        return studentId + ":" + courseCode;
    }

    @Override
    public String getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    @Override
    public String toString() {
        return student.getName() + " - " + course;
    }
}
