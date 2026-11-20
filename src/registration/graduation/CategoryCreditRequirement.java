package registration.graduation;

import registration.domain.course.Course;
import registration.domain.course.CourseCategory;

import java.util.List;
import java.util.Objects;

/** 이수 구분별(전공필수·전공선택·교양) 최소 학점 요건 */
public class CategoryCreditRequirement implements Requirement {
    private final CourseCategory category;
    private final int required;

    public CategoryCreditRequirement(CourseCategory category, int required) {
        this.category = Objects.requireNonNull(category);
        this.required = required;
    }

    @Override
    public String getName() {
        return category.getDisplayName();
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
        return courses.stream()
                .filter(course -> course.category() == category)
                .mapToInt(Course::getCredits)
                .sum();
    }
}
