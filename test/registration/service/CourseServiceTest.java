package registration.service;

import registration.config.SampleData;
import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.exception.NotFoundException;
import registration.repository.InMemoryRepository;
import registration.repository.Repository;

import java.util.List;

/** CourseService 테스트: 전체·이수 구분별 조회, 검색어(과목명·코드·교수명), 과목 코드로 찾기 */
public class CourseServiceTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Repository<Course> courses = new InMemoryRepository<>();
        for (Course course : SampleData.courses()) {
            courses.save(course);
        }
        CourseService service = new CourseService(courses);

        check("전체 12과목", service.getAllCourses().size() == 12);
        check("전공필수 4과목", service.findByCategory(CourseCategory.MAJOR_REQUIRED).size() == 4);
        check("교양 5과목", service.findByCategory(CourseCategory.GENERAL_EDUCATION).size() == 5);
        check("과목명 검색: 객체 → CS201", codes(service.search("객체")).equals(List.of("CS201")));
        check("코드 검색은 대소문자 무시: cs2 → CS201, CS202", codes(service.search("cs2")).equals(List.of("CS201", "CS202")));
        check("교수명 검색: 오세훈 → 2과목", service.search("오세훈").size() == 2);
        check("빈 검색어는 전체", service.search("  ").size() == 12);
        check("검색 결과 없음", service.search("없는과목").isEmpty());
        check("과목 코드로 찾기 (소문자·공백)", service.getCourse(" cs101 ").getName().equals("프로그래밍기초"));
        check("없는 과목 코드는 NotFoundException", throwsException(() -> service.getCourse("XX999"), NotFoundException.class));
        check("빈 과목 코드는 \"과목 코드를 입력하세요.\"", messageOf(() -> service.getCourse("")).equals("과목 코드를 입력하세요."));

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static List<String> codes(List<Course> courses) {
        return courses.stream().map(Course::getId).toList();
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "[통과] " : "[실패] ") + name);
    }

    private static String messageOf(Runnable action) {
        try {
            action.run();
            return "(예외 없음)";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    private static boolean throwsException(Runnable action, Class<? extends Exception> expected) {
        try {
            action.run();
            return false;
        } catch (Exception e) {
            return expected.isInstance(e);
        }
    }
}
