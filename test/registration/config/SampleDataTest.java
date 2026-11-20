package registration.config;

import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.domain.course.EnrollmentContext;
import registration.domain.student.Student;
import registration.exception.EligibilityException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 샘플 데이터 확인: 개수, ID 중복, 시연 시나리오에 필요한 조건.
 * 외부 라이브러리 없이 main 으로 실행하고, 실패가 있으면 종료 코드 1로 끝난다.
 */
public class SampleDataTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        List<Course> courses = SampleData.courses();
        List<Student> students = SampleData.students();

        check("과목 12개, 학생 4명", courses.size() == 12 && students.size() == 4);
        check("과목 코드 중복 없음", uniqueIds(courses.stream().map(Course::getId).toList()));
        check("학번 중복 없음", uniqueIds(students.stream().map(Student::getId).toList()));
        check("이수 구분별 개수: 전필 4 · 전선 3 · 교양 5",
                count(courses, CourseCategory.MAJOR_REQUIRED) == 4
                        && count(courses, CourseCategory.MAJOR_ELECTIVE) == 3
                        && count(courses, CourseCategory.GENERAL_EDUCATION) == 5);
        check("학생의 이수 과목이 모두 개설 과목에 있음 (졸업요건 계산 가능)",
                students.stream().allMatch(s -> s.getCompletedCourseCodes().stream()
                        .allMatch(code -> courses.stream().anyMatch(c -> c.getId().equals(code)))));
        check("호출할 때마다 새 객체 (실행마다 처음 상태)", SampleData.courses().get(0) != courses.get(0));

        Course oop = find(courses, "CS201");
        check("CS201 정원 2명 (대기 시연용)", oop.getCapacity() == 2);
        Student parkJihun = students.get(2);
        check("박지훈 → CS310(컴공 전공선택) 학과 제한으로 거부",
                rejects(find(courses, "CS310"), parkJihun));
        check("박지훈 최대 12학점 (학사경고)", parkJihun.getMaxCredits() == 12);
        check("이서연 → GE102 이미 이수로 거부", rejects(find(courses, "GE102"), students.get(1)));

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static Course find(List<Course> courses, String code) {
        return courses.stream().filter(c -> c.getId().equals(code)).findFirst().orElseThrow();
    }

    private static long count(List<Course> courses, CourseCategory category) {
        return courses.stream().filter(c -> c.category() == category).count();
    }

    private static boolean uniqueIds(List<String> ids) {
        Set<String> seen = new HashSet<>(ids);
        return seen.size() == ids.size();
    }

    private static boolean rejects(Course course, Student student) {
        try {
            course.validateEnrollment(new EnrollmentContext(student, List.of()));
            return false;
        } catch (EligibilityException e) {
            return true;
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "[통과] " : "[실패] ") + name);
    }
}
