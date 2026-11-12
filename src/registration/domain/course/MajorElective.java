package registration.domain.course;

import registration.domain.student.Department;
import registration.domain.student.Student;
import registration.exception.EligibilityException;

import java.util.Objects;

/** 전공선택: 개설 학과 학생이면서 지정 학년 이상이어야 신청할 수 있다. */
public class MajorElective extends Course {
    private final Department department;
    private final int minYear;

    public MajorElective(String code, String name, String professor, int credits, int capacity,
                         Department department, int minYear) {
        super(code, name, professor, credits, capacity);
        this.department = Objects.requireNonNull(department);
        this.minYear = minYear;
    }

    @Override
    protected void checkEligibility(EnrollmentContext context) {
        Student student = context.student();
        if (student.getDepartment() != department) {
            throw new EligibilityException(getName() + "은(는) " + department.getDisplayName() + " 학생만 신청할 수 있습니다.");
        }
        if (student.getYear() < minYear) {
            throw new EligibilityException(getName() + "은(는) " + minYear + "학년 이상만 신청할 수 있습니다.");
        }
    }

    @Override
    public CourseCategory category() {
        return CourseCategory.MAJOR_ELECTIVE;
    }

    @Override
    public String getRequirementDescription() {
        return department.getDisplayName() + " " + minYear + "학년 이상";
    }

    public Department getDepartment() {
        return department;
    }
}
