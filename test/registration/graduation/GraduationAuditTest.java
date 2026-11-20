package registration.graduation;

import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.domain.course.GeneralArea;
import registration.domain.course.GeneralEd;
import registration.domain.course.MajorElective;
import registration.domain.course.MajorRequired;
import registration.domain.student.Department;

import java.util.EnumSet;
import java.util.List;

/**
 * 졸업요건(Requirement 3종 + GraduationAudit) 기능 테스트.
 * 외부 라이브러리 없이 main 으로 실행하고, 실패가 있으면 종료 코드 1로 끝난다.
 */
public class GraduationAuditTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Course programming = new MajorRequired("CS101", "프로그래밍기초", "김교수", 3, 40, List.of());
        Course oop = new MajorRequired("CS201", "객체지향프로그래밍", "김교수", 3, 40, List.of("CS101"));
        Course database = new MajorElective("CS310", "데이터베이스", "최교수", 3, 30, Department.COMPUTER, 2);
        Course writing = new GeneralEd("GE101", "글쓰기", "박교수", 2, 30, GeneralArea.HUMANITIES);
        Course philosophy = new GeneralEd("GE102", "철학의 이해", "정교수", 3, 30, GeneralArea.HUMANITIES);
        Course economics = new GeneralEd("GE201", "경제학원론", "한교수", 3, 30, GeneralArea.SOCIAL);

        List<Course> all = List.of(programming, oop, database, writing, philosophy, economics);

        check("총 이수학점: 3+3+3+2+3+3 = 17", new TotalCreditRequirement(30).calculateEarned(all) == 17);
        check("전공필수 학점만 합산 = 6",
                new CategoryCreditRequirement(CourseCategory.MAJOR_REQUIRED, 12).calculateEarned(all) == 6);
        check("교양 학점만 합산 = 8",
                new CategoryCreditRequirement(CourseCategory.GENERAL_EDUCATION, 8).calculateEarned(all) == 8);

        Requirement areas = new GeneralAreaRequirement(
                EnumSet.of(GeneralArea.HUMANITIES, GeneralArea.SOCIAL, GeneralArea.NATURAL));
        check("교양 영역: 같은 영역 두 과목은 1영역으로 셈 → 인문·사회 = 2", areas.calculateEarned(all) == 2);
        check("교양 영역 기준치 = 지정한 영역 수 3", areas.getRequired() == 3);
        check("빈 목록이면 0", new TotalCreditRequirement(30).calculateEarned(List.of()) == 0);

        GraduationAudit audit = new GraduationAudit(List.of(
                new TotalCreditRequirement(12),
                new CategoryCreditRequirement(CourseCategory.MAJOR_REQUIRED, 6),
                areas));
        List<RequirementStatus> statuses = audit.audit(
                List.of(programming, writing),          // 이수 완료: 3 + 2
                List.of(oop, economics));               // 이번 학기: 3 + 3

        check("요건 개수만큼 결과", statuses.size() == 3);
        check("총 학점: 이수 5 / 예상 11", statuses.get(0).earned() == 5 && statuses.get(0).expected() == 11);
        check("총 학점 12 미충족, 이번 학기 포함해도 미충족",
                !statuses.get(0).isSatisfied() && !statuses.get(0).isExpectedToSatisfy());
        check("전공필수: 이수 3 / 예상 6 → 이번 학기 이수 시 충족",
                !statuses.get(1).isSatisfied() && statuses.get(1).isExpectedToSatisfy());
        check("교양 영역: 이수 1(인문) / 예상 2(인문·사회)",
                statuses.get(2).earned() == 1 && statuses.get(2).expected() == 2);
        check("요건 목록은 Requirement 타입으로만 다룸 (다형성) — 이름이 요건마다 다름",
                statuses.get(0).name().equals("총 이수학점") && statuses.get(1).name().equals("전공필수"));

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
