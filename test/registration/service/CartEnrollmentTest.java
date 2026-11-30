package registration.service;

import registration.config.SampleData;
import registration.domain.course.Course;
import registration.domain.student.Student;
import registration.exception.NotFoundException;
import registration.exception.RegistrationException;
import registration.repository.InMemoryRepository;
import registration.repository.Repository;

import java.util.List;

/** 장바구니 담기·빼기·일괄 신청 테스트 (EnrollmentService) */
public class CartEnrollmentTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Repository<Course> courses = new InMemoryRepository<>();
        for (Course course : SampleData.courses()) {
            courses.save(course);
        }
        Repository<Student> students = new InMemoryRepository<>();
        for (Student student : SampleData.students()) {
            students.save(student);
        }
        EnrollmentService service = new EnrollmentService(courses, new InMemoryRepository<>());
        Student seoyeon = students.findById("20221111").orElseThrow();   // 이서연: 성적우수, CS101·CS202·GE102·GE201 이수

        service.addToCart(seoyeon, "cs201");
        service.addToCart(seoyeon, " GE102 ");
        service.addToCart(seoyeon, "CS301");
        check("소문자·공백 코드로 담기", seoyeon.getCart().getCourseCodes().equals(List.of("CS201", "GE102", "CS301")));
        check("같은 과목 두 번 담기는 RegistrationException",
                throwsException(() -> service.addToCart(seoyeon, "CS201"), RegistrationException.class));
        check("없는 과목 담기는 NotFoundException",
                throwsException(() -> service.addToCart(seoyeon, "XX999"), NotFoundException.class));
        check("장바구니 과목 목록", service.getCartCourses(seoyeon).size() == 3);
        check("빈 코드 담기는 \"과목 코드를 입력하세요.\"",
                messageOf(() -> service.addToCart(seoyeon, "")).equals("과목 코드를 입력하세요."));
        check("빈 코드 빼기도 \"과목 코드를 입력하세요.\"",
                messageOf(() -> service.removeFromCart(seoyeon, " ")).equals("과목 코드를 입력하세요."));

        List<EnrollmentResult> results = service.enrollCart(seoyeon);
        check("일괄 신청 결과 3건", results.size() == 3);
        check("CS201 성공", results.get(0).success());
        check("GE102 실패: 이미 이수", !results.get(1).success() && results.get(1).message().contains("이미 이수"));
        check("CS301 성공 (선수과목 CS202 이수)", results.get(2).success());
        check("성공한 과목은 신청 목록에", service.getEnrolledCourses(seoyeon).size() == 2);
        check("실패한 과목만 장바구니에 남음", seoyeon.getCart().getCourseCodes().equals(List.of("GE102")));
        check("신청 학점 6", service.getEnrolledCredits(seoyeon) == 6);

        service.removeFromCart(seoyeon, "ge102");
        check("빼기 (소문자)", seoyeon.getCart().isEmpty());
        check("빈 장바구니 일괄 신청은 RegistrationException",
                throwsException(() -> service.enrollCart(seoyeon), RegistrationException.class));
        check("없는 과목 빼기는 RegistrationException",
                throwsException(() -> service.removeFromCart(seoyeon, "CS101"), RegistrationException.class));

        Student jihoon = students.findById("20235678").orElseThrow();   // 박지훈: 경영학과, 학사경고 12학점
        for (String code : List.of("BA210", "CS310", "GE201", "GE301", "GE102", "GE401")) {
            service.addToCart(jihoon, code);
        }
        List<EnrollmentResult> jihoonResults = service.enrollCart(jihoon);
        check("경영학과는 컴공 전공선택 실패", !jihoonResults.get(1).success());
        check("12학점까지는 성공", jihoonResults.get(4).success() && service.getEnrolledCredits(jihoon) == 12);
        check("12학점 넘는 과목은 학점 초과로 실패",
                !jihoonResults.get(5).success() && jihoonResults.get(5).message().contains("학점을 초과"));

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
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
