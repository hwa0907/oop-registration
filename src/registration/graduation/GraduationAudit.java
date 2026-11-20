package registration.graduation;

import registration.domain.course.Course;

import java.util.ArrayList;
import java.util.List;

/**
 * 졸업요건 집계: 등록된 요건들을 차례로 계산해 진행 상황을 돌려준다.
 * 요건이 무엇인지는 모르고 Requirement 인터페이스로만 다룬다. (다형성)
 * 과목 코드 → Course 변환처럼 저장소가 필요한 일은 서비스가 맡고, 이 클래스는 계산만 한다.
 */
public class GraduationAudit {
    private final List<Requirement> requirements;

    public GraduationAudit(List<Requirement> requirements) {
        this.requirements = List.copyOf(requirements);
    }

    /**
     * @param completed 이수 완료한 과목
     * @param current   이번 학기에 신청한 과목
     */
    public List<RequirementStatus> audit(List<Course> completed, List<Course> current) {
        List<Course> expected = new ArrayList<>(completed);
        expected.addAll(current);

        List<RequirementStatus> result = new ArrayList<>();
        for (Requirement requirement : requirements) {
            result.add(new RequirementStatus(
                    requirement.getName(),
                    requirement.getUnit(),
                    requirement.getRequired(),
                    requirement.calculateEarned(completed),
                    requirement.calculateEarned(expected)));
        }
        return result;
    }
}
