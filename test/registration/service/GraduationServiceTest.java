package registration.service;

import registration.config.SampleData;
import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.domain.course.GeneralArea;
import registration.domain.student.Student;
import registration.graduation.CategoryCreditRequirement;
import registration.graduation.GeneralAreaRequirement;
import registration.graduation.GraduationAudit;
import registration.graduation.RequirementStatus;
import registration.graduation.TotalCreditRequirement;
import registration.repository.InMemoryRepository;
import registration.repository.Repository;

import java.util.EnumSet;
import java.util.List;

/** GraduationService 테스트: 이수 과목 코드 → 과목 변환, 이번 학기 신청분을 더한 예상치 */
public class GraduationServiceTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Repository<Course> courses = new InMemoryRepository<>();
        for (Course course : SampleData.courses()) {
            courses.save(course);
        }
        EnrollmentService enrollmentService = new EnrollmentService(courses, new InMemoryRepository<>());
        GraduationAudit audit = new GraduationAudit(List.of(
                new TotalCreditRequirement(130),
                new CategoryCreditRequirement(CourseCategory.MAJOR_REQUIRED, 12),
                new GeneralAreaRequirement(EnumSet.allOf(GeneralArea.class))));
        GraduationService service = new GraduationService(courses, enrollmentService, audit);

        Student seoyeon = SampleData.students().get(1);   // 이서연: CS101·CS202·GE102·GE201 이수 (모두 3학점)

        List<RequirementStatus> before = service.check(seoyeon);
        check("요건 3개", before.size() == 3);
        check("총 이수학점 12", before.get(0).earned() == 12);
        check("전공필수 이수 6", before.get(1).earned() == 6);
        check("교양 영역 2개 (인문·사회)", before.get(2).earned() == 2);
        check("신청 전에는 이수 = 예상", before.get(1).expected() == 6);

        enrollmentService.enroll(seoyeon, "CS201");
        enrollmentService.enroll(seoyeon, "CS301");
        RequirementStatus major = service.check(seoyeon).get(1);
        check("신청 후 전공필수 예상 12", major.expected() == 12);
        check("아직 이수는 아님", !major.isSatisfied());
        check("이번 학기 이수하면 충족", major.isExpectedToSatisfy());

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
}
