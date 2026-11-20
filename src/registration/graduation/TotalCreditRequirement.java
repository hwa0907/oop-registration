package registration.graduation;

import registration.domain.course.Course;

import java.util.List;

/** 총 이수학점 요건 */
public class TotalCreditRequirement implements Requirement {
    private final int required;

    public TotalCreditRequirement(int required) {
        this.required = required;
    }

    @Override
    public String getName() {
        return "총 이수학점";
    }

    @Override
    public String getUnit() {
        return "학점";
    }

    @Override
    public int getRequired() {
        return required;
    }

    @Override
    public int calculateEarned(List<Course> courses) {
        return courses.stream().mapToInt(Course::getCredits).sum();
    }
}
