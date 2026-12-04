package registration.service;

import registration.domain.course.Course;
import registration.domain.course.GeneralArea;
import registration.domain.course.GeneralEd;
import registration.domain.course.MajorElective;
import registration.domain.course.MajorRequired;
import registration.domain.enrollment.Enrollment;
import registration.domain.student.Department;
import registration.domain.student.ProbationStudent;
import registration.domain.student.RegularStudent;
import registration.domain.student.Student;
import registration.exception.CapacityException;
import registration.exception.CreditLimitException;
import registration.exception.EligibilityException;
import registration.exception.NotFoundException;
import registration.exception.RegistrationException;
import registration.repository.InMemoryRepository;
import registration.repository.Repository;

import java.util.List;

/**
 * EnrollmentService 기능 테스트: 수강신청 규칙, 대기 신청, 취소.
 * 외부 라이브러리 없이 main 으로 실행하고, 실패가 있으면 종료 코드 1로 끝난다.
 */
public class EnrollmentServiceTest {
    private static int passed = 0;
    private static int failed = 0;

    private static Repository<Course> courses;
    private static EnrollmentService service;

    public static void main(String[] args) {
        enrollSuccess();
        eligibilityRules();
        creditLimit();
        capacityAndWaitlist();
        waitlistReservesCredits();
        cancel();

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
        }
    }

    /** 매 시나리오마다 새 저장소와 과목으로 시작한다. */
    private static void setUp() {
        courses = new InMemoryRepository<>();
        courses.save(new MajorRequired("CS101", "프로그래밍기초", "김교수", 3, 40, List.of()));
        courses.save(new MajorRequired("CS201", "객체지향프로그래밍", "김교수", 3, 40, List.of("CS101")));
        courses.save(new MajorRequired("CS301", "운영체제", "이교수", 3, 1, List.of()));
        courses.save(new MajorElective("CS310", "인공지능", "최교수", 3, 30, Department.COMPUTER, 3));
        courses.save(new GeneralEd("GE101", "글쓰기", "박교수", 2, 30, GeneralArea.HUMANITIES));
        courses.save(new GeneralEd("GE102", "철학의 이해", "정교수", 2, 30, GeneralArea.HUMANITIES));
        courses.save(new GeneralEd("GE201", "경제학원론", "한교수", 3, 30, GeneralArea.SOCIAL));
        service = new EnrollmentService(courses, new InMemoryRepository<>());
    }

    private static Student student(String id, int year) {
        return new RegularStudent(id, "학생" + id, Department.COMPUTER, year, List.of("CS101"));
    }

    private static void enrollSuccess() {
        setUp();
        Student s = student("20260001", 3);
        Enrollment e = service.enroll(s, "CS201");

        check("신청하면 신청 내역이 생긴다", e.getCourse().getId().equals("CS201"));
        check("신청 인원이 1 늘어난다", courses.findById("CS201").orElseThrow().getEnrolledCount() == 1);
        check("신청 과목 목록에 들어간다", service.getEnrolledCourses(s).size() == 1);
        check("없는 과목 코드는 NotFoundException",
                throwsException(() -> service.enroll(s, "XX999"), NotFoundException.class));

        Student lower = student("20260007", 3);
        service.enroll(lower, " ge201 ");
        check("소문자·앞뒤 공백 코드로도 신청", service.getEnrolledCourses(lower).size() == 1);
        check("소문자 코드로도 취소", service.cancel(lower, "ge201").contains("수강 신청을 취소"));
        check("빈 과목 코드는 \"과목 코드를 입력하세요.\"",
                messageOf(() -> service.enroll(lower, "   ")).equals("과목 코드를 입력하세요."));
    }

    private static void eligibilityRules() {
        setUp();
        Student noPrereq = new RegularStudent("20260002", "선수미이수", Department.COMPUTER, 3, List.of());
        check("전공필수: 선수과목 미이수면 EligibilityException",
                throwsException(() -> service.enroll(noPrereq, "CS201"), EligibilityException.class));

        Student business = new RegularStudent("20260003", "경영학생", Department.BUSINESS, 3, List.of());
        check("전공선택: 다른 학과면 EligibilityException",
                throwsException(() -> service.enroll(business, "CS310"), EligibilityException.class));

        Student freshman = student("20260004", 1);
        check("전공선택: 학년 미달이면 EligibilityException",
                throwsException(() -> service.enroll(freshman, "CS310"), EligibilityException.class));

        Student s = student("20260005", 3);
        service.enroll(s, "GE101");
        check("교양: 같은 영역 두 번째는 EligibilityException",
                throwsException(() -> service.enroll(s, "GE102"), EligibilityException.class));
        service.enroll(s, "GE201");
        check("교양: 다른 영역은 신청 가능", service.getEnrolledCourses(s).size() == 2);

        check("이미 신청한 과목은 EligibilityException",
                throwsException(() -> service.enroll(s, "GE101"), EligibilityException.class));
        check("이미 이수한 과목은 EligibilityException",
                throwsException(() -> service.enroll(s, "CS101"), EligibilityException.class));
    }

    private static void creditLimit() {
        setUp();
        Student probation = new ProbationStudent("20260006", "학사경고", Department.COMPUTER, 3, List.of("CS101"));
        service.enroll(probation, "CS201");   // 3
        service.enroll(probation, "CS301");   // 6
        service.enroll(probation, "CS310");   // 9
        service.enroll(probation, "GE201");   // 12
        check("학사경고 12학점까지 신청 가능", service.getEnrolledCourses(probation).size() == 4);
        check("12학점 넘으면 CreditLimitException",
                throwsException(() -> service.enroll(probation, "GE101"), CreditLimitException.class));
    }

    private static void capacityAndWaitlist() {
        setUp();
        Student a = student("20260011", 3);
        Student b = student("20260012", 3);
        Student c = student("20260013", 3);

        service.enroll(a, "CS301");   // 정원 1명
        check("정원이 차면 CapacityException",
                throwsException(() -> service.enroll(b, "CS301"), CapacityException.class));
        check("대기 신청하면 1번", service.joinWaitlist(b, "CS301") == 1);
        check("다음 대기자는 2번", service.joinWaitlist(c, "CS301") == 2);
        check("대기 중인 과목 목록에 나온다", service.getWaitlistedCourses(b).size() == 1);
        check("교양은 대기 신청 불가",
                throwsException(() -> service.joinWaitlist(a, "GE101"), RegistrationException.class));

        service.cancel(a, "CS301");   // 빈자리 1개
        check("빈자리가 나도 대기 2순위는 CapacityException",
                throwsException(() -> service.enroll(c, "CS301"), CapacityException.class));
        service.enroll(b, "CS301");
        check("대기 1순위는 신청 가능", service.getEnrolledCourses(b).size() == 1);
        check("신청하면 대기 목록에서 빠진다", service.getWaitlistedCourses(b).isEmpty());
    }

    /** 대기 과목 학점을 미리 잡아 둬서, 대기 1순위가 학점 초과로 빈자리를 막는 일이 없어야 한다. */
    private static void waitlistReservesCredits() {
        setUp();
        Student a = student("20260031", 3);
        Student probation = new ProbationStudent("20260032", "학사경고", Department.COMPUTER, 3, List.of("CS101"));
        Student c = student("20260033", 3);

        service.enroll(a, "CS301");                 // 정원 1명 마감
        service.joinWaitlist(probation, "CS301");   // 대기 1번 (3학점을 미리 잡음)
        service.joinWaitlist(c, "CS301");           // 대기 2번
        service.enroll(probation, "CS201");         // 신청 3 + 대기 3 = 6
        service.enroll(probation, "GE201");         // 신청 6 + 대기 3 = 9
        service.enroll(probation, "CS310");         // 신청 9 + 대기 3 = 12
        String message = messageOf(() -> service.enroll(probation, "GE101"));   // 12 + 2 > 12
        check("대기 과목 학점까지 더해 상한을 넘으면 거부", message.contains("신청 가능 학점을 초과"));
        check("학점 초과 메시지에 대기 과목 학점 포함이 표시된다", message.contains("대기 중인 과목 3학점 포함"));
        check("신청 내역에는 대기 과목이 들어가지 않는다", service.getEnrolledCourses(probation).size() == 3);

        service.cancel(a, "CS301");                 // 빈자리 1개
        service.enroll(probation, "CS301");
        check("자리가 나면 대기 1순위는 학점 초과 없이 신청된다",
                service.getEnrolledCourses(probation).size() == 4 && service.getEnrolledCredits(probation) == 12);
        check("1순위가 신청한 뒤 다음 대기자가 1순위가 된다",
                ((MajorRequired) courses.findById("CS301").orElseThrow()).getWaitlistPosition(c) == 1);
    }

    private static void cancel() {
        setUp();
        Student s = student("20260021", 3);
        service.enroll(s, "CS201");
        String message = service.cancel(s, "CS201");
        check("수강 취소 메시지", message.contains("수강 신청을 취소"));
        check("취소하면 신청 인원이 줄어든다", courses.findById("CS201").orElseThrow().getEnrolledCount() == 0);
        check("취소하면 신청 목록에서 빠진다", service.getEnrolledCourses(s).isEmpty());
        check("신청 안 한 과목 취소는 NotFoundException",
                throwsException(() -> service.cancel(s, "CS201"), NotFoundException.class));

        Student a = student("20260022", 3);
        Student b = student("20260023", 3);
        service.enroll(a, "CS301");
        service.joinWaitlist(b, "CS301");
        check("대기 취소 메시지", service.cancel(b, "CS301").contains("대기 신청을 취소"));
        check("대기 취소하면 대기 목록에서 빠진다", service.getWaitlistedCourses(b).isEmpty());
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
            if (!expected.isInstance(e)) {
                System.out.println("       예상 " + expected.getSimpleName() + ", 실제 " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
            return expected.isInstance(e);
        }
    }
}
