package registration.domain.course;

import registration.exception.EligibilityException;

import java.util.Objects;

/** 교양: 누구나 신청할 수 있지만 한 학기에 같은 영역은 한 과목만 신청할 수 있다. */
public class GeneralEd extends Course {
    private final GeneralArea area;

    public GeneralEd(String code, String name, String professor, int credits, int capacity, GeneralArea area) {
        super(code, name, professor, credits, capacity);
        this.area = Objects.requireNonNull(area);
    }

    @Override
    protected void checkEligibility(EnrollmentContext context) {
        boolean sameAreaTaken = context.currentCourses().stream()
                .anyMatch(course -> course instanceof GeneralEd other && other.area == area);
        if (sameAreaTaken) {
            throw new EligibilityException("이번 학기에 이미 " + area.getDisplayName() + " 영역 교양을 신청했습니다.");
        }
    }

    @Override
    public CourseCategory category() {
        return CourseCategory.GENERAL_EDUCATION;
    }

    @Override
    public String getRequirementDescription() {
        return area.getDisplayName() + " 영역";
    }

    public GeneralArea getArea() {
        return area;
    }
}
