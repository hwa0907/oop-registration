package registration.domain.course;

import registration.domain.student.Student;

import java.util.List;

/** 신청 가능 여부를 판단할 때 필요한 정보: 신청하는 학생과 그 학생이 이번 학기에 이미 신청한 과목들 */
public record EnrollmentContext(Student student, List<Course> currentCourses) {

    public EnrollmentContext {
        currentCourses = List.copyOf(currentCourses);
    }

    public int currentCredits() {
        return currentCourses.stream().mapToInt(Course::getCredits).sum();
    }

    public boolean isEnrolled(String courseCode) {
        return currentCourses.stream().anyMatch(course -> course.getId().equals(courseCode));
    }
}
